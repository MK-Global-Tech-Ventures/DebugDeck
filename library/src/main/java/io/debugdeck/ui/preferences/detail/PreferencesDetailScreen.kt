package io.debugdeck.ui.preferences.detail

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
import androidx.compose.material.icons.outlined.List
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.debugdeck.preferences.model.PreferenceEntry
import io.debugdeck.ui.components.DebugDeckSearchBar
import io.debugdeck.ui.components.KeyValueCard
import io.debugdeck.ui.network.detail.components.CountBadge
import io.debugdeck.ui.network.detail.components.DetailSectionCard
import io.debugdeck.ui.network.detail.components.EmptyStateCard
import io.debugdeck.ui.network.detail.components.SectionHeader
import io.debugdeck.ui.network.detail.util.formatAsDateTime
import io.debugdeck.ui.network.detail.util.toReadableSize
import io.debugdeck.ui.preferences.detail.components.PreferenceEntryRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PreferencesDetailScreen(
    onBack: () -> Unit,
    viewModel: PreferencesDetailViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PreferencesDetailScreenContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRefresh = viewModel::refresh,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PreferencesDetailScreenContent(
    uiState: PreferencesDetailUiState,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.fileName,
                        fontFamily = FontFamily.Monospace,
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
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            DebugDeckSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search keys",
                modifier = Modifier.padding(bottom = 16.dp),
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }

            DetailSectionCard {
                SectionHeader(title = "File Info", icon = Icons.Outlined.Info)
                KeyValueCard(label = "Format", value = "XML")
                Spacer(Modifier.height(8.dp))
                KeyValueCard(label = "Size", value = uiState.sizeBytes.toReadableSize())
                Spacer(Modifier.height(8.dp))
                KeyValueCard(label = "Last Modified", value = uiState.lastModified.formatAsDateTime())
            }

            Spacer(Modifier.height(20.dp))

            DetailSectionCard {
                SectionHeader(
                    title = "Preferences",
                    icon = Icons.Outlined.List,
                    trailingContent = { CountBadge(uiState.entries.size) },
                )
                if (uiState.entries.isEmpty()) {
                    EmptyStateCard(
                        text = if (uiState.allEntries.isEmpty()) "No entries" else "No keys match your search",
                    )
                } else {
                    uiState.entries.forEachIndexed { index, entry: PreferenceEntry ->
                        if (index > 0) Spacer(Modifier.height(8.dp))
                        PreferenceEntryRow(entry)
                    }
                }
            }
        }
    }
}
