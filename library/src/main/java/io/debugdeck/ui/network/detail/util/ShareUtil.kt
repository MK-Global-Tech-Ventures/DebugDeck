package io.debugdeck.ui.network.detail.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import io.debugdeck.R
import io.debugdeck.network.model.NetworkTransaction
import java.io.File

private const val FILE_PROVIDER_AUTHORITY_SUFFIX = ".debugdeck.fileprovider"

/**
 * Builds a human-readable network log for [transaction]. Header names found in [redactedKeys]
 * (case-insensitive, e.g. "authorization") have their value masked rather than included verbatim
 * — shared logs must not leak bearer tokens or session cookies.
 */
private fun Context.buildShareLog(transaction: NetworkTransaction, redactedKeys: Set<String>): String {
    val redactedValue = getString(R.string.debugdeck_redacted_value)
    val emptyBody = getString(R.string.debugdeck_share_empty)

    // Secret values pulled from redacted headers — also scrubbed out of bodies below, since
    // endpoints that echo request headers back (auth-check/debug endpoints) would otherwise leak
    // the token through the body even though the header itself is masked.
    val secretValues = (transaction.requestHeaders + transaction.responseHeaders)
        .filterKeys { it.lowercase() in redactedKeys }
        .values
        .filter { it.isNotBlank() }

    fun String.scrubbed(): String = secretValues.fold(this) { text, secret -> text.replace(secret, redactedValue) }

    fun Map<String, String>.formatted(): String = if (isEmpty()) {
        emptyBody
    } else {
        entries.joinToString("\n") { (key, value) ->
            val displayValue = if (key.lowercase() in redactedKeys) redactedValue else value
            "$key: $displayValue"
        }
    }

    return buildString {
        appendLine(getString(R.string.debugdeck_share_log_header))
        appendLine("${transaction.method} ${transaction.url}")
        appendLine(getString(R.string.debugdeck_share_status, transaction.responseCode?.toString() ?: "—"))
        appendLine(getString(R.string.debugdeck_share_duration, transaction.durationMs?.toString() ?: "—"))
        appendLine()
        appendLine(getString(R.string.debugdeck_share_request_headers))
        appendLine(transaction.requestHeaders.formatted())
        appendLine()
        appendLine(getString(R.string.debugdeck_share_request_body))
        appendLine(transaction.requestBody?.takeIf { it.isNotBlank() }?.scrubbed() ?: emptyBody)
        appendLine()
        appendLine(getString(R.string.debugdeck_share_response_headers))
        appendLine(transaction.responseHeaders.formatted())
        appendLine()
        appendLine(getString(R.string.debugdeck_share_response_body))
        appendLine(transaction.responseBody?.takeIf { it.isNotBlank() }?.scrubbed() ?: emptyBody)
    }
}

/** Shares [transaction] as inline plain text via the system share sheet. */
internal fun Context.shareTransactionAsText(transaction: NetworkTransaction, redactedKeys: Set<String>) {
    val text = buildShareLog(transaction, redactedKeys)

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        putExtra(Intent.EXTRA_SUBJECT, getString(R.string.debugdeck_share_subject, transaction.method, transaction.path))
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(
        Intent.createChooser(intent, getString(R.string.debugdeck_share_chooser_title)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        },
    )
}

/** Writes [transaction] to a cached `.txt` file and shares it as a file attachment. */
internal fun Context.shareTransactionAsFile(transaction: NetworkTransaction, redactedKeys: Set<String>) {
    val text = buildShareLog(transaction, redactedKeys)

    val shareDir = File(cacheDir, "debugdeck").apply { mkdirs() }
    val fileName = "debugdeck-${transaction.method.lowercase()}-${transaction.id}-${System.currentTimeMillis()}.txt"
    val file = File(shareDir, fileName).apply { writeText(text) }
    val uri = FileProvider.getUriForFile(this, packageName + FILE_PROVIDER_AUTHORITY_SUFFIX, file)

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, getString(R.string.debugdeck_share_subject, transaction.method, transaction.path))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(
        Intent.createChooser(intent, getString(R.string.debugdeck_share_file_chooser_title)).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        },
    )
}
