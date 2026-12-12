package com.example.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.api.WebhookApi
import com.example.data.api.WebhookTransactionPayload
import com.example.data.local.AppDatabase
import com.example.data.preferences.AppPreferences
import com.example.domain.model.TransactionDirection
import com.example.domain.model.TransactionStatus

class WebhookForwardWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_TRANSACTION_ID = "key_transaction_id"
        private const val TAG = "WebhookForwardWorker"
        private const val MAX_RETRIES = 5
    }

    override suspend fun doWork(): Result {
        val transactionId = inputData.getLong(KEY_TRANSACTION_ID, -1L)
        if (transactionId == -1L) {
            Log.e(TAG, "Missing transaction ID")
            return Result.failure()
        }

        val db = AppDatabase.getInstance(applicationContext)
        val txDao = db.transactionDao()
        val tx = txDao.getById(transactionId) ?: run {
            Log.e(TAG, "Transaction #$transactionId not found in database")
            return Result.failure()
        }

        val prefs = AppPreferences(applicationContext)
        val forwardDebits = prefs.getForwardDebitsSync()

        // Direction rule (B.6): CREDIT by default; DEBIT forwarding is an opt-in Settings toggle
        if (tx.direction == TransactionDirection.DEBIT.name && !forwardDebits) {
            Log.d(TAG, "Skipping webhook forward for DEBIT transaction #$transactionId (opt-in disabled)")
            txDao.updateStatus(
                id = transactionId,
                newStatus = TransactionStatus.SENT.name,
                syncedAt = System.currentTimeMillis(),
                errorMessage = null
            )
            return Result.success()
        }

        val webhookUrl = prefs.getWebhookUrlSync()
        val secretKey = prefs.getSecretKeySync()
        val deviceId = prefs.getDeviceIdSync()

        if (webhookUrl.isBlank() || webhookUrl.contains("example.com")) {
            // Unconfigured or default URL - mark as PENDING_APPROVAL / SENT locally
            Log.w(TAG, "Webhook URL not configured, marking transaction as local PENDING_APPROVAL")
            txDao.updateStatus(
                id = transactionId,
                newStatus = TransactionStatus.PENDING_APPROVAL.name,
                syncedAt = System.currentTimeMillis(),
                errorMessage = "Webhook URL not configured"
            )
            return Result.success()
        }

        val payload = WebhookTransactionPayload(
            provider = tx.provider,
            subType = tx.subType,
            direction = tx.direction,
            amount = tx.amount,
            fee = tx.fee,
            balanceAfter = tx.balanceAfter,
            trxId = tx.trxId,
            counterparty = tx.counterpartyPhone,
            smsTimestamp = tx.smsTimestamp,
            rawMessage = tx.rawMessage,
            deviceId = deviceId
        )

        val api = WebhookApi.create()

        try {
            val response = api.postTransaction(
                fullUrl = webhookUrl,
                authorization = "Bearer $secretKey",
                deviceId = deviceId,
                payload = payload
            )

            if (response.isSuccessful) {
                val body = response.body()
                val newStatus = when (body?.status?.uppercase()) {
                    "APPROVED" -> TransactionStatus.APPROVED.name
                    "PENDING_APPROVAL" -> TransactionStatus.PENDING_APPROVAL.name
                    "SENT" -> TransactionStatus.SENT.name
                    else -> TransactionStatus.PENDING_APPROVAL.name
                }

                txDao.updateStatus(
                    id = transactionId,
                    newStatus = newStatus,
                    syncedAt = System.currentTimeMillis(),
                    errorMessage = null
                )
                Log.d(TAG, "Successfully forwarded transaction #$transactionId, new status: $newStatus")
                return Result.success()
            } else {
                val errorMsg = "HTTP ${response.code()}: ${response.message()}"
                Log.w(TAG, "Webhook failed for #$transactionId, error: $errorMsg, attempt: $runAttemptCount")

                if (runAttemptCount < MAX_RETRIES) {
                    txDao.incrementRetryCount(transactionId, TransactionStatus.PENDING_SYNC.name, errorMsg)
                    return Result.retry()
                } else {
                    txDao.updateStatus(transactionId, TransactionStatus.FAILED.name, null, "Exhausted retries: $errorMsg")
                    return Result.failure()
                }
            }
        } catch (e: Exception) {
            val errorMsg = e.message ?: "Network error"
            Log.e(TAG, "Exception forwarding #$transactionId: $errorMsg", e)

            if (runAttemptCount < MAX_RETRIES) {
                txDao.incrementRetryCount(transactionId, TransactionStatus.PENDING_SYNC.name, errorMsg)
                return Result.retry()
            } else {
                txDao.updateStatus(transactionId, TransactionStatus.FAILED.name, null, "Exhausted retries: $errorMsg")
                return Result.failure()
            }
        }
    }
}
