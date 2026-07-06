package io.debugdeck.ui.preferences.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.debugdeck.preferences.PreferencesRepository
import io.debugdeck.preferences.model.PreferenceEntry
import io.debugdeck.ui.navigation.DebugDeckRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class PreferencesDetailUiState(
    val fileName: String = "",
    val sizeBytes: Long = 0,
    val lastModified: Long = 0,
    val allEntries: List<PreferenceEntry> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
) {
    val entries: List<PreferenceEntry>
        get() = if (searchQuery.isBlank()) {
            allEntries
        } else {
            allEntries.filter { it.key.contains(searchQuery, ignoreCase = true) }
        }
}

internal class PreferencesDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application)
    private val fileName: String = savedStateHandle.get<String>(DebugDeckRoutes.PREFERENCES_DETAIL_ARG).orEmpty()

    private val _uiState = MutableStateFlow(PreferencesDetailUiState(fileName = fileName))
    val uiState: StateFlow<PreferencesDetailUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val entries = repository.readEntries(fileName)
            val metadata = repository.fileMetadata(fileName)
            _uiState.update {
                it.copy(
                    allEntries = entries,
                    sizeBytes = metadata.sizeBytes,
                    lastModified = metadata.lastModified,
                    isLoading = false,
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
