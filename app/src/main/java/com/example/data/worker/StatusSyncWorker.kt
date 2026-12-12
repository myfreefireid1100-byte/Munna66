package com.example.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.api.WebhookApi
import com.example.data.local.AppDatabase
import com.example.data.preferences.AppPreferences
import com.example.domain.model.TransactionStatus
import java.util.concurrent.TimeUnit

class StatusSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val WORK_NAME = "periodic_status_sync_work"
        private const val TAG = "StatusSyncWorker"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<StatusSyncWorker>(15, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }

    override suspend fun doWork(): Result {
        val prefs = AppPreferences(applicationContext)

        // Secondary 15-minute watchdog: verify foreground service survived MIUI/OEM cleanup
        if (prefs.getIsListenerActiveSync()) {
            com.example.service.ServiceController.ensureServiceRunning(applicationContext)
            com.example.service.ServiceController.scheduleWatchdog(applicationContext)
        }

        val webhookUrl = prefs.getWebhookUrlSync()
        val secretKey = prefs.getSecretKeySync()
        val deviceId = prefs.getDeviceIdSync()

        val db = AppDatabase.getInstance(applicationContext)
        val txDao = db.transactionDao()

        val now = System.currentTimeMillis()
        prefs.setLastSyncTime(now)

        if (webhookUrl.isBlank() || webhookUrl.contains("example.com")) {
            Log.d(TAG, "Sync skipped: default webhook URL")
            return Result.success()
        }

        val statusUrl = if (webhookUrl.endsWith("/webhook")) {
            webhookUrl.replace("/webhook", "/status")
        } else {
            "$webhookUrl/status"
        }

        try {
            val since = now - TimeUnit.DAYS.toMillis(7) // check last 7 days
            val api = WebhookApi.create()
            val response = api.syncStatuses(
                fullUrl = statusUrl,
                authorization = "Bearer $secretKey",
                deviceId = deviceId,
                queryDeviceId = deviceId,
                since = since
            )

            if (response.isSuccessful) {
                val updates = response.body()?.updates ?: emptyList()
                for (item in updates) {
                    val newStatus = when (item.status.uppercase()) {
                        "APPROVED" -> TransactionStatus.APPROVED.name
                        "PENDING_APPROVAL" -> TransactionStatus.PENDING_APPROVAL.name
                        "REJECTED", "FAILED" -> TransactionStatus.FAILED.name
                        else -> null
                    }
                    if (newStatus != null) {
                        txDao.updateStatusByTrxId(item.trxId, newStatus, now)
                    }
                }
                Log.d(TAG, "Reconciled ${updates.size} transaction statuses")
                return Result.success()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Status sync error: ${e.message}")
        }

        return Result.success()
    }
}
