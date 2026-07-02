package io.debugdeck.ui.files

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.files.model.FileEntry
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewEntries = listOf(
    FileEntry(name = "images", path = "files/images", isDirectory = true, sizeBytes = 0, lastModified = 0),
    FileEntry(name = "cache", path = "cache", isDirectory = true, sizeBytes = 0, lastModified = 0),
    FileEntry(
        name = "session.json",
        path = "files/session.json",
        isDirectory = false,
        sizeBytes = 4_213,
        lastModified = System.currentTimeMillis(),
    ),
    FileEntry(
        name = "avatar.png",
        path = "files/avatar.png",
        isDirectory = false,
        sizeBytes = 182_442,
        lastModified = System.currentTimeMillis(),
    ),
)

private val previewUiState = FilesListUiState(path = "", allEntries = previewEntries, isLoading = false)

@Preview(showBackground = true, name = "Files List Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "Files List Dark")
@Composable
private fun FilesListScreenPreview() {
    DebugDeckTheme {
        FilesListScreenContent(
            uiState = previewUiState,
            onSearchQueryChange = {},
            onRefresh = {},
            onEntryClick = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Files List Empty")
@Composable
private fun FilesListScreenEmptyPreview() {
    DebugDeckTheme {
        FilesListScreenContent(
            uiState = FilesListUiState(path = "files/images", isLoading = false),
            onSearchQueryChange = {},
            onRefresh = {},
            onEntryClick = {},
            onBack = {},
        )
    }
}
