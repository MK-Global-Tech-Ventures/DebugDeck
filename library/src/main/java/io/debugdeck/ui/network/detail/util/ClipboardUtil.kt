package io.debugdeck.ui.network.detail.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

/** Copies [text] to the system clipboard under [label]. */
internal fun Context.copyToClipboard(label: String, text: String) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
