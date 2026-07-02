package io.debugdeck.ui.database.tables

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.debugdeck.database.DatabaseRepository
import io.debugdeck.database.model.DatabaseTable
import io.debugdeck.ui.navigation.DebugDeckRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class DatabaseTablesUiState(
    val databaseName: String = "",
    val allTables: List<DatabaseTable> = emptyList(),
    val searchQuery: String = "",
    val sqlQuery: String = "",
    val isLoading: Boolean = true,
) {
    val tables: List<DatabaseTable>
        get() = if (searchQuery.isBlank()) {
            allTables
        } else {
            allTables.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
}

internal class DatabaseTablesViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = DatabaseRepository(application)
    private val databaseName: String =
        savedStateHandle.get<String>(DebugDeckRoutes.DATABASE_TABLES_ARG).orEmpty()

    private val _uiState = MutableStateFlow(DatabaseTablesUiState(databaseName = databaseName))
    val uiState: StateFlow<DatabaseTablesUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val tables = repository.listTables(databaseName)
            _uiState.update { it.copy(allTables = tables, isLoading = false) }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onSqlQueryChange(sql: String) {
        _uiState.update { it.copy(sqlQuery = sql) }
    }

    fun browseTableSql(tableName: String): String = repository.browseTableQuery(tableName)
}
