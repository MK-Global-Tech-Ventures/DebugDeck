package io.debugdeck.ui.files.detail

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.debugdeck.files.model.FileEntry
import io.debugdeck.files.model.FilePreview
import io.debugdeck.ui.theme.DebugDeckTheme

private val previewEntry = FileEntry(
    name = "session.json",
    path = "files/session.json",
    isDirectory = false,
    sizeBytes = 4213,
    lastModified = System.currentTimeMillis(),
)

@Preview(showBackground = true, name = "File Detail Text Light")
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, name = "File Detail Text Dark")
@Composable
private fun FileDetailScreenTextPreview() {
    DebugDeckTheme {
        FileDetailScreenContent(
            uiState = FileDetailUiState(
                entry = previewEntry,
                preview = FilePreview.Text(
                    content = """{"userId":"abc123","lastSync":1772582400000,"active":true}""",
                    truncated = false,
                ),
                isLoading = false,
            ),
            onRefresh = {},
            onShare = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "File Detail Binary")
@Composable
private fun FileDetailScreenBinaryPreview() {
    DebugDeckTheme {
        FileDetailScreenContent(
            uiState = FileDetailUiState(
                entry = previewEntry.copy(name = "avatar.png", sizeBytes = 182_442),
                preview = FilePreview.Binary(sizeBytes = 182_442),
                isLoading = false,
            ),
            onRefresh = {},
            onShare = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "File Detail Error")
@Composable
private fun FileDetailScreenErrorPreview() {
    DebugDeckTheme {
        FileDetailScreenContent(
            uiState = FileDetailUiState(
                entry = previewEntry,
                preview = FilePreview.Error("Permission denied"),
                isLoading = false,
            ),
            onRefresh = {},
            onShare = {},
            onBack = {},
        )
    }
}
