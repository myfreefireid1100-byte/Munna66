package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "raw_sms_log",
    indices = [
        Index(value = ["messageHash"]),
        Index(value = ["receivedAt"])
    ]
)
data class RawSmsLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sender: String,
    val rawBody: String,
    val receivedAt: Long,
    val sourceLayer: String,
    val messageHash: String
)
