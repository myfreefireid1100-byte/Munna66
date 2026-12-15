package com.example.domain.pipeline

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.local.AppDatabase
import com.example.data.local.entity.RawSmsLogEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.worker.WebhookForwardWorker
import com.example.domain.model.SourceLayer
import com.example.domain.model.TransactionStatus
import com.example.domain.parser.SmsParser
import java.security.MessageDigest

object SmsIngestPipeline {

    private const val TAG = "SmsIngestPipeline"
    private const val DEDUPE_WINDOW_MILLIS = 10 * 60 * 1000L // 10 minutes

    fun computeMessageHash(sender: String, body: String, timestampMillis: Long): String {
        val minuteBucket = timestampMillis / 60000L
        val input = "$sender|$body|$minuteBucket"
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun enqueue(
        context: Context,
        sender: String,
        body: String,
        timestampMillis: Long = System.currentTimeMillis(),
        sourceLayer: SourceLayer
    ): Boolean {
        val db = AppDatabase.getInstance(context)
        val rawDao = db.rawSmsLogDao()
        val txDao = db.transactionDao()

        val hash = computeMessageHash(sender.trim(), body.trim(), timestampMillis)
        val sinceTimestamp = timestampMillis - DEDUPE_WINDOW_MILLIS

        // Dedupe check
        val existing = rawDao.findRecentByHash(hash, sinceTimestamp)
        if (existing != null) {
            Log.d(TAG, "Duplicate SMS absorbed from ${sourceLayer.name}, matching raw ID: ${existing.id}")
            return false
        }

        // Step 1: Write to raw_sms_log (permanent, append-only)
        val rawEntity = RawSmsLogEntity(
            sender = sender.trim(),
            rawBody = body.trim(),
            receivedAt = timestampMillis,
            sourceLayer = sourceLayer.name,
            messageHash = hash
        )
        val rawSmsId = rawDao.insert(rawEntity)
        Log.d(TAG, "Stored raw SMS #$rawSmsId from ${sourceLayer.name}")

        // Step 2: Parse SMS
        val parsed = SmsParser.parse(sender, body, timestampMillis)

        // Step 3: Anti-Spoofing & Balance Continuity Verification (CK Balance)
        val prefs = com.example.data.preferences.AppPreferences(context)
        val isCheckEnabled = prefs.getCheckBalanceSync()
        val isStrict = prefs.getStrictBalanceRejectSync()
        val previousBalance = prefs.getLastBalance(parsed.provider)

        val balanceCheck = com.example.domain.security.BalanceSecurityVerifier.verify(
            parsed = parsed,
            previousBalance = previousBalance,
            isCheckEnabled = isCheckEnabled
        )

        val isFraudDetected = balanceCheck is com.example.domain.security.BalanceCheckResult.FailedMismatch
        val initialStatus = if (isFraudDetected) TransactionStatus.FAILED.name else TransactionStatus.PENDING_SYNC.name
        val initialError = if (isFraudDetected) {
            (balanceCheck as com.example.domain.security.BalanceCheckResult.FailedMismatch).explanation
        } else null

        if (isFraudDetected) {
            Log.w(TAG, "🚨 [CK BALANCE SECURITY]: $initialError")
        } else {
            // Update recorded baseline balance for this provider if valid
            if (parsed.balanceAfter > 0.0) {
                prefs.setLastBalance(parsed.provider, parsed.balanceAfter)
            }
        }

        // Step 4: Insert into transactions
        val txEntity = TransactionEntity(
            rawSmsId = rawSmsId,
            provider = parsed.provider.displayName,
            subType = parsed.subType.name,
            direction = parsed.direction.name,
            amount = parsed.amount,
            fee = parsed.fee,
            balanceAfter = parsed.balanceAfter,
            trxId = parsed.trxId,
            counterpartyPhone = parsed.counterpartyPhone,
            merchantName = parsed.merchantName,
            smsTimestamp = parsed.smsTimestamp,
            status = initialStatus,
            syncedAt = null,
            retryCount = 0,
            errorMessage = initialError,
            rawMessage = parsed.rawMessage,
            receivedAt = timestampMillis
        )
        val transactionId = txDao.insert(txEntity)
        Log.d(TAG, "Created transaction #$transactionId, provider=${parsed.provider.displayName}, type=${parsed.subType.name}, amount=${parsed.amount}, trxId=${parsed.trxId}, status=$initialStatus")

        // Step 5: Durable forward job via WorkManager (blocked if fraud detected in strict mode)
        if (!isFraudDetected || !isStrict) {
            triggerForwardWorker(context, transactionId)
        } else {
            Log.w(TAG, "Strict mode blocked webhook forward for transaction #$transactionId due to balance spoofing detection.")
        }

        return true
    }

    private fun triggerForwardWorker(context: Context, transactionId: Long) {
        val inputData = Data.Builder()
            .putLong(WebhookForwardWorker.KEY_TRANSACTION_ID, transactionId)
            .build()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<WebhookForwardWorker>()
            .setInputData(inputData)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    suspend fun retryTransaction(
        context: Context,
        transactionId: Long,
        syncBaselineBalance: Boolean = false
    ) {
        val db = AppDatabase.getInstance(context)
        val txDao = db.transactionDao()
        val tx = txDao.getById(transactionId) ?: return

        if (syncBaselineBalance && tx.balanceAfter > 0.0) {
            val provider = when (tx.provider.lowercase()) {
                "bkash" -> com.example.domain.model.Provider.BKASH
                "nagad" -> com.example.domain.model.Provider.NAGAD
                "rocket" -> com.example.domain.model.Provider.ROCKET
                "upay" -> com.example.domain.model.Provider.UPAY
                else -> com.example.domain.model.Provider.UNKNOWN
            }
            if (provider != com.example.domain.model.Provider.UNKNOWN) {
                com.example.data.preferences.AppPreferences(context)
                    .setLastBalance(provider, tx.balanceAfter)
            }
        }

        txDao.updateStatus(
            id = transactionId,
            newStatus = TransactionStatus.PENDING_SYNC.name,
            syncedAt = null,
            errorMessage = null
        )
        triggerForwardWorker(context, transactionId)
    }
}
