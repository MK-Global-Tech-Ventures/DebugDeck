package io.debugdeck.files.model

/** One file or directory found under the app's private storage root. */
internal data class FileEntry(
    val name: String,
    /** Path relative to the app's data directory, e.g. "files/images/pic.png". Empty string is the root. */
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
)
