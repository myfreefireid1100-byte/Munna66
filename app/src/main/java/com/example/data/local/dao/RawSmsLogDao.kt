package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.RawSmsLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RawSmsLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: RawSmsLogEntity): Long

    @Query("SELECT * FROM raw_sms_log WHERE messageHash = :hash AND receivedAt >= :sinceTimestamp LIMIT 1")
    suspend fun findRecentByHash(hash: String, sinceTimestamp: Long): RawSmsLogEntity?

    @Query("SELECT * FROM raw_sms_log ORDER BY receivedAt DESC")
    fun getAllLogs(): Flow<List<RawSmsLogEntity>>

    @Query("SELECT * FROM raw_sms_log ORDER BY receivedAt DESC")
    suspend fun getAllLogsList(): List<RawSmsLogEntity>

    @Query("SELECT * FROM raw_sms_log WHERE sourceLayer = :layer ORDER BY receivedAt DESC")
    fun getLogsByLayer(layer: String): Flow<List<RawSmsLogEntity>>

    @Query("SELECT COUNT(*) FROM raw_sms_log")
    fun getCount(): Flow<Int>

    @Query("DELETE FROM raw_sms_log WHERE receivedAt < :cutoffMillis")
    suspend fun deleteLogsOlderThan(cutoffMillis: Long): Int
}
