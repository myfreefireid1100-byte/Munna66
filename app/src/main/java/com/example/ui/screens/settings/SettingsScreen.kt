package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.SettingsBlock
import com.example.ui.components.SettingsDivider
import com.example.ui.components.SettingsField
import com.example.ui.components.SettingsToggleRow
import com.example.ui.components.WarningBanner
import com.example.ui.theme.AppColors

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val extended = AppColors.extended

    val windowSizeClass = com.example.ui.responsive.rememberWindowSizeClass()

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.checkBatteryOptimization()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.connectionTestResult) {
        uiState.connectionTestResult?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = windowSizeClass.horizontalPadding)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Settings",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Configure Webhook forwarding, 24/7 capture, and device preferences",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Webhook Configuration Block (B.6)
        item {
            SettingsBlock(
                title = "Webhook Endpoint",
                icon = Icons.Default.Hub
            ) {
                SettingsField(
                    label = "Webhook URL (POST /transaction)",
                    value = uiState.webhookUrl,
                    onValueChange = { viewModel.updateWebhookUrl(it) },
                    placeholder = "https://api.yourdomain.com/webhook",
                    testTag = "input_webhook_url"
                )

                SettingsField(
                    label = "Secret Bearer Key (Authorization header)",
                    value = uiState.secretKey,
                    onValueChange = { viewModel.updateSecretKey(it) },
                    placeholder = "sk_live_...",
                    testTag = "input_secret_key"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        SettingsField(
                            label = "Device ID (X-Device-Id)",
                            value = uiState.deviceId,
                            onValueChange = { viewModel.updateDeviceId(it) },
                            testTag = "input_device_id"
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = { viewModel.generateNewDeviceId() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(top = 18.dp)
                    ) {
                        Text("Regen", style = MaterialTheme.typography.labelSmall)
                    }
                }

                SettingsDivider()

                SettingsToggleRow(
                    title = "Forward DEBIT Transactions",
                    description = "When off, only CREDIT transactions (Cash In / Receive Money) are dispatched to webhook.",
                    checked = uiState.forwardDebits,
                    onCheckedChange = { viewModel.toggleForwardDebits(it) },
                    testTag = "toggle_forward_debits"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { viewModel.testWebhookConnection() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_test_webhook")
                ) {
                    if (uiState.isTestingConnection) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Test Webhook Connection")
                }
            }
        }

        // 24/7 Redundancy & Battery Block (B.3)
        item {
            SettingsBlock(
                title = "24/7 Reliability & Power",
                icon = Icons.Default.BatteryAlert
            ) {
                SettingsToggleRow(
                    title = "Auto-Restart on Reboot",
                    description = "Resume 24/7 foreground service automatically when device boots.",
                    checked = uiState.autoStartOnBoot,
                    onCheckedChange = { viewModel.toggleAutoStartOnBoot(it) },
                    testTag = "toggle_auto_start_boot"
                )

                SettingsDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Battery Optimization",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (uiState.isBatteryOptimized) "Optimized (Risk of OS Doze sleep)" else "Unrestricted (Safe for 24/7)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.isBatteryOptimized) extended.amber else extended.emerald
                        )
                    }

                    if (uiState.isBatteryOptimized) {
                        Button(
                            onClick = { com.example.util.OemBatteryHelper.openBatterySaverSettings(context) },
                            shape = RoundedCornerShape(percent = 50),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_settings_battery_exempt"),
                            colors = ButtonDefaults.buttonColors(containerColor = extended.amber, contentColor = androidx.compose.ui.graphics.Color.Black)
                        ) {
                            Text("Exempt", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                SettingsDivider()

                // Watchdog Recovery info row
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        text = "10-Min Watchdog & Task Recovery",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Active · Auto-checks every 10 minutes and restarts on task swipe or Android 15 timeout.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.emerald
                    )
                }

                SettingsDivider()

                // OEM / Redmi / MIUI Anti-Kill Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.isXiaomiDevice) "${uiState.deviceBrandName} Anti-Kill Setup" else "OEM Background Rules (${uiState.deviceBrandName})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "If your phone stops the app after ~15 minutes, enable Autostart, set Battery Saver to 'No restrictions', and lock SMS Receiver in Recents.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { com.example.util.OemBatteryHelper.openAutostartSettings(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_settings_autostart")
                        ) {
                            Text("Autostart", style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = { com.example.util.OemBatteryHelper.openBatterySaverSettings(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_settings_miui_battery")
                        ) {
                            Text("No Restrictions", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    OutlinedButton(
                        onClick = { com.example.util.OemBatteryHelper.openAppDetails(context) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_settings_app_info")
                    ) {
                        Text("Open App Info (Lock & Permissions)", style = MaterialTheme.typography.labelSmall)
                    }
                }

                SettingsDivider()

                OutlinedButton(
                    onClick = { viewModel.restartServices() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_reregister_layers")
                ) {
                    Icon(imageVector = Icons.Default.Cached, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Re-Register 3 Capture Layers")
                }
            }
        }

        // CK Balance Anti-Spoofing Security Block
        item {
            SettingsBlock(
                title = "CK Balance Security (Anti-Spoofing)",
                icon = Icons.Default.Security
            ) {
                SettingsToggleRow(
                    title = "Enable CK Balance Verification",
                    description = "Verifies balance continuity with the last confirmed transaction. If a custom or forged SMS claims an impossible balance (e.g. baseline ৳20 + ৳20 received claiming ৳200), it is flagged.",
                    checked = uiState.isCheckBalanceActive,
                    onCheckedChange = { viewModel.toggleCheckBalance(it) },
                    testTag = "toggle_ck_balance"
                )

                SettingsDivider()

                SettingsToggleRow(
                    title = "Strict Mode (Block Webhook Dispatch)",
                    description = "When enabled, incoming SMS with mismatched balances will immediately fail and be BLOCKED from reaching your webhook server.",
                    checked = uiState.isStrictBalanceReject,
                    onCheckedChange = { viewModel.toggleStrictBalance(it) },
                    testTag = "toggle_strict_balance"
                )

                SettingsDivider()

                // Baseline Balances Display
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        text = "Current Baseline Balances",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "bKash: ${uiState.lastBalBkash?.let { "৳$it" } ?: "Not calibrated yet"}  ·  " +
                               "Nagad: ${uiState.lastBalNagad?.let { "৳$it" } ?: "Not calibrated yet"}  ·  " +
                               "Rocket: ${uiState.lastBalRocket?.let { "৳$it" } ?: "Not calibrated yet"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { viewModel.resetAllRecordedBalances() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Re-Calibrate Baseline Balances")
                }
            }
        }

        // Queue Actions Block
        item {
            SettingsBlock(
                title = "Queue & Reconciliation",
                icon = Icons.Default.Sync
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.syncStatusesNow() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reconcile", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                    }

                    Button(
                        onClick = { viewModel.retryAllFailed() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = extended.roseContainer)
                    ) {
                        Text("Retry All Failed", color = extended.rose, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // App Info
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SMS Receiver v1.0.0",
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.onSurfaceFaint
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Android 5.0 to Latest SDK · 3-Layer Pipeline",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = extended.onSurfaceFaint
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}
