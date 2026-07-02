package io.debugdeck.ui.dashboard

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewTiles = listOf(
    DashboardTile(
        title = "Network Inspector",
        subtitle = "Inspect HTTP requests and responses captured via OkHttp",
        badgeCount = 42,
    ),
    DashboardTile(
        title = "Preferences Inspector",
        subtitle = "Browse every SharedPreferences file stored by this app",
        icon = Icons.Filled.Settings,
    ),
    DashboardTile(
        title = "Database Inspector",
        subtitle = "Browse tables and run read-only SQL queries against this app's databases",
        icon = Icons.Filled.Storage,
    ),
    DashboardTile(
        title = "Files Inspector",
        subtitle = "Browse every file in this app's private storage",
        icon = Icons.Filled.Folder,
    ),
)

@Preview(showBackground = true, name = "Dashboard Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Dashboard Dark")
@Composable
private fun DashboardScreenPreview() {
    DebugDeckTheme {
        DashboardScreenContent(tiles = previewTiles, onClose = {})
    }
}

@Preview(showBackground = true, name = "Dashboard Empty")
@Composable
private fun DashboardScreenEmptyPreview() {
    DebugDeckTheme {
        DashboardScreenContent(tiles = emptyList(), onClose = {})
    }
}
