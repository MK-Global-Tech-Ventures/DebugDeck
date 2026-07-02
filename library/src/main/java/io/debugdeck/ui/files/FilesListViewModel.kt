package io.debugdeck.ui.files

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.debugdeck.files.FilesRepository
import io.debugdeck.files.model.FileEntry
import io.debugdeck.ui.navigation.DebugDeckRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class FilesListUiState(
    val path: String = "",
    val allEntries: List<FileEntry> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
) {
    val entries: List<FileEntry>
        get() = if (searchQuery.isBlank()) {
            allEntries
        } else {
            allEntries.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }

    /** Empty string means the app's data directory root - shown as "Files" rather than a blank title. */
    val title: String get() = path.ifEmpty { "Files" }
}

internal class FilesListViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = FilesRepository(application)
    private val path: String = savedStateHandle.get<String>(DebugDeckRoutes.FILES_LIST_ARG).orEmpty()

    private val _uiState = MutableStateFlow(FilesListUiState(path = path))
    val uiState: StateFlow<FilesListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val entries = repository.listEntries(path)
            _uiState.update { it.copy(allEntries = entries, isLoading = false) }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
