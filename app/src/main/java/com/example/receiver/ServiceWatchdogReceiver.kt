package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import com.example.data.preferences.AppPreferences
import com.example.service.ServiceController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Watchdog BroadcastReceiver invoked by inexact AlarmManager.setAndAllowWhileIdle
 * to keep the SMS listener alive on aggressive OEMs (such as Redmi/MIUI/HyperOS)
 * that periodically kill background services roughly every 10-15 minutes.
 */
class ServiceWatchdogReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_WATCHDOG_RESTART = "com.example.action.WATCHDOG_RESTART"
        private const val TAG = "ServiceWatchdog"
        private const val WAKE_LOCK_TIMEOUT_MS = 5_000L
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_WATCHDOG_RESTART) return

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SmsReceiver:WatchdogWakeLock"
        )?.apply {
            setReferenceCounted(false)
        }

        try {
            wakeLock?.acquire(WAKE_LOCK_TIMEOUT_MS)
        } catch (e: Exception) {
            Log.w(TAG, "Could not acquire watchdog wakelock: ${e.message}")
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = AppPreferences(appContext)
                if (prefs.getIsListenerActiveSync()) {
                    Log.d(TAG, "Watchdog check: listener is active, verifying service health")
                    ServiceController.ensureServiceRunning(appContext)
                    ServiceController.scheduleWatchdog(appContext)
                } else {
                    Log.d(TAG, "Watchdog check: listener disabled by user, cancelling watchdog")
                    ServiceController.cancelWatchdog(appContext)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Watchdog check failed", e)
            } finally {
                try {
                    if (wakeLock?.isHeld == true) {
                        wakeLock.release()
                    }
                } catch (_: Exception) {
                }
                pendingResult.finish()
            }
        }
    }
}
