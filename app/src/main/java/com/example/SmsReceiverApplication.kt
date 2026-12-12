package com.example

import android.app.Application
import android.util.Log
import com.example.data.preferences.AppPreferences
import com.example.service.ServiceController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SmsReceiverApplication : Application() {

    companion object {
        private const val TAG = "SmsReceiverApp"
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Initializing SMS Receiver Application")

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = AppPreferences(applicationContext)
                val isActive = prefs.isListenerActive.first()
                if (isActive) {
                    Log.d(TAG, "Auto-starting 24/7 background listener service")
                    ServiceController.start(applicationContext)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing SMS listener on app start", e)
            }
        }
    }
}
