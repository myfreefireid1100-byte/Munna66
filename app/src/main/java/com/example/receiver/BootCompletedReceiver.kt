package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.preferences.AppPreferences
import com.example.service.ServiceController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootCompletedReceiver"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        val isPackageReplaced = action == Intent.ACTION_MY_PACKAGE_REPLACED
        val isBoot = action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON"
        if (!isBoot && !isPackageReplaced) {
            return
        }

        Log.d(TAG, "Restore broadcast received: $action")
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = AppPreferences(context)
                val wasActive = prefs.getIsListenerActiveSync()
                val autoStart = prefs.autoStartOnBoot.first()

                Log.d(TAG, "Restore check: wasActive=$wasActive, autoStart=$autoStart, isPackageReplaced=$isPackageReplaced")

                if (wasActive && (isPackageReplaced || autoStart)) {
                    ServiceController.start(context)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error restoring service after boot/update", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
