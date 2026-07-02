package io.debugdeck.ui.preferences

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.debugdeck.preferences.PreferencesRepository
import io.debugdeck.preferences.model.PreferenceFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class PreferencesListUiState(
    val allFiles: List<PreferenceFile> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
) {
    val files: List<PreferenceFile>
        get() = if (searchQuery.isBlank()) {
            allFiles
        } else {
            allFiles.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
}

internal class PreferencesListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application)

    private val _uiState = MutableStateFlow(PreferencesListUiState())
    val uiState: StateFlow<PreferencesListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val files = repository.listFiles()
            _uiState.update { it.copy(allFiles = files, isLoading = false) }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
