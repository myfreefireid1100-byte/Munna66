package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log
import com.example.domain.model.SourceLayer
import com.example.domain.pipeline.SmsIngestPipeline
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsBroadcastReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SmsBroadcastReceiver"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val pendingResult = goAsync()
        val scope = CoroutineScope(Dispatchers.IO)

        scope.launch {
            try {
                val messages = extractMessages(intent)
                if (messages.isEmpty()) {
                    Log.w(TAG, "No SMS messages extracted from intent")
                    return@launch
                }

                // Group multi-part messages by originating address and timestamp
                val sender = messages.first().originatingAddress ?: "Unknown"
                val timestamp = messages.first().timestampMillis
                val fullBody = messages.joinToString("") { it.messageBody ?: "" }

                Log.d(TAG, "Layer 1 (Manifest) received SMS from $sender, length ${fullBody.length}")

                SmsIngestPipeline.enqueue(
                    context = context,
                    sender = sender,
                    body = fullBody,
                    timestampMillis = timestamp,
                    sourceLayer = SourceLayer.MANIFEST_RECEIVER
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error in SmsBroadcastReceiver", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun extractMessages(intent: Intent): List<SmsMessage> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            Telephony.Sms.Intents.getMessagesFromIntent(intent)?.toList() ?: emptyList()
        } else {
            val bundle = intent.extras ?: return emptyList()
            val pdus = bundle.get("pdus") as? Array<*> ?: return emptyList()
            pdus.mapNotNull { pdu ->
                @Suppress("DEPRECATION")
                SmsMessage.createFromPdu(pdu as ByteArray)
            }
        }
    }
}
