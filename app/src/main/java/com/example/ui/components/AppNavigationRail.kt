package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.Screen
import com.example.ui.theme.AppColors
import com.example.ui.theme.HeroBalanceGradient

@Composable
fun AppNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = AppColors.extended

    NavigationRail(
        modifier = modifier
            .fillMaxHeight()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline
            )
            .testTag("app_navigation_rail"),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            ) {
                FloatingActionButton(
                    onClick = onFabClick,
                    shape = CircleShape,
                    containerColor = Color.Transparent,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .size(52.dp)
                        .background(brush = HeroBalanceGradient, shape = CircleShape)
                        .testTag("fab_rail_quick_action")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Simulate SMS or AI Analyze",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val railColors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = extended.onSurfaceFaint,
                unselectedTextColor = extended.onSurfaceFaint,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            )

            NavigationRailItem(
                selected = currentRoute == Screen.Dashboard.route,
                onClick = { onNavigate(Screen.Dashboard.route) },
                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Overview", modifier = Modifier.size(24.dp)) },
                label = { Text("Overview", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = railColors,
                modifier = Modifier.testTag("rail_overview")
            )

            Spacer(modifier = Modifier.height(8.dp))

            NavigationRailItem(
                selected = currentRoute == Screen.Transactions.route,
                onClick = { onNavigate(Screen.Transactions.route) },
                icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Transactions", modifier = Modifier.size(24.dp)) },
                label = { Text("Transactions", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = railColors,
                modifier = Modifier.testTag("rail_transactions")
            )

            Spacer(modifier = Modifier.height(8.dp))

            NavigationRailItem(
                selected = currentRoute == Screen.BalanceSetup.route,
                onClick = { onNavigate(Screen.BalanceSetup.route) },
                icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Balance Setup", modifier = Modifier.size(24.dp)) },
                label = { Text("Balance", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = railColors,
                modifier = Modifier.testTag("rail_balance_setup")
            )

            Spacer(modifier = Modifier.height(8.dp))

            NavigationRailItem(
                selected = currentRoute == Screen.Settings.route,
                onClick = { onNavigate(Screen.Settings.route) },
                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings", modifier = Modifier.size(24.dp)) },
                label = { Text("Settings", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = railColors,
                modifier = Modifier.testTag("rail_settings")
            )
        }
    }
}
