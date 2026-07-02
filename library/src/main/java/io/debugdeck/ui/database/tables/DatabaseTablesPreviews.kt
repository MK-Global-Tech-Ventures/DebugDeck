package io.debugdeck.ui.database.tables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.database.model.DatabaseTable
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewTables = listOf(
    DatabaseTable(name = "users", rowCount = 128),
    DatabaseTable(name = "orders", rowCount = 4520),
    DatabaseTable(name = "sync_metadata", rowCount = 1),
)

private val previewUiState = DatabaseTablesUiState(
    databaseName = "app_database.db",
    allTables = previewTables,
    isLoading = false,
)

@Preview(showBackground = true, name = "Database Tables Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Database Tables Dark")
@Composable
private fun DatabaseTablesScreenPreview() {
    DebugDeckTheme {
        DatabaseTablesScreenContent(
            uiState = previewUiState,
            onSearchQueryChange = {},
            onSqlQueryChange = {},
            onRefresh = {},
            onTableClick = {},
            onRunQuery = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Database Tables Empty")
@Composable
private fun DatabaseTablesScreenEmptyPreview() {
    DebugDeckTheme {
        DatabaseTablesScreenContent(
            uiState = DatabaseTablesUiState(databaseName = "empty.db", isLoading = false),
            onSearchQueryChange = {},
            onSqlQueryChange = {},
            onRefresh = {},
            onTableClick = {},
            onRunQuery = {},
            onBack = {},
        )
    }
}
