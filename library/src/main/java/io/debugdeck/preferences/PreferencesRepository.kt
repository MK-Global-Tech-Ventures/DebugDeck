package io.debugdeck.preferences

import android.content.Context
import io.debugdeck.preferences.model.PreferenceEntry
import io.debugdeck.preferences.model.PreferenceFile
import io.debugdeck.preferences.model.toPreferenceValue
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads every SharedPreferences file the host app has ever written, straight off disk. This
 * works for any preferences file - not just ones the host app happens to expose - because
 * DebugDeck runs in-process and shares the app's private storage.
 */
internal class PreferencesRepository(private val context: Context) {

    suspend fun listFiles(): List<PreferenceFile> = withContext(Dispatchers.IO) {
        sharedPrefsDir()
            .listFiles { file -> file.extension == "xml" }
            .orEmpty()
            .sortedBy { it.nameWithoutExtension.lowercase() }
            .map { file -> fileMetadata(file) }
    }

    suspend fun readEntries(fileName: String): List<PreferenceEntry> = withContext(Dispatchers.IO) {
        readAll(fileName)
            .map { (key, value) -> PreferenceEntry(key = key, value = value.toPreferenceValue()) }
            .sortedBy { it.key.lowercase() }
    }

    suspend fun fileMetadata(fileName: String): PreferenceFile = withContext(Dispatchers.IO) {
        fileMetadata(File(sharedPrefsDir(), "$fileName.xml"))
    }

    private fun fileMetadata(file: File): PreferenceFile {
        val name = file.nameWithoutExtension
        val entries = readAll(name)
        return PreferenceFile(
            name = name,
            entryCount = entries.size,
            sizeBytes = file.length(),
            lastModified = file.lastModified(),
            isEncrypted = entries.keys.containsAll(ENCRYPTED_PREFS_KEYSET_KEYS),
        )
    }

    private fun readAll(fileName: String): Map<String, Any?> =
        context.getSharedPreferences(fileName, Context.MODE_PRIVATE).all

    private fun sharedPrefsDir(): File = File(context.applicationInfo.dataDir, "shared_prefs")

    private companion object {
        /**
         * androidx.security.crypto.EncryptedSharedPreferences stores its two Tink keysets as
         * entries inside the same preferences file it encrypts - their presence is a reliable
         * signal that every other entry in this file is ciphertext, not real data.
         */
        val ENCRYPTED_PREFS_KEYSET_KEYS = setOf(
            "__androidx_security_crypto_encrypted_prefs_key_keyset__",
            "__androidx_security_crypto_encrypted_prefs_value_keyset__",
        )
    }
}
