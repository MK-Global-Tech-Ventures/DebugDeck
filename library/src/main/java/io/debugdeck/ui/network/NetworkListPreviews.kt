package io.debugdeck.ui.network

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.network.model.TransactionStatus
import io.debugdeck.ui.theme.DebugDeckTheme

private fun previewTransaction(
    id: Long,
    method: String,
    path: String,
    responseCode: Int?,
    durationMs: Long?,
    responseContentLength: Long?,
    status: TransactionStatus,
) = NetworkTransaction(
    id = id,
    method = method,
    url = "https://server-api.stage.aggdirect.dev$path",
    host = "server-api.stage.aggdirect.dev",
    path = path,
    scheme = "https",
    requestDate = System.currentTimeMillis() - (durationMs ?: 0),
    responseDate = if (durationMs != null) System.currentTimeMillis() else null,
    durationMs = durationMs,
    requestContentLength = null,
    responseContentLength = responseContentLength,
    requestHeaders = emptyMap(),
    responseHeaders = emptyMap(),
    requestBody = null,
    responseBody = null,
    responseCode = responseCode,
    error = (status as? TransactionStatus.Failed)?.error,
    status = status,
)

private val previewTransactions = listOf(
    previewTransaction(
        id = 1,
        method = "GET",
        path = "/REST/umobile/roles/list",
        responseCode = 200,
        durationMs = 297,
        responseContentLength = 276,
        status = TransactionStatus.Complete,
    ),
    previewTransaction(
        id = 2,
        method = "POST",
        path = "/REST/umobile/auth/login",
        responseCode = 401,
        durationMs = 142,
        responseContentLength = 58,
        status = TransactionStatus.Complete,
    ),
    previewTransaction(
        id = 3,
        method = "GET",
        path = "/REST/umobile/loads/active",
        responseCode = 500,
        durationMs = 1893,
        responseContentLength = 312,
        status = TransactionStatus.Complete,
    ),
    previewTransaction(
        id = 4,
        method = "PUT",
        path = "/REST/umobile/profile/update",
        responseCode = null,
        durationMs = null,
        responseContentLength = null,
        status = TransactionStatus.Requested,
    ),
    previewTransaction(
        id = 5,
        method = "DELETE",
        path = "/REST/umobile/documents/9912",
        responseCode = null,
        durationMs = null,
        responseContentLength = null,
        status = TransactionStatus.Failed("Unable to resolve host"),
    ),
)

private val previewUiState = NetworkListUiState(
    transactions = previewTransactions,
    searchQuery = "",
    methodFilter = MethodFilter.ALL,
    statusFilter = StatusFilter.ALL,
)

@Preview(showBackground = true, name = "Network List Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Network List Dark")
@Composable
private fun NetworkListScreenPreview() {
    DebugDeckTheme {
        NetworkListScreenContent(
            uiState = previewUiState,
            onSearchQueryChange = {},
            onMethodFilterChange = {},
            onStatusFilterChange = {},
            onClearAll = {},
            onTransactionClick = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Network List Empty")
@Composable
private fun NetworkListScreenEmptyPreview() {
    DebugDeckTheme {
        NetworkListScreenContent(
            uiState = NetworkListUiState(),
            onSearchQueryChange = {},
            onMethodFilterChange = {},
            onStatusFilterChange = {},
            onClearAll = {},
            onTransactionClick = {},
            onBack = {},
        )
    }
}
