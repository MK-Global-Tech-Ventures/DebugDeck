package io.debugdeck.ui.network.detail.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Formats an epoch millis timestamp as "HH:mm:ss". */
internal fun Long.formatAsTime(): String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(this))

/** Formats an epoch millis timestamp as "MMM d, yyyy HH:mm:ss". */
internal fun Long.formatAsDateTime(): String =
    SimpleDateFormat("MMM d, yyyy HH:mm:ss", Locale.getDefault()).format(Date(this))

/** Formats a byte count as "X B" / "X KB" / "X MB". */
internal fun Long.toReadableSize(): String = when {
    this < 1024 -> "$this B"
    this < 1_048_576 -> "${this / 1024} KB"
    else -> "${this / 1_048_576} MB"
}

/** Same as [toReadableSize] but split into (value, unit) for chip-style rendering. */
internal fun Long.toReadableSizeParts(): Pair<String, String> = when {
    this < 1024 -> this.toString() to "B"
    this < 1_048_576 -> (this / 1024).toString() to "KB"
    else -> (this / 1_048_576).toString() to "MB"
}

/** Derives a short uppercase format label from a file name's extension, e.g. "PNG", "JSON". */
internal fun String.fileFormatLabel(): String =
    substringAfterLast('.', missingDelimiterValue = "").uppercase().ifBlank { "FILE" }
