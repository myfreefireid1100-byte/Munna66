package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = RawSmsLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["rawSmsId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["rawSmsId"]),
        Index(value = ["trxId"]),
        Index(value = ["status"]),
        Index(value = ["direction"]),
        Index(value = ["receivedAt"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val rawSmsId: Long,
    val provider: String,
    val subType: String,
    val direction: String,
    val amount: Double,
    val fee: Double,
    val balanceAfter: Double,
    val trxId: String?,
    val counterpartyPhone: String?,
    val merchantName: String?,
    val smsTimestamp: String,
    val status: String,
    val syncedAt: Long? = null,
    val retryCount: Int = 0,
    val errorMessage: String? = null,
    val rawMessage: String,
    val receivedAt: Long = System.currentTimeMillis()
)
