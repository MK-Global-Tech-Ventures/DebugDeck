package io.debugdeck.network.model

data class NetworkTransaction(
    val id: Long = 0,
    val method: String,
    val url: String,
    val host: String,
    val path: String,
    val scheme: String,
    val requestDate: Long,
    val responseDate: Long?,
    val durationMs: Long?,
    val requestContentLength: Long?,
    val responseContentLength: Long?,
    val requestHeaders: Map<String, String>,
    val responseHeaders: Map<String, String>,
    val requestBody: String?,
    val responseBody: String?,
    val responseCode: Int?,
    val error: String?,
    val status: TransactionStatus,
) {
    val isSuccessful: Boolean
        get() = responseCode != null && responseCode in 200..299

    val isClientError: Boolean
        get() = responseCode != null && responseCode in 400..499

    val isServerError: Boolean
        get() = responseCode != null && responseCode in 500..599

    val isFailed: Boolean
        get() = status is TransactionStatus.Failed
}
