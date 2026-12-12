package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WebhookTransactionPayload(
    @Json(name = "provider") val provider: String,
    @Json(name = "sub_type") val subType: String,
    @Json(name = "direction") val direction: String,
    @Json(name = "amount") val amount: Double,
    @Json(name = "fee") val fee: Double,
    @Json(name = "balance_after") val balanceAfter: Double,
    @Json(name = "trx_id") val trxId: String?,
    @Json(name = "counterparty") val counterparty: String?,
    @Json(name = "sms_timestamp") val smsTimestamp: String,
    @Json(name = "raw_message") val rawMessage: String,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class WebhookResponse(
    @Json(name = "success") val success: Boolean? = true,
    @Json(name = "message") val message: String? = null,
    @Json(name = "status") val status: String? = null, // e.g. "APPROVED", "PENDING_APPROVAL", "RECEIVED"
    @Json(name = "trx_id") val trxId: String? = null
)

@JsonClass(generateAdapter = true)
data class StatusItem(
    @Json(name = "trx_id") val trxId: String,
    @Json(name = "status") val status: String // "APPROVED", "PENDING_APPROVAL", "REJECTED"
)

@JsonClass(generateAdapter = true)
data class StatusSyncResponse(
    @Json(name = "updates") val updates: List<StatusItem> = emptyList()
)
