package io.debugdeck.files.model

/** Result of reading a file's contents for display in the detail screen. */
internal sealed interface FilePreview {
    data class Text(val content: String, val truncated: Boolean) : FilePreview
    data class Binary(val sizeBytes: Long) : FilePreview
    data class Error(val message: String) : FilePreview
}
