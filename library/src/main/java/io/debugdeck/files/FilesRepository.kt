package io.debugdeck.files

import android.content.Context
import io.debugdeck.files.model.FileEntry
import io.debugdeck.files.model.FilePreview
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Browses the app's entire private storage (files/, cache/, databases/, shared_prefs/, and any
 * custom directories), read-only. DebugDeck's own database is excluded so it never inspects
 * itself - see [isDebugDeckOwnFile].
 */
internal class FilesRepository(private val context: Context) {

    suspend fun listEntries(path: String): List<FileEntry> = withContext(Dispatchers.IO) {
        resolve(path)
            .listFiles()
            .orEmpty()
            .filterNot { it.isDebugDeckOwnFile(path) }
            .sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
            .map { file -> file.toEntry(path) }
    }

    suspend fun readPreview(path: String): FilePreview = withContext(Dispatchers.IO) {
        runCatching {
            val file = resolve(path)
            val bytes = file.readUpTo(MAX_PREVIEW_BYTES)
            if (!bytes.isProbablyText()) {
                FilePreview.Binary(sizeBytes = file.length())
            } else {
                FilePreview.Text(content = String(bytes, Charsets.UTF_8), truncated = file.length() > bytes.size)
            }
        }.getOrElse { error -> FilePreview.Error(error.message ?: "Could not read file") }
    }

    fun metadata(path: String): FileEntry = resolve(path).toEntry(path.substringBeforeLast('/', ""))

    /** Copies the file into DebugDeck's own share cache so it can be handed to [androidx.core.content.FileProvider]
     * without exposing the app's whole private storage root through the manifest-declared provider paths. */
    suspend fun prepareForSharing(path: String): File = withContext(Dispatchers.IO) {
        val source = resolve(path)
        val shareDir = File(context.cacheDir, "debugdeck").apply { mkdirs() }
        val destination = File(shareDir, source.name)
        source.copyTo(destination, overwrite = true)
        destination
    }

    private fun File.toEntry(parentPath: String): FileEntry {
        val entryPath = if (parentPath.isEmpty()) name else "$parentPath/$name"
        return FileEntry(
            name = name,
            path = entryPath,
            isDirectory = isDirectory,
            sizeBytes = if (isDirectory) 0L else length(),
            lastModified = lastModified(),
        )
    }

    private fun File.readUpTo(maxBytes: Int): ByteArray = inputStream().use { input ->
        val buffer = ByteArray(maxBytes)
        var totalRead = 0
        while (totalRead < maxBytes) {
            val read = input.read(buffer, totalRead, maxBytes - totalRead)
            if (read == -1) break
            totalRead += read
        }
        buffer.copyOf(totalRead)
    }

    private fun ByteArray.isProbablyText(): Boolean {
        val sampleSize = size.coerceAtMost(512)
        for (i in 0 until sampleSize) {
            val byte = this[i].toInt() and 0xFF
            if (byte == 0) return false
            if (byte < 32 && byte != 9 && byte != 10 && byte != 13) return false
        }
        return true
    }

    /** Guards against a manipulated path (e.g. containing "..") escaping the app's data directory. */
    private fun resolve(path: String): File {
        val root = rootDir().canonicalFile
        val target = File(root, path).canonicalFile
        check(target == root || target.path.startsWith(root.path + File.separator)) {
            "Path escapes app storage root"
        }
        return target
    }

    private fun File.isDebugDeckOwnFile(parentPath: String): Boolean =
        parentPath == "databases" && (name == DEBUGDECK_DATABASE_NAME || name.startsWith("$DEBUGDECK_DATABASE_NAME-"))

    private fun rootDir(): File = File(context.applicationInfo.dataDir)

    private companion object {
        const val MAX_PREVIEW_BYTES = 250_000
        const val DEBUGDECK_DATABASE_NAME = "debugdeck.db"
    }
}
