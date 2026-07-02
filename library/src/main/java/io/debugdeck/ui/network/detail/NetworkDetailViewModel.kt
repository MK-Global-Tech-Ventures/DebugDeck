package io.debugdeck.ui.network.detail

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.debugdeck.DebugDeck
import io.debugdeck.R
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.ui.navigation.DebugDeckRoutes
import io.debugdeck.ui.network.detail.util.ShareSection
import io.debugdeck.ui.network.detail.util.copySelectedSections
import io.debugdeck.ui.network.detail.util.copyToClipboard
import io.debugdeck.ui.network.detail.util.shareSelectedSectionsAsFile
import io.debugdeck.ui.network.detail.util.toCurlCommand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** UI state for [NetworkDetailScreen]. */
internal data class NetworkDetailUiState(
    val transaction: NetworkTransaction? = null,
    val isLoading: Boolean = true,
    val selectedTab: DetailTab = DetailTab.OVERVIEW,
    val revealedHeaders: Set<String> = emptySet(),
    val error: String? = null,
)

internal class NetworkDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = DebugDeck.repositoryFor(application)
    private val transactionId: Long = savedStateHandle.get<Long>(DebugDeckRoutes.NETWORK_DETAIL_ARG) ?: -1L

    private val _uiState = MutableStateFlow(NetworkDetailUiState())
    val uiState: StateFlow<NetworkDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getById(transactionId).collect { transaction ->
                _uiState.update { it.copy(transaction = transaction, isLoading = false) }
            }
        }
    }

    fun selectTab(tab: DetailTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleHeaderReveal(headerKey: String) {
        _uiState.update { state ->
            val revealed = state.revealedHeaders
            state.copy(revealedHeaders = if (headerKey in revealed) revealed - headerKey else revealed + headerKey)
        }
    }

    fun copyBody(context: Context) {
        val body = _uiState.value.transaction?.responseBody ?: return
        context.copyToClipboard(context.getString(R.string.debugdeck_section_response_body), body)
        showCopiedToast(context)
    }

    fun copyAsCurl(context: Context) {
        val transaction = _uiState.value.transaction ?: return
        context.copyToClipboard(context.getString(R.string.debugdeck_action_curl), transaction.toCurlCommand())
        showCopiedToast(context)
    }

    fun copySelectedSections(context: Context, sections: Set<ShareSection>) {
        val transaction = _uiState.value.transaction ?: return
        context.copySelectedSections(transaction, sections, redactedKeys())
        showCopiedToast(context)
    }

    fun shareSelectedSectionsAsFile(context: Context, sections: Set<ShareSection>) {
        val transaction = _uiState.value.transaction ?: return
        context.shareSelectedSectionsAsFile(transaction, sections, redactedKeys())
    }

    private fun redactedKeys(): Set<String> =
        DebugDeck.currentConfig().redactHeaders.map { it.lowercase() }.toSet()

    private fun showCopiedToast(context: Context) {
        Toast.makeText(context, context.getString(R.string.debugdeck_toast_copied), Toast.LENGTH_SHORT).show()
    }
}
