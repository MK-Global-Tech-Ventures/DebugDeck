package io.debugdeck.ui.preferences

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.preferences.model.PreferenceFile
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewFiles = listOf(
    PreferenceFile(name = "com.example.app_preferences", entryCount = 12, sizeBytes = 1_845, lastModified = System.currentTimeMillis()),
    PreferenceFile(name = "user_session", entryCount = 4, sizeBytes = 251, lastModified = System.currentTimeMillis()),
    PreferenceFile(name = "secure_prefs", entryCount = 5, sizeBytes = 1_024, lastModified = System.currentTimeMillis(), isEncrypted = true),
    PreferenceFile(name = "feature_flags", entryCount = 27, sizeBytes = 3_402, lastModified = System.currentTimeMillis()),
    PreferenceFile(name = "WebViewChromiumPrefs", entryCount = 3, sizeBytes = 487, lastModified = System.currentTimeMillis()),
)

private val previewUiState = PreferencesListUiState(
    allFiles = previewFiles,
    searchQuery = "",
    isLoading = false,
)

@Preview(showBackground = true, name = "Preferences List Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Preferences List Dark")
@Composable
private fun PreferencesListScreenPreview() {
    DebugDeckTheme {
        PreferencesListScreenContent(
            uiState = previewUiState,
            onSearchQueryChange = {},
            onRefresh = {},
            onFileClick = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Preferences List Empty")
@Composable
private fun PreferencesListScreenEmptyPreview() {
    DebugDeckTheme {
        PreferencesListScreenContent(
            uiState = PreferencesListUiState(isLoading = false),
            onSearchQueryChange = {},
            onRefresh = {},
            onFileClick = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Preferences List Loading")
@Composable
private fun PreferencesListScreenLoadingPreview() {
    DebugDeckTheme {
        PreferencesListScreenContent(
            uiState = PreferencesListUiState(isLoading = true),
            onSearchQueryChange = {},
            onRefresh = {},
            onFileClick = {},
            onBack = {},
        )
    }
}
