package io.debugdeck.ui.database.tables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.debugdeck.database.model.DatabaseTable
import io.debugdeck.ui.components.DebugDeckSearchBar
import io.debugdeck.ui.database.tables.components.DatabaseTableCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatabaseTablesScreen(
    onOpenQueryResult: (databaseName: String, title: String, sql: String) -> Unit,
    onBack: () -> Unit,
    viewModel: DatabaseTablesViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DatabaseTablesScreenContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSqlQueryChange = viewModel::onSqlQueryChange,
        onRefresh = viewModel::refresh,
        onTableClick = { table ->
            onOpenQueryResult(uiState.databaseName, table.name, viewModel.browseTableSql(table.name))
        },
        onRunQuery = {
            onOpenQueryResult(uiState.databaseName, "Custom Query", uiState.sqlQuery)
        },
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatabaseTablesScreenContent(
    uiState: DatabaseTablesUiState,
    onSearchQueryChange: (String) -> Unit,
    onSqlQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onTableClick: (DatabaseTable) -> Unit,
    onRunQuery: () -> Unit,
    onBack: () -> Unit,
) {
    var showQuerySheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.databaseName,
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
                    IconButton(onClick = { showQuerySheet = true }) {
                        BadgedBox(
                            badge = { if (uiState.sqlQuery.isNotBlank()) Badge() },
                        ) {
                            Icon(Icons.Filled.Code, contentDescription = "SQL query")
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            DebugDeckSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search tables",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            when {
                uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                uiState.tables.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (uiState.allTables.isEmpty()) "No tables found" else "No tables match your search",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(uiState.tables, key = { it.name }) { table: DatabaseTable ->
                        DatabaseTableCard(table = table, onClick = { onTableClick(table) })
                    }
                }
            }
        }
    }

    if (showQuerySheet) {
        QueryBottomSheet(
            sqlQuery = uiState.sqlQuery,
            onSqlQueryChange = onSqlQueryChange,
            onRunQuery = {
                showQuerySheet = false
                onRunQuery()
            },
            onDismiss = { showQuerySheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QueryBottomSheet(
    sqlQuery: String,
    onSqlQueryChange: (String) -> Unit,
    onRunQuery: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            Text(
                text = "SQL Query",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Read-only - only SELECT statements are allowed",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 16.dp),
            )
            OutlinedTextField(
                value = sqlQuery,
                onValueChange = onSqlQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("SELECT * FROM ...") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                maxLines = 6,
            )
            Button(
                onClick = onRunQuery,
                enabled = sqlQuery.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                Text("Run query")
            }
        }
    }
}
