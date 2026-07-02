package io.debugdeck.ui.database

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.database.model.DatabaseFile
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewDatabases = listOf(
    DatabaseFile(name = "app_database.db", tableCount = 6),
    DatabaseFile(name = "cache.db", tableCount = 2),
    DatabaseFile(name = "analytics_events.db", tableCount = 11),
)

private val previewUiState = DatabaseListUiState(allDatabases = previewDatabases, isLoading = false)

@Preview(showBackground = true, name = "Database List Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Database List Dark")
@Composable
private fun DatabaseListScreenPreview() {
    DebugDeckTheme {
        DatabaseListScreenContent(
            uiState = previewUiState,
            onSearchQueryChange = {},
            onRefresh = {},
            onDatabaseClick = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Database List Empty")
@Composable
private fun DatabaseListScreenEmptyPreview() {
    DebugDeckTheme {
        DatabaseListScreenContent(
            uiState = DatabaseListUiState(isLoading = false),
            onSearchQueryChange = {},
            onRefresh = {},
            onDatabaseClick = {},
            onBack = {},
        )
    }
}
