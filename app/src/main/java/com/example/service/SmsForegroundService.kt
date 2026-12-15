package com.example.service

import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.SourceLayer
import com.example.domain.pipeline.SmsIngestPipeline
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class SmsForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "sms_receiver_fg_channel"
        const val NOTIFICATION_ID = 1001
        private const val TAG = "SmsForegroundService"
        private const val REALTIME_LOOKBACK_MS = 2 * 60_000L
        private const val STARTUP_CATCHUP_LOOKBACK_MS = 20 * 60_000L

        @Volatile
        var isRunning: Boolean = false
            private set
    }

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var runtimeReceiver: BroadcastReceiver? = null
    private var smsContentObserver: ContentObserver? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        Log.d(TAG, "Creating SmsForegroundService (24/7 Capture)")

        startInForeground()
        registerRuntimeReceiver()
        registerContentObserver()
        ServiceController.scheduleWatchdog(applicationContext)

        // Catch up any SMS that arrived during an OEM background kill window
        serviceScope.launch {
            queryRecentInboxSms(lookbackMillis = STARTUP_CATCHUP_LOOKBACK_MS, limit = 10)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "SmsForegroundService onStartCommand")
        isRunning = true
        startInForeground()
        ServiceController.scheduleWatchdog(applicationContext)
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (!ServiceController.isIntentionalStop) {
            Log.w(TAG, "Task removed (swipe/MIUI cleanup); scheduling immediate watchdog revival")
            ServiceController.scheduleWatchdog(applicationContext, delayMillis = 2_000L)
        }
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        Log.w(TAG, "Android 15+ dataSync FGS timeout reached (startId=$startId); stopping cleanly & scheduling revival")
        if (!ServiceController.isIntentionalStop) {
            ServiceController.scheduleWatchdog(applicationContext, delayMillis = 5_000L)
        }
        stopSelf(startId)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d(TAG, "Destroying SmsForegroundService (intentionalStop=${ServiceController.isIntentionalStop})")
        isRunning = false
        unregisterRuntimeReceiver()
        unregisterContentObserver()
        if (!ServiceController.isIntentionalStop) {
            ServiceController.scheduleWatchdog(applicationContext, delayMillis = 3_000L)
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startInForeground() {
        createNotificationChannel()

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, openAppIntent, pendingIntentFlags)

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SMS Receiver is Active")
            .setContentText("24/7 Redundant SMS Listener running (bKash, Nagad, Rocket, Upay)")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(pendingIntent)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && e is ForegroundServiceStartNotAllowedException) {
                Log.w(TAG, "startForeground restricted from background: ${e.message}")
            } else {
                Log.e(TAG, "Error promoting service to foreground", e)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SMS Receiver Active Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps the SMS Receiver running reliably 24/7 in the background"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    // Layer 2: Runtime BroadcastReceiver inside Foreground Service
    private fun registerRuntimeReceiver() {
        if (runtimeReceiver != null) return

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent?) {
                if (intent?.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

                serviceScope.launch {
                    try {
                        val messages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                            Telephony.Sms.Intents.getMessagesFromIntent(intent)?.toList() ?: emptyList()
                        } else {
                            val bundle = intent.extras ?: return@launch
                            val pdus = bundle.get("pdus") as? Array<*> ?: return@launch
                            pdus.mapNotNull { pdu ->
                                @Suppress("DEPRECATION")
                                SmsMessage.createFromPdu(pdu as ByteArray)
                            }
                        }

                        if (messages.isNotEmpty()) {
                            val sender = messages.first().originatingAddress ?: "Unknown"
                            val timestamp = messages.first().timestampMillis
                            val body = messages.joinToString("") { it.messageBody ?: "" }

                            Log.d(TAG, "Layer 2 (Runtime Receiver) caught SMS from $sender")
                            SmsIngestPipeline.enqueue(
                                context = applicationContext,
                                sender = sender,
                                body = body,
                                timestampMillis = timestamp,
                                sourceLayer = SourceLayer.RUNTIME_RECEIVER
                            )
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error in runtime receiver", e)
                    }
                }
            }
        }

        val filter = IntentFilter(Telephony.Sms.Intents.SMS_RECEIVED_ACTION).apply {
            priority = 999
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
        runtimeReceiver = receiver
        Log.d(TAG, "Layer 2 (Runtime Receiver) registered successfully")
    }

    private fun unregisterRuntimeReceiver() {
        runtimeReceiver?.let {
            try {
                unregisterReceiver(it)
                runtimeReceiver = null
                Log.d(TAG, "Layer 2 (Runtime Receiver) unregistered")
            } catch (e: Exception) {
                Log.w(TAG, "Error unregistering runtime receiver", e)
            }
        }
    }

    // Layer 3: ContentObserver on content://sms/inbox (survives OEM broadcast-suppression)
    private fun registerContentObserver() {
        if (smsContentObserver != null) return

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                super.onChange(selfChange, uri)
                Log.d(TAG, "Layer 3 ContentObserver onChange triggered: uri=$uri")

                serviceScope.launch {
                    queryRecentInboxSms(lookbackMillis = REALTIME_LOOKBACK_MS, limit = 5)
                }
            }
        }

        try {
            contentResolver.registerContentObserver(
                Telephony.Sms.Inbox.CONTENT_URI,
                true,
                observer
            )
            smsContentObserver = observer
            Log.d(TAG, "Layer 3 (ContentObserver on inbox) registered successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register Layer 3 ContentObserver", e)
        }
    }

    private fun unregisterContentObserver() {
        smsContentObserver?.let {
            try {
                contentResolver.unregisterContentObserver(it)
                smsContentObserver = null
                Log.d(TAG, "Layer 3 (ContentObserver) unregistered")
            } catch (e: Exception) {
                Log.w(TAG, "Error unregistering content observer", e)
            }
        }
    }

    private suspend fun queryRecentInboxSms(
        lookbackMillis: Long = REALTIME_LOOKBACK_MS,
        limit: Int = 5
    ) {
        try {
            val projection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
            )

            val recentCutoff = System.currentTimeMillis() - lookbackMillis
            val selection = "${Telephony.Sms.DATE} >= ?"
            val selectionArgs = arrayOf(recentCutoff.toString())
            val sortOrder = "${Telephony.Sms.DATE} DESC LIMIT $limit"

            contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val addressIndex = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIndex = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateIndex = cursor.getColumnIndex(Telephony.Sms.DATE)

                while (cursor.moveToNext()) {
                    val sender = if (addressIndex != -1) cursor.getString(addressIndex) else "Unknown"
                    val body = if (bodyIndex != -1) cursor.getString(bodyIndex) else ""
                    val timestamp = if (dateIndex != -1) cursor.getLong(dateIndex) else System.currentTimeMillis()

                    if (body.isNotBlank()) {
                        Log.d(TAG, "Layer 3 ContentObserver extracted recent SMS from $sender")
                        SmsIngestPipeline.enqueue(
                            context = applicationContext,
                            sender = sender ?: "Unknown",
                            body = body,
                            timestampMillis = timestamp,
                            sourceLayer = SourceLayer.CONTENT_OBSERVER
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying inbox in ContentObserver", e)
        }
    }
}
