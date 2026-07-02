package io.debugdeck.ui.files.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.debugdeck.files.FilesRepository
import io.debugdeck.files.model.FileEntry
import io.debugdeck.files.model.FilePreview
import io.debugdeck.ui.files.detail.util.shareFile
import io.debugdeck.ui.navigation.DebugDeckRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class FileDetailUiState(
    val entry: FileEntry? = null,
    val preview: FilePreview? = null,
    val isLoading: Boolean = true,
)

internal class FileDetailViewModel(
    private val application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = FilesRepository(application)
    private val path: String = savedStateHandle.get<String>(DebugDeckRoutes.FILE_DETAIL_ARG).orEmpty()

    private val _uiState = MutableStateFlow(FileDetailUiState())
    val uiState: StateFlow<FileDetailUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val entry = repository.metadata(path)
            val preview = repository.readPreview(path)
            _uiState.update { it.copy(entry = entry, preview = preview, isLoading = false) }
        }
    }

    fun share() {
        viewModelScope.launch {
            val file = repository.prepareForSharing(path)
            application.shareFile(file)
        }
    }
}
