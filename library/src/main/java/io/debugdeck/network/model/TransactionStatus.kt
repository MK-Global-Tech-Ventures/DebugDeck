package io.debugdeck.network.model

sealed class TransactionStatus {
    data object Requested : TransactionStatus()
    data object Complete : TransactionStatus()
    data class Failed(val error: String) : TransactionStatus()
}
