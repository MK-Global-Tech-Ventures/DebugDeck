package io.debugdeck.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import io.debugdeck.db.entity.NetworkTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NetworkTransactionDao {

    @Insert
    suspend fun insert(transaction: NetworkTransactionEntity): Long

    @Update
    suspend fun update(transaction: NetworkTransactionEntity)

    @Query("SELECT * FROM network_transactions ORDER BY requestDate DESC")
    fun getAll(): Flow<List<NetworkTransactionEntity>>

    @Query("SELECT * FROM network_transactions WHERE id = :id")
    fun getById(id: Long): Flow<NetworkTransactionEntity?>

    @Query("DELETE FROM network_transactions")
    suspend fun deleteAll()

    @Query("DELETE FROM network_transactions WHERE requestDate < :timestamp")
    suspend fun deleteOlderThan(timestamp: Long)

    @Query("SELECT COUNT(*) FROM network_transactions")
    fun countAll(): Flow<Int>

    @Query(
        "DELETE FROM network_transactions WHERE id NOT IN " +
            "(SELECT id FROM network_transactions ORDER BY requestDate DESC LIMIT :keep)"
    )
    suspend fun trimToMostRecent(keep: Int)
}
