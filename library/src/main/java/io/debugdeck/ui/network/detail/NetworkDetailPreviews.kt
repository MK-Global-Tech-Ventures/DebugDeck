package io.debugdeck.ui.network.detail

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.network.model.TransactionStatus
import io.debugdeck.ui.network.detail.components.HeaderRow
import io.debugdeck.ui.network.detail.components.ShareOptionsBottomSheet
import io.debugdeck.ui.network.detail.components.StatusPill
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewTransaction = NetworkTransaction(
    method = "GET",
    url = "https://server-api.stage.aggdirect.dev/REST/umobile/roles/list",
    host = "server-api.stage.aggdirect.dev",
    path = "/REST/umobile/roles/list",
    scheme = "https",
    requestDate = System.currentTimeMillis() - 297,
    responseDate = System.currentTimeMillis(),
    durationMs = 297,
    requestContentLength = null,
    responseContentLength = 276,
    responseCode = 200,
    requestHeaders = mapOf(
        "Authorization" to "Bearer eyJhbGci...",
    ),
    responseHeaders = mapOf(
        "content-type" to "application/json",
        "content-length" to "276",
        "server" to "nginx/1.31.2",
        "access-control-allow-origin" to "*",
        "date" to "Wed, 24 Jun 2026 18:06:49 GMT",
    ),
    requestBody = null,
    responseBody = """
        {
          "data": [
            {
              "roles_id": "dc0328a7-ddba-4975-9b20-4c2a31b5a2e9",
              "roles_type": "Driver"
            }
          ]
        }
    """.trimIndent(),
    error = null,
    status = TransactionStatus.Complete,
)

private val longContentTransaction = previewTransaction.copy(
    host = "server-api.stage.aggdirect.dev",
    path = "/REST/umobile/v2/fleet/vehicles/9912/trips/active/segments" +
        "?include=driver,route,telemetry&expand=true&locale=en-US&timezone=America%2FLos_Angeles",
    requestHeaders = mapOf(
        "Authorization" to "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwi" +
            "aWF0IjoxNTE2MjM5MDIyLCJyb2xlIjoiZmxlZXRfYWRtaW4iLCJzY29wZSI6InJlYWQ6dHJpcHMgd3JpdGU6dHJpcHMifQ." +
            "dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U",
        "Cookie" to "session_id=a1b2c3d4e5f6; csrf_token=9f8e7d6c5b4a; theme=dark; locale=en-US; " +
            "consent=analytics_on,marketing_off,functional_on; referrer=https://app.aggdirect.dev/fleet/overview",
    ),
    responseHeaders = mapOf(
        "content-type" to "application/json; charset=utf-8",
        "server" to "nginx/1.31.2 + Apache/2.4.41 (Ubuntu) OpenSSL/1.1.1f mod_wsgi/4.6.8 Python/3.8.10",
        "content-security-policy" to "default-src 'self'; script-src 'self' 'unsafe-inline' " +
            "https://cdn.aggdirect.dev; connect-src 'self' https://api.aggdirect.dev wss://realtime.aggdirect.dev",
    ),
)

@Preview(showBackground = true, name = "Detail Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Detail Dark")
@Composable
private fun NetworkDetailScreenPreview() {
    DebugDeckTheme {
        NetworkDetailScreenContent(transaction = previewTransaction)
    }
}

@Preview(showBackground = true, name = "Detail Long Content")
@Composable
private fun NetworkDetailScreenLongContentPreview() {
    DebugDeckTheme {
        NetworkDetailScreenContent(
            transaction = longContentTransaction,
            selectedTab = DetailTab.REQUEST,
            revealedHeaders = setOf("Authorization", "Cookie"),
        )
    }
}

@Preview(showBackground = true, name = "Header Row")
@Composable
private fun HeaderRowPreview() {
    DebugDeckTheme {
        Column(Modifier.padding(16.dp)) {
            HeaderRow("Authorization", "Bearer ...", isRedacted = true)
            HeaderRow(
                key = "Authorization",
                value = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIn0." +
                    "dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U",
                isRedacted = true,
                isRevealed = true,
            )
            HeaderRow("content-type", "application/json", isRedacted = false)
        }
    }
}

@Preview(showBackground = true, name = "Status Pill")
@Composable
private fun StatusPillPreview() {
    DebugDeckTheme {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            StatusPill(200, TransactionStatus.Complete)
            StatusPill(404, TransactionStatus.Complete)
            StatusPill(500, TransactionStatus.Complete)
            StatusPill(null, TransactionStatus.Requested)
        }
    }
}

@Preview(showBackground = true, name = "Share Options Sheet")
@Composable
private fun ShareOptionsBottomSheetPreview() {
    DebugDeckTheme {
        ShareOptionsBottomSheet(onCopy = {}, onShareAsFile = {}, onDismiss = {})
    }
}
