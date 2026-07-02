package io.debugdeck.ui.dashboard

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewTiles = listOf(
    DashboardTile(
        title = "Network Inspector",
        subtitle = "Inspect HTTP requests and responses captured via OkHttp",
        badgeCount = 42,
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
