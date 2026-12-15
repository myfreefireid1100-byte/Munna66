package com.example.ui.screens.dashboard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.TransactionEntity
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.MasterSwitchCard
import com.example.ui.components.MetricCard
import com.example.ui.components.SyncStatusStrip
import com.example.ui.components.TransactionDetailDialog
import com.example.ui.components.TransactionRow
import com.example.ui.components.WarningBanner
import com.example.ui.components.formatCompact
import com.example.ui.theme.AppColors
import com.example.ui.theme.EyebrowStyle

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val extended = AppColors.extended

    var selectedTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var hasSmsPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasSmsPermissions = (permissions[Manifest.permission.RECEIVE_SMS] == true) &&
                (permissions[Manifest.permission.READ_SMS] == true)
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.checkBatteryOptimization()
                hasSmsPermissions =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val windowSizeClass = com.example.ui.responsive.rememberWindowSizeClass()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = windowSizeClass.horizontalPadding)
            .testTag("dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))

            // App Bar Title + Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SMS Receiver",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "24/7 Redundant Capture · bKash, Nagad, Rocket, Upay",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Live badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (uiState.isListenerActive) extended.emeraldContainer else MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (uiState.isListenerActive) "ONLINE" else "STANDBY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (uiState.isListenerActive) extended.emerald else extended.onSurfaceFaint,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Master ON/OFF Switch (A.5: prominent full-width toggle row at top of dashboard)
        item {
            MasterSwitchCard(
                isActive = uiState.isListenerActive,
                onToggle = { enabled ->
                    viewModel.toggleListener(enabled)
                }
            )
        }

        // Permissions banner if not granted (B.8)
        if (!hasSmsPermissions) {
            item {
                WarningBanner(
                    title = "SMS Permissions Required",
                    description = "Grant RECEIVE_SMS and READ_SMS to allow real-time background capture across Android versions.",
                    buttonText = "Grant Now",
                    onButtonClick = {
                        val perms = mutableListOf(
                            Manifest.permission.RECEIVE_SMS,
                            Manifest.permission.READ_SMS
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            perms.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        permissionLauncher.launch(perms.toTypedArray())
                    },
                    testTag = "permission_warning_banner"
                )
            }
        }

        // Battery optimization banner (A.5 / B.3)
        if (uiState.isBatteryOptimized) {
            item {
                WarningBanner(
                    title = "Battery Optimization Active",
                    description = "The OS may suspend background processes during Doze mode. Request exemption for uninterrupted 24/7 operation.",
                    buttonText = "Disable Now",
                    onButtonClick = {
                        com.example.util.OemBatteryHelper.openBatterySaverSettings(context)
                    },
                    testTag = "battery_warning_banner"
                )
            }
        }

        // Xiaomi / Redmi / POCO MIUI Anti-Kill setup card
        if (uiState.isXiaomiDevice && !uiState.isOemAutostartConfirmed) {
            item {
                RedmiSetupBanner(
                    deviceLabel = uiState.deviceBrandName,
                    onOpenAutostart = { com.example.util.OemBatteryHelper.openAutostartSettings(context) },
                    onOpenBattery = { com.example.util.OemBatteryHelper.openBatterySaverSettings(context) },
                    onDismissDone = { viewModel.confirmOemAutostartSetup() }
                )
            }
        }

        // Sync Status Strip (A.5)
        item {
            SyncStatusStrip(
                isActive = uiState.isListenerActive,
                lastSyncTimestamp = uiState.lastSyncTime
            )
        }

        // Section: Balances
        item {
            Text(
                text = "BALANCES",
                style = EyebrowStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
            )
        }

        // Hero Balance Card (full-width)
        item {
            HeroBalanceCard(
                allTimeBalance = uiState.allTimeApprovedBalance,
                todayBalance = uiState.todayApprovedBalance,
                weekBalance = uiState.weekApprovedBalance,
                transactionCount = uiState.totalTransactions
            )
        }

        // Section: Overview
        item {
            Text(
                text = "OVERVIEW",
                style = EyebrowStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
            )
        }

        // Responsive Metric Grid (4-across on Medium/Expanded wide screens, 2x2 on Compact)
        if (windowSizeClass.useTwoPane) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        eyebrow = "Forwarded",
                        value = "${uiState.smsSentCount}",
                        caption = "Webhook delivered",
                        icon = Icons.Default.CheckCircle,
                        iconTint = extended.emerald,
                        iconBgColor = extended.emeraldContainer,
                        modifier = Modifier.weight(1f),
                        trendText = "99.8%",
                        isPositiveTrend = true,
                        testTag = "metric_sms_sent"
                    )

                    MetricCard(
                        eyebrow = "Failed",
                        value = "${uiState.smsFailedCount}",
                        caption = "Pending retry",
                        icon = Icons.Default.Error,
                        iconTint = extended.rose,
                        iconBgColor = extended.roseContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_sms_failed"
                    )

                    MetricCard(
                        eyebrow = "Pending (All-Time)",
                        value = "Tk ${formatCompact(uiState.pendingBalanceAllTime)}",
                        caption = "Awaiting verification",
                        icon = Icons.Default.HourglassTop,
                        iconTint = extended.amber,
                        iconBgColor = extended.amberContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_pending_all_time"
                    )

                    MetricCard(
                        eyebrow = "Pending (Today)",
                        value = "Tk ${formatCompact(uiState.pendingBalanceToday)}",
                        caption = "Captured today",
                        icon = Icons.Default.AccessTime,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_pending_today"
                    )
                }
            }
        } else {
            // 2x2 Metric Grid: Pair 1 - SMS Sent & SMS Failed side by side
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        eyebrow = "Forwarded",
                        value = "${uiState.smsSentCount}",
                        caption = "Webhook delivered",
                        icon = Icons.Default.CheckCircle,
                        iconTint = extended.emerald,
                        iconBgColor = extended.emeraldContainer,
                        modifier = Modifier.weight(1f),
                        trendText = "99.8%",
                        isPositiveTrend = true,
                        testTag = "metric_sms_sent"
                    )

                    MetricCard(
                        eyebrow = "Failed",
                        value = "${uiState.smsFailedCount}",
                        caption = "Pending retry",
                        icon = Icons.Default.Error,
                        iconTint = extended.rose,
                        iconBgColor = extended.roseContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_sms_failed"
                    )
                }
            }

            // 2x2 Metric Grid: Pair 2 - Pending (all-time) + Pending (today) side by side
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        eyebrow = "Pending (All-Time)",
                        value = "Tk ${formatCompact(uiState.pendingBalanceAllTime)}",
                        caption = "Awaiting verification",
                        icon = Icons.Default.HourglassTop,
                        iconTint = extended.amber,
                        iconBgColor = extended.amberContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_pending_all_time"
                    )

                    MetricCard(
                        eyebrow = "Pending (Today)",
                        value = "Tk ${formatCompact(uiState.pendingBalanceToday)}",
                        caption = "Captured today",
                        icon = Icons.Default.AccessTime,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_pending_today"
                    )
                }
            }
        }

        // Section: Recent transactions Header + "See all" pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT TRANSACTIONS",
                    style = EyebrowStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(onClick = onNavigateToTransactions)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("btn_see_all_transactions")
                ) {
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Recent transactions list
        if (uiState.recentTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions captured yet.\nTap '+' below to simulate an incoming MFS SMS.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceFaint,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            items(uiState.recentTransactions) { tx ->
                TransactionRow(
                    transaction = tx,
                    onClick = { selectedTransaction = tx }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }

    selectedTransaction?.let { tx ->
        TransactionDetailDialog(
            transaction = tx,
            onDismiss = { selectedTransaction = null },
            onRetryWebhook = { id, syncBaseline ->
                viewModel.retryFailedTransaction(id, syncBaseline)
            }
        )
    }
}

@Composable
private fun RedmiSetupBanner(
    deviceLabel: String,
    onOpenAutostart: () -> Unit,
    onOpenBattery: () -> Unit,
    onDismissDone: () -> Unit
) {
    val extended = AppColors.extended
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("redmi_setup_banner")
            .background(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), shape = shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "MIUI Background Protection",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$deviceLabel Anti-Kill Setup",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "To prevent MIUI from stopping the app every 15 min: turn ON Autostart, set Battery Saver to No restrictions, and lock the app in Recents.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onOpenAutostart,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_redmi_autostart")
            ) {
                Text("Autostart", style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onOpenBattery,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_redmi_battery")
            ) {
                Text("Battery Saver", style = MaterialTheme.typography.labelMedium)
            }

            TextButton(
                onClick = onDismissDone,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_redmi_done")
            ) {
                Text(
                    text = "Done",
                    color = extended.emerald,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

