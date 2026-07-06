package io.debugdeck.ui.files.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.debugdeck.files.model.FilePreview
import io.debugdeck.ui.components.ErrorCard
import io.debugdeck.ui.components.KeyValueCard
import io.debugdeck.ui.network.detail.components.DetailSectionCard
import io.debugdeck.ui.network.detail.components.EmptyStateCard
import io.debugdeck.ui.network.detail.components.JsonBodyViewer
import io.debugdeck.ui.network.detail.components.SectionHeader
import io.debugdeck.ui.network.detail.util.fileFormatLabel
import io.debugdeck.ui.network.detail.util.formatAsDateTime
import io.debugdeck.ui.network.detail.util.toReadableSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FileDetailScreen(
    onBack: () -> Unit,
    viewModel: FileDetailViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FileDetailScreenContent(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onShare = viewModel::share,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FileDetailScreenContent(
    uiState: FileDetailUiState,
    onRefresh: () -> Unit,
    onShare: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.entry?.name.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share file")
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                },
            )
        },
    ) { padding ->
        if (uiState.isLoading || uiState.entry == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val entry = uiState.entry
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            DetailSectionCard {
                SectionHeader(title = "File Info", icon = Icons.Outlined.Info)
                KeyValueCard(label = "Path", value = entry.path)
                Spacer(Modifier.height(8.dp))
                KeyValueCard(label = "Format", value = entry.name.fileFormatLabel())
                Spacer(Modifier.height(8.dp))
                KeyValueCard(label = "Size", value = entry.sizeBytes.toReadableSize())
                Spacer(Modifier.height(8.dp))
                KeyValueCard(label = "Last Modified", value = entry.lastModified.formatAsDateTime())
            }

            Spacer(Modifier.height(20.dp))

            SectionHeader(title = "Content", icon = Icons.Outlined.InsertDriveFile)
            when (val preview = uiState.preview) {
                is FilePreview.Text -> Column {
                    if (preview.truncated) {
                        Text(
                            text = "Truncated preview - file is larger than what's shown",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    JsonBodyViewer(preview.content)
                }

                is FilePreview.Binary -> EmptyStateCard(text = "Binary file - ${preview.sizeBytes.toReadableSize()}")

                is FilePreview.Error -> ErrorCard(preview.message)

                null -> Unit
            }
        }
    }
}
