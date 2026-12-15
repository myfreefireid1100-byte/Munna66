package com.example.ui.screens.balancesetup

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.Provider
import com.example.ui.components.SettingsBlock
import com.example.ui.components.SettingsToggleRow
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AppColors
import com.example.ui.theme.BkashGradient
import com.example.ui.theme.NagadGradient
import com.example.ui.theme.RocketGradient
import com.example.ui.theme.UpayGradient

@Composable
fun BalanceSetupScreen(
    viewModel: BalanceSetupViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val windowSizeClass = com.example.ui.responsive.rememberWindowSizeClass()

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearStatusMessage()
        }
    }

    val providers = listOf(
        Triple(Provider.BKASH, uiState.bkashBalance, BkashGradient),
        Triple(Provider.NAGAD, uiState.nagadBalance, NagadGradient),
        Triple(Provider.ROCKET, uiState.rocketBalance, RocketGradient),
        Triple(Provider.UPAY, uiState.upayBalance, UpayGradient)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = windowSizeClass.horizontalPadding)
            .testTag("balance_setup_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Balance Setup",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Set current New Balance for bKash, Nagad, Rocket & Upay SMS verification",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SettingsBlock(
                title = "CK Balance Guard",
                icon = Icons.Default.Security
            ) {
                SettingsToggleRow(
                    title = "Verify Balance Continuity",
                    description = "Matches incoming SMS balances against the saved New Balance below to block spoofed SMS.",
                    checked = uiState.isCheckBalanceActive,
                    onCheckedChange = { viewModel.toggleCheckBalance(it) },
                    testTag = "toggle_balance_setup_ck"
                )
            }
        }

        if (windowSizeClass.useTwoPane) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProviderBalanceCard(
                            provider = providers[0].first,
                            currentBalance = providers[0].second,
                            gradient = providers[0].third,
                            onSave = { viewModel.saveBalance(providers[0].first, it) },
                            onClear = { viewModel.clearBalance(providers[0].first) },
                            modifier = Modifier.weight(1f)
                        )
                        ProviderBalanceCard(
                            provider = providers[1].first,
                            currentBalance = providers[1].second,
                            gradient = providers[1].third,
                            onSave = { viewModel.saveBalance(providers[1].first, it) },
                            onClear = { viewModel.clearBalance(providers[1].first) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProviderBalanceCard(
                            provider = providers[2].first,
                            currentBalance = providers[2].second,
                            gradient = providers[2].third,
                            onSave = { viewModel.saveBalance(providers[2].first, it) },
                            onClear = { viewModel.clearBalance(providers[2].first) },
                            modifier = Modifier.weight(1f)
                        )
                        ProviderBalanceCard(
                            provider = providers[3].first,
                            currentBalance = providers[3].second,
                            gradient = providers[3].third,
                            onSave = { viewModel.saveBalance(providers[3].first, it) },
                            onClear = { viewModel.clearBalance(providers[3].first) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            items(providers.size) { index ->
                val (provider, currentBalance, gradient) = providers[index]
                ProviderBalanceCard(
                    provider = provider,
                    currentBalance = currentBalance,
                    gradient = gradient,
                    onSave = { viewModel.saveBalance(provider, it) },
                    onClear = { viewModel.clearBalance(provider) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
private fun ProviderBalanceCard(
    provider: Provider,
    currentBalance: Double?,
    gradient: Brush,
    onSave: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = AppColors.extended
    val shape = RoundedCornerShape(20.dp)
    val key = provider.name.lowercase()

    var inputText by remember(currentBalance) {
        mutableStateOf(
            currentBalance?.let { String.format(java.util.Locale.US, "%.2f", it) } ?: ""
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.04f))
            .background(color = MaterialTheme.colorScheme.surface, shape = shape)
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outline, shape = shape)
            .padding(16.dp)
            .testTag("card_balance_$key")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(brush = gradient, shape = RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = provider.shortCode,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = provider.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "SMS Gateway Balance",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            if (currentBalance != null) extended.emeraldContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = currentBalance?.let { "৳${formatCurrency(it)}" } ?: "Not set",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (currentBalance != null) extended.emerald else extended.onSurfaceFaint
                    )
                }
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("New Balance (Tk)") },
                placeholder = { Text("e.g. 1500.00") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_new_balance_$key")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSave(inputText) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_set_balance_$key")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Set Balance", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = {
                        inputText = ""
                        onClear()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_clear_balance_$key")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Clear ${provider.displayName} balance",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
