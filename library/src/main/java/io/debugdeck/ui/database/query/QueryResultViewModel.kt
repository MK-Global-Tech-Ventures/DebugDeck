package io.debugdeck.ui.database.query

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.debugdeck.database.DatabaseRepository
import io.debugdeck.database.model.QueryResult
import io.debugdeck.ui.navigation.DebugDeckRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class QueryResultUiState(
    val title: String = "",
    val isLoading: Boolean = true,
    val result: QueryResult? = null,
)

internal class QueryResultViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = DatabaseRepository(application)
    private val databaseName: String =
        savedStateHandle.get<String>(DebugDeckRoutes.DATABASE_QUERY_DB_ARG).orEmpty()
    private val sql: String =
        savedStateHandle.get<String>(DebugDeckRoutes.DATABASE_QUERY_SQL_ARG).orEmpty()
    private val title: String =
        savedStateHandle.get<String>(DebugDeckRoutes.DATABASE_QUERY_TITLE_ARG).orEmpty()

    private val _uiState = MutableStateFlow(QueryResultUiState(title = title))
    val uiState: StateFlow<QueryResultUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.runQuery(databaseName, sql)
            _uiState.update { it.copy(result = result, isLoading = false) }
        }
    }
}
