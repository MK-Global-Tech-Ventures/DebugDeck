package io.debugdeck.ui.preferences.detail

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.preferences.model.PreferenceEntry
import io.debugdeck.preferences.model.PreferenceValue
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewEntries = listOf(
    PreferenceEntry("user_id", PreferenceValue.StringValue("a1b2c3d4-e5f6-7890-abcd-ef1234567890")),
    PreferenceEntry("auth_token", PreferenceValue.StringValue("eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U")),
    PreferenceEntry("dark_mode_enabled", PreferenceValue.BooleanValue(true)),
    PreferenceEntry("onboarding_step", PreferenceValue.IntValue(3)),
    PreferenceEntry("last_sync_timestamp", PreferenceValue.LongValue(1_772_582_400_000L)),
    PreferenceEntry("cached_font_scale", PreferenceValue.FloatValue(1.15f)),
    PreferenceEntry("enabled_experiment_flags", PreferenceValue.StringSetValue(setOf("new_checkout", "dark_launch_v2", "feed_ranking_v3"))),
)

private val previewUiState = PreferencesDetailUiState(
    fileName = "com.example.app_preferences",
    sizeBytes = 1_845,
    lastModified = 1_783_014_089_186L,
    allEntries = previewEntries,
    searchQuery = "",
    isLoading = false,
)

@Preview(showBackground = true, name = "Preferences Detail Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Preferences Detail Dark")
@Composable
private fun PreferencesDetailScreenPreview() {
    DebugDeckTheme {
        PreferencesDetailScreenContent(
            uiState = previewUiState,
            onSearchQueryChange = {},
            onRefresh = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Preferences Detail Empty")
@Composable
private fun PreferencesDetailScreenEmptyPreview() {
    DebugDeckTheme {
        PreferencesDetailScreenContent(
            uiState = PreferencesDetailUiState(fileName = "empty_prefs", isLoading = false),
            onSearchQueryChange = {},
            onRefresh = {},
            onBack = {},
        )
    }
}
