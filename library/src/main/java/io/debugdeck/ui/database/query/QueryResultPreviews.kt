package io.debugdeck.ui.database.query

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.database.model.QueryResult
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewSuccess = QueryResult.Success(
    columns = listOf("id", "email", "created_at", "is_verified"),
    rows = listOf(
        listOf("1", "ada@example.com", "2026-01-14T09:12:00Z", "1"),
        listOf("2", "grace@example.com", "2026-02-03T17:45:12Z", "0"),
        listOf("3", null, "2026-02-20T11:02:44Z", "1"),
    ),
    truncated = false,
)

@Preview(showBackground = true, name = "Query Result Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Query Result Dark")
@Composable
private fun QueryResultScreenPreview() {
    DebugDeckTheme {
        QueryResultScreenContent(
            uiState = QueryResultUiState(title = "users", isLoading = false, result = previewSuccess),
            onRefresh = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Query Result Error")
@Composable
private fun QueryResultScreenErrorPreview() {
    DebugDeckTheme {
        QueryResultScreenContent(
            uiState = QueryResultUiState(
                title = "Custom Query",
                isLoading = false,
                result = QueryResult.Error("Only read-only SELECT queries are allowed."),
            ),
            onRefresh = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Query Result Empty")
@Composable
private fun QueryResultScreenEmptyPreview() {
    DebugDeckTheme {
        QueryResultScreenContent(
            uiState = QueryResultUiState(
                title = "empty_table",
                isLoading = false,
                result = QueryResult.Success(columns = listOf("id"), rows = emptyList(), truncated = false),
            ),
            onRefresh = {},
            onBack = {},
        )
    }
}
