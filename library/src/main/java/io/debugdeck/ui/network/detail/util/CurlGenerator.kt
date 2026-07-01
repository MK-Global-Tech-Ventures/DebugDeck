package io.debugdeck.ui.network.detail.util

import io.debugdeck.network.model.NetworkTransaction

/** Builds a runnable cURL command reproducing this transaction's request. */
internal fun NetworkTransaction.toCurlCommand(): String {
    val sb = StringBuilder("curl -X $method")
    requestHeaders.forEach { (k, v) ->
        sb.append(" \\\n  -H '$k: $v'")
    }
    if (!requestBody.isNullOrBlank()) {
        sb.append(" \\\n  -d '$requestBody'")
    }
    sb.append(" \\\n  '$url'")
    return sb.toString()
}
