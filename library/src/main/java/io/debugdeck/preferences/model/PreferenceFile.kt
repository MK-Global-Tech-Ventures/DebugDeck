package io.debugdeck.preferences.model

/**
 * One SharedPreferences file discovered under the app's shared_prefs directory.
 *
 * @param isEncrypted true if this file is backed by [androidx.security.crypto.EncryptedSharedPreferences] -
 * detected via its reserved Tink keyset entries (see [io.debugdeck.preferences.PreferencesRepository]).
 * Its key/value pairs are ciphertext, unreadable without the app's Keystore-resident master key, so it's
 * shown locked rather than opened into a detail screen full of gibberish.
 */
internal data class PreferenceFile(
    val name: String,
    val entryCount: Int,
    val sizeBytes: Long,
    val lastModified: Long,
    val isEncrypted: Boolean = false,
)
