package io.debugdeck.ui.network

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.debugdeck.DebugDeck
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.network.repository.NetworkTransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal enum class MethodFilter { ALL, GET, POST, PUT, DELETE, PATCH }

internal enum class StatusFilter { ALL, SUCCESS_2XX, CLIENT_ERROR_4XX, SERVER_ERROR_5XX, FAILED }

internal data class NetworkListUiState(
    val transactions: List<NetworkTransaction> = emptyList(),
    val searchQuery: String = "",
    val methodFilter: MethodFilter = MethodFilter.ALL,
    val statusFilter: StatusFilter = StatusFilter.ALL,
)

internal class NetworkListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NetworkTransactionRepository = DebugDeck.repositoryFor(application)

    private val searchQuery = MutableStateFlow("")
    private val methodFilter = MutableStateFlow(MethodFilter.ALL)
    private val statusFilter = MutableStateFlow(StatusFilter.ALL)

    val uiState: StateFlow<NetworkListUiState> = combine(
        repository.getAll(),
        searchQuery,
        methodFilter,
        statusFilter,
    ) { transactions, query, method, status ->
        NetworkListUiState(
            transactions = transactions.filterBy(query, method, status),
            searchQuery = query,
            methodFilter = method,
            statusFilter = status,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = NetworkListUiState(),
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onMethodFilterChange(filter: MethodFilter) {
        methodFilter.value = filter
    }

    fun onStatusFilterChange(filter: StatusFilter) {
        statusFilter.value = filter
    }

    fun clearAll() {
        viewModelScope.launch { repository.clear() }
    }

    private fun List<NetworkTransaction>.filterBy(
        query: String,
        method: MethodFilter,
        status: StatusFilter,
    ): List<NetworkTransaction> = filter { transaction ->
        val matchesQuery = query.isBlank() ||
            transaction.url.contains(query, ignoreCase = true) ||
            transaction.host.contains(query, ignoreCase = true) ||
            transaction.path.contains(query, ignoreCase = true)

        val matchesMethod = method == MethodFilter.ALL || transaction.method.equals(method.name, ignoreCase = true)

        val matchesStatus = when (status) {
            StatusFilter.ALL -> true
            StatusFilter.SUCCESS_2XX -> transaction.isSuccessful
            StatusFilter.CLIENT_ERROR_4XX -> transaction.isClientError
            StatusFilter.SERVER_ERROR_5XX -> transaction.isServerError
            StatusFilter.FAILED -> transaction.isFailed
        }

        matchesQuery && matchesMethod && matchesStatus
    }
}
