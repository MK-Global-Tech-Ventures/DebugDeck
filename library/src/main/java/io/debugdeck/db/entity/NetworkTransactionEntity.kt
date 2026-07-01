package io.debugdeck.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "network_transactions")
data class NetworkTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val method: String,
    val url: String,
    val host: String,
    val path: String,
    val scheme: String,
    val requestDate: Long,
    val responseDate: Long?,
    val durationMs: Long?,
    val requestContentLength: Long?,
    val responseContentLength: Long?,
    val requestHeaders: Map<String, String>,
    val responseHeaders: Map<String, String>,
    val requestBody: String?,
    val responseBody: String?,
    val responseCode: Int?,
    val error: String?,
    val statusType: String,
)
