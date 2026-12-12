package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE trxId = :trxId LIMIT 1")
    suspend fun getByTrxId(trxId: String): TransactionEntity?

    @Query("SELECT * FROM transactions ORDER BY receivedAt DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY receivedAt DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE status = 'FAILED' ORDER BY receivedAt DESC")
    suspend fun getFailedTransactions(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE status = 'PENDING_SYNC' ORDER BY receivedAt ASC")
    suspend fun getPendingSyncTransactions(): List<TransactionEntity>

    // B.7 Aggregate Queries (exact Room SQL aggregations)

    @Query("SELECT COUNT(*) FROM transactions WHERE status IN ('SENT', 'PENDING_APPROVAL', 'APPROVED')")
    fun getSmsSentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM transactions WHERE status = 'FAILED'")
    fun getSmsFailedCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE direction = 'CREDIT' AND status = 'PENDING_APPROVAL'")
    fun getPendingBalanceAllTime(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE direction = 'CREDIT' AND status = 'PENDING_APPROVAL' AND receivedAt >= :startOfDayMillis")
    fun getPendingBalanceToday(startOfDayMillis: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE direction = 'CREDIT' AND status = 'APPROVED'")
    fun getApprovedBalanceAllTime(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE direction = 'CREDIT' AND status = 'APPROVED' AND receivedAt >= :startOfDayMillis")
    fun getApprovedBalanceToday(startOfDayMillis: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE direction = 'CREDIT' AND status = 'APPROVED' AND receivedAt >= :startOfWeekMillis")
    fun getApprovedBalanceThisWeek(startOfWeekMillis: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM transactions")
    fun getTotalTransactionCount(): Flow<Int>

    @Query("UPDATE transactions SET status = :newStatus, syncedAt = :syncedAt, errorMessage = :errorMessage WHERE id = :id")
    suspend fun updateStatus(id: Long, newStatus: String, syncedAt: Long?, errorMessage: String?)

    @Query("UPDATE transactions SET status = :newStatus, syncedAt = :syncedAt WHERE trxId = :trxId")
    suspend fun updateStatusByTrxId(trxId: String, newStatus: String, syncedAt: Long?)

    @Query("UPDATE transactions SET retryCount = retryCount + 1, status = :status, errorMessage = :errorMessage WHERE id = :id")
    suspend fun incrementRetryCount(id: Long, status: String, errorMessage: String?)

    @Query("UPDATE transactions SET status = 'PENDING_SYNC', retryCount = 0, errorMessage = null WHERE status = 'FAILED'")
    suspend fun resetFailedTransactions(): Int
}
