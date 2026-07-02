package io.debugdeck.ui.database

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.debugdeck.database.DatabaseRepository
import io.debugdeck.database.model.DatabaseFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class DatabaseListUiState(
    val allDatabases: List<DatabaseFile> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
) {
    val databases: List<DatabaseFile>
        get() = if (searchQuery.isBlank()) {
            allDatabases
        } else {
            allDatabases.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
}

internal class DatabaseListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DatabaseRepository(application)

    private val _uiState = MutableStateFlow(DatabaseListUiState())
    val uiState: StateFlow<DatabaseListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val databases = repository.listDatabases()
            _uiState.update { it.copy(allDatabases = databases, isLoading = false) }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
