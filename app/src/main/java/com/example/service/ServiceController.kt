package com.example.service

import android.app.AlarmManager
import android.app.ForegroundServiceStartNotAllowedException
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.preferences.AppPreferences
import com.example.data.worker.StatusSyncWorker
import com.example.receiver.ServiceWatchdogReceiver
import com.example.receiver.SmsBroadcastReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object ServiceController {

    private const val TAG = "ServiceController"
    private const val WATCHDOG_REQUEST_CODE = 7701
    const val WATCHDOG_INTERVAL_MS = 10 * 60 * 1000L // 10 minutes (beats MIUI ~15m kill cycle)

    @Volatile
    var isIntentionalStop: Boolean = false

    fun setMasterListenerState(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = AppPreferences(appContext)
            prefs.setListenerActive(enabled)

            if (enabled) {
                start(appContext)
            } else {
                stop(appContext)
            }
        }
    }

    fun start(context: Context) {
        val appContext = context.applicationContext
        isIntentionalStop = false
        try {
            enableManifestReceiver(appContext)
            startForegroundServiceSafely(appContext)
            StatusSyncWorker.schedule(appContext)
            scheduleWatchdog(appContext, WATCHDOG_INTERVAL_MS)
            Log.d(TAG, "SMS listener services, WorkManager sync, and 10m watchdog started")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting SMS listener services", e)
        }
    }

    /**
     * Safely verifies and revives the foreground service if it was killed by OEM power savers
     * (e.g. Xiaomi/Redmi MIUI ~15-minute background sweep).
     */
    fun ensureServiceRunning(context: Context): Boolean {
        val appContext = context.applicationContext
        isIntentionalStop = false
        enableManifestReceiver(appContext)
        StatusSyncWorker.schedule(appContext)

        if (SmsForegroundService.isRunning) {
            return true
        }
        return startForegroundServiceSafely(appContext)
    }

    fun stop(context: Context) {
        val appContext = context.applicationContext
        isIntentionalStop = true
        try {
            // 1. Cancel watchdog first so onDestroy does not reschedule
            cancelWatchdog(appContext)

            // 2. Disable manifest broadcast receiver
            val receiverComponent = ComponentName(appContext, SmsBroadcastReceiver::class.java)
            appContext.packageManager.setComponentEnabledSetting(
                receiverComponent,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            Log.d(TAG, "Manifest receiver disabled")

            // 3. Stop Foreground Service (tears down Layer 2 & Layer 3)
            val serviceIntent = Intent(appContext, SmsForegroundService::class.java)
            appContext.stopService(serviceIntent)
            Log.d(TAG, "Foreground service stopped")

            // 4. Cancel periodic WorkManager status sync job
            StatusSyncWorker.cancel(appContext)
            Log.d(TAG, "StatusSyncWorker cancelled")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping SMS listener services", e)
        }
    }

    /**
     * Schedules an inexact Doze-safe watchdog alarm (no SCHEDULE_EXACT_ALARM permission required).
     */
    fun scheduleWatchdog(context: Context, delayMillis: Long = WATCHDOG_INTERVAL_MS) {
        val appContext = context.applicationContext
        try {
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pendingIntent = buildWatchdogPendingIntent(appContext)
            val triggerAtElapsed = SystemClock.elapsedRealtime() + delayMillis.coerceAtLeast(1_500L)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAtElapsed,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAtElapsed,
                    pendingIntent
                )
            }
            Log.d(TAG, "Scheduled watchdog check in ${delayMillis}ms")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to schedule watchdog alarm: ${e.message}")
        }
    }

    fun cancelWatchdog(context: Context) {
        val appContext = context.applicationContext
        try {
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pendingIntent = buildWatchdogPendingIntent(appContext)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d(TAG, "Watchdog alarm cancelled")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to cancel watchdog alarm: ${e.message}")
        }
    }

    private fun enableManifestReceiver(appContext: Context) {
        try {
            val receiverComponent = ComponentName(appContext, SmsBroadcastReceiver::class.java)
            appContext.packageManager.setComponentEnabledSetting(
                receiverComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
        } catch (e: Exception) {
            Log.w(TAG, "Could not enable manifest receiver: ${e.message}")
        }
    }

    private fun startForegroundServiceSafely(appContext: Context): Boolean {
        val serviceIntent = Intent(appContext, SmsForegroundService::class.java)
        return try {
            ContextCompat.startForegroundService(appContext, serviceIntent)
            true
        } catch (e: Exception) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && e is ForegroundServiceStartNotAllowedException) {
                Log.w(TAG, "FGS background start restricted on Android 12+; battery exemption/autostart needed: ${e.message}")
            } else {
                Log.w(TAG, "Unable to start foreground service: ${e.message}")
            }
            false
        }
    }

    private fun buildWatchdogPendingIntent(appContext: Context): PendingIntent {
        val intent = Intent(appContext, ServiceWatchdogReceiver::class.java).apply {
            action = ServiceWatchdogReceiver.ACTION_WATCHDOG_RESTART
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getBroadcast(appContext, WATCHDOG_REQUEST_CODE, intent, flags)
    }
}
