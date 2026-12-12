package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.SourceLayer
import com.example.domain.pipeline.SmsIngestPipeline
import com.example.ui.theme.AppColors
import com.example.ui.theme.EyebrowStyle
import kotlinx.coroutines.launch

@Composable
fun SimulateSmsDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extended = AppColors.extended

    val presets = listOf(
        Triple(
            "bKash Cash In",
            "bKash",
            "Cash In Tk 2,500.00 from 01712345678 successful. Fee Tk 0.00. Balance Tk 5,850.50. TrxID BK92837482 at 24/09/2026 14:30"
        ),
        Triple(
            "bKash Uddokta",
            "bKash",
            "Amount: Tk 5,000.00 Uddokta: 01799887766 TxnID: BK92837486 Balance: 12,195.50 24/09/2026 14:50"
        ),
        Triple(
            "Nagad Cash In",
            "Nagad",
            "Cash-In from A/C: ***4567 Tk 1,500.00 Fee: Tk 0.00, Your A/C Balance: Tk 3,450.00. TxnId: 78NAGAD1 Date: 24-Sep-2026 02:55 pm"
        ),
        Triple(
            "Rocket Cash In",
            "16216",
            "You have received Tk 4,000.00 from 01700112233. Your balance is Tk 9,200.00. Txn ID: RCK987654 at 24/09/2026 15:10"
        ),
        Triple(
            "bKash Send Money",
            "bKash",
            "You have sent Tk 1,200.00 to 01812345678. Fee Tk 5.00. Balance Tk 4,645.50. TrxID BK92837483 at 24/09/2026 14:35"
        )
    )

    var sender by remember { mutableStateOf("bKash") }
    var body by remember {
        mutableStateOf("Cash In Tk 2,500.00 from 01712345678 successful. Fee Tk 0.00. Balance Tk 5,850.50. TrxID BK92837482 at 24/09/2026 14:30")
    }
    var selectedLayer by remember { mutableStateOf(SourceLayer.MANIFEST_RECEIVER) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(vertical = 16.dp)
                .testTag("simulate_sms_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Simulate Incoming SMS",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Test 3-layer capture, dedupe & forward pipeline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Presets
                Text(
                    text = "QUICK PRESETS (TAP TO LOAD)",
                    style = EyebrowStyle,
                    color = extended.onSurfaceFaint
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { (name, s, b) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp))
                                .border(width = 0.5.dp, color = MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(10.dp))
                                .clickable {
                                    sender = s
                                    body = b
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sender input
                Text(
                    text = "SENDER ADDRESS",
                    style = EyebrowStyle,
                    color = extended.onSurfaceFaint
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = sender,
                    onValueChange = { sender = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_simulate_sender"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Message body input
                Text(
                    text = "SMS BODY",
                    style = EyebrowStyle,
                    color = extended.onSurfaceFaint
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_simulate_body"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Ingest layer selection
                Text(
                    text = "SIMULATE CAPTURE LAYER",
                    style = EyebrowStyle,
                    color = extended.onSurfaceFaint
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SourceLayer.values().take(3).forEach { layer ->
                        val isSelected = selectedLayer == layer
                        val bg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        val textCol = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(color = bg, shape = RoundedCornerShape(8.dp))
                                .clickable { selectedLayer = layer }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (layer) {
                                    SourceLayer.MANIFEST_RECEIVER -> "Layer 1"
                                    SourceLayer.RUNTIME_RECEIVER -> "Layer 2"
                                    SourceLayer.CONTENT_OBSERVER -> "Layer 3"
                                    else -> "Test"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = textCol
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Submit button
                Button(
                    onClick = {
                        scope.launch {
                            val inserted = SmsIngestPipeline.enqueue(
                                context = context,
                                sender = sender,
                                body = body,
                                timestampMillis = System.currentTimeMillis(),
                                sourceLayer = selectedLayer
                            )
                            if (inserted) {
                                Toast.makeText(context, "SMS ingested & webhook dispatched!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            } else {
                                Toast.makeText(context, "Dedupe absorbed: identical SMS already captured in last 10m", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_submit_simulation")
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ingest SMS Now", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
