package io.debugdeck.network.repository

import android.content.Context
import io.debugdeck.db.DebugDeckDatabase
import io.debugdeck.db.dao.NetworkTransactionDao
import io.debugdeck.db.entity.NetworkTransactionEntity
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.network.model.TransactionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class NetworkTransactionRepository(context: Context) {

    private val dao: NetworkTransactionDao = DebugDeckDatabase.getInstance(context).networkTransactionDao()

    suspend fun insert(transaction: NetworkTransaction): Long =
        dao.insert(transaction.toEntity())

    suspend fun update(transaction: NetworkTransaction) {
        dao.update(transaction.toEntity())
    }

    fun getAll(): Flow<List<NetworkTransaction>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }

    fun getById(id: Long): Flow<NetworkTransaction?> =
        dao.getById(id).map { it?.toDomain() }

    suspend fun clear() {
        dao.deleteAll()
    }

    fun count(): Flow<Int> = dao.countAll()

    suspend fun trimToMostRecent(maxTransactions: Int) {
        dao.trimToMostRecent(maxTransactions)
    }

    private fun NetworkTransaction.toEntity(): NetworkTransactionEntity =
        NetworkTransactionEntity(
            id = id,
            method = method,
            url = url,
            host = host,
            path = path,
            scheme = scheme,
            requestDate = requestDate,
            responseDate = responseDate,
            durationMs = durationMs,
            requestContentLength = requestContentLength,
            responseContentLength = responseContentLength,
            requestHeaders = requestHeaders,
            responseHeaders = responseHeaders,
            requestBody = requestBody,
            responseBody = responseBody,
            responseCode = responseCode,
            error = error,
            statusType = status.toStatusType(),
        )

    private fun NetworkTransactionEntity.toDomain(): NetworkTransaction =
        NetworkTransaction(
            id = id,
            method = method,
            url = url,
            host = host,
            path = path,
            scheme = scheme,
            requestDate = requestDate,
            responseDate = responseDate,
            durationMs = durationMs,
            requestContentLength = requestContentLength,
            responseContentLength = responseContentLength,
            requestHeaders = requestHeaders,
            responseHeaders = responseHeaders,
            requestBody = requestBody,
            responseBody = responseBody,
            responseCode = responseCode,
            error = error,
            status = statusType.toTransactionStatus(error),
        )

    private fun TransactionStatus.toStatusType(): String = when (this) {
        is TransactionStatus.Requested -> STATUS_REQUESTED
        is TransactionStatus.Complete -> STATUS_COMPLETE
        is TransactionStatus.Failed -> STATUS_FAILED
    }

    private fun String.toTransactionStatus(error: String?): TransactionStatus = when (this) {
        STATUS_COMPLETE -> TransactionStatus.Complete
        STATUS_FAILED -> TransactionStatus.Failed(error.orEmpty())
        else -> TransactionStatus.Requested
    }

    private companion object {
        const val STATUS_REQUESTED = "REQUESTED"
        const val STATUS_COMPLETE = "COMPLETE"
        const val STATUS_FAILED = "FAILED"
    }
}
