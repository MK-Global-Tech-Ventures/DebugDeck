package io.debugdeck.ui.files.detail.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

private const val FILE_PROVIDER_AUTHORITY_SUFFIX = ".debugdeck.fileprovider"

/** Shares [file] (already staged under the app's cache/debugdeck/ directory) via the system share sheet. */
internal fun Context.shareFile(file: File) {
    val uri = FileProvider.getUriForFile(this, packageName + FILE_PROVIDER_AUTHORITY_SUFFIX, file)
    val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(
        Intent.createChooser(intent, "Share file").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        },
    )
}
