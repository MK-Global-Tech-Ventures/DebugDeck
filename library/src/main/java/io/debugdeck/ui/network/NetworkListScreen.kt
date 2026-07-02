package io.debugdeck.ui.network

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.debugdeck.ui.components.DebugDeckSearchBar
import io.debugdeck.ui.network.components.NetworkFilterChip
import io.debugdeck.ui.network.components.TransactionCard
import io.debugdeck.ui.theme.MethodPatchBg
import io.debugdeck.ui.theme.MethodPatchText
import io.debugdeck.ui.theme.StatusErrorBg
import io.debugdeck.ui.theme.StatusErrorText
import io.debugdeck.ui.theme.StatusInfoBg
import io.debugdeck.ui.theme.StatusInfoText
import io.debugdeck.ui.theme.StatusPendingBg
import io.debugdeck.ui.theme.StatusPendingText
import io.debugdeck.ui.theme.StatusSuccessBg
import io.debugdeck.ui.theme.StatusSuccessText
import io.debugdeck.ui.theme.StatusWarningBg
import io.debugdeck.ui.theme.StatusWarningText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NetworkListScreen(
    onTransactionClick: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: NetworkListViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NetworkListScreenContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onMethodFilterChange = viewModel::onMethodFilterChange,
        onStatusFilterChange = viewModel::onStatusFilterChange,
        onClearAll = viewModel::clearAll,
        onTransactionClick = onTransactionClick,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NetworkListScreenContent(
    uiState: NetworkListUiState,
    onSearchQueryChange: (String) -> Unit,
    onMethodFilterChange: (MethodFilter) -> Unit,
    onStatusFilterChange: (StatusFilter) -> Unit,
    onClearAll: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onBack: () -> Unit,
) {
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    val activeFilterCount = (if (uiState.methodFilter != MethodFilter.ALL) 1 else 0) +
        (if (uiState.statusFilter != StatusFilter.ALL) 1 else 0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Network Inspector") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showFilterSheet = true }) {
                        BadgedBox(
                            badge = {
                                if (activeFilterCount > 0) {
                                    Badge { Text(activeFilterCount.toString()) }
                                }
                            },
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = "Filters")
                        }
                    }
                    IconButton(onClick = onClearAll) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear all")
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            DebugDeckSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search by URL, host, or path",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (uiState.transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (activeFilterCount > 0) {
                            "No requests match your filters"
                        } else {
                            "No requests captured yet"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(uiState.transactions, key = { it.id }) { transaction ->
                        TransactionCard(
                            transaction = transaction,
                            onClick = { onTransactionClick(transaction.id) },
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            uiState = uiState,
            onMethodFilterChange = onMethodFilterChange,
            onStatusFilterChange = onStatusFilterChange,
            onDismiss = { showFilterSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(
    uiState: NetworkListUiState,
    onMethodFilterChange: (MethodFilter) -> Unit,
    onStatusFilterChange: (StatusFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val hasActiveFilters = uiState.methodFilter != MethodFilter.ALL || uiState.statusFilter != StatusFilter.ALL

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Filters",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                TextButton(
                    onClick = {
                        onMethodFilterChange(MethodFilter.ALL)
                        onStatusFilterChange(StatusFilter.ALL)
                    },
                    enabled = hasActiveFilters,
                ) {
                    Text("Reset")
                }
            }

            FilterChipGroup(
                title = "Method",
                modifier = Modifier.padding(top = 12.dp),
            ) {
                MethodFilter.entries.forEach { filter ->
                    val (bg, text) = filter.accentColors()
                    NetworkFilterChip(
                        selected = uiState.methodFilter == filter,
                        label = filter.name,
                        accentBg = bg,
                        accentText = text,
                        onClick = { onMethodFilterChange(filter) },
                    )
                }
            }

            FilterChipGroup(
                title = "Status",
                modifier = Modifier.padding(top = 20.dp),
            ) {
                StatusFilter.entries.forEach { filter ->
                    val (bg, text) = filter.accentColors()
                    NetworkFilterChip(
                        selected = uiState.statusFilter == filter,
                        label = filter.label(),
                        accentBg = bg,
                        accentText = text,
                        onClick = { onStatusFilterChange(filter) },
                    )
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            ) {
                Text("Show ${uiState.transactions.size} results")
            }
        }
    }
}

@Composable
private fun FilterChipGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}

private fun StatusFilter.label(): String = when (this) {
    StatusFilter.ALL -> "ALL"
    StatusFilter.SUCCESS_2XX -> "2xx"
    StatusFilter.CLIENT_ERROR_4XX -> "4xx"
    StatusFilter.SERVER_ERROR_5XX -> "5xx"
    StatusFilter.FAILED -> "FAILED"
}

private fun MethodFilter.accentColors(): Pair<Color, Color> = when (this) {
    MethodFilter.ALL -> StatusPendingBg to StatusPendingText
    MethodFilter.GET -> StatusInfoBg to StatusInfoText
    MethodFilter.POST -> StatusSuccessBg to StatusSuccessText
    MethodFilter.PUT -> StatusWarningBg to StatusWarningText
    MethodFilter.DELETE -> StatusErrorBg to StatusErrorText
    MethodFilter.PATCH -> MethodPatchBg to MethodPatchText
}

private fun StatusFilter.accentColors(): Pair<Color, Color> = when (this) {
    StatusFilter.ALL -> StatusPendingBg to StatusPendingText
    StatusFilter.SUCCESS_2XX -> StatusSuccessBg to StatusSuccessText
    StatusFilter.CLIENT_ERROR_4XX -> StatusWarningBg to StatusWarningText
    StatusFilter.SERVER_ERROR_5XX -> StatusErrorBg to StatusErrorText
    StatusFilter.FAILED -> StatusErrorBg to StatusErrorText
}
