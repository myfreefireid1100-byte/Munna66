package com.example.ui.components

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.Screen
import com.example.ui.theme.AppColors
import com.example.ui.theme.HeroBalanceGradient

@Composable
fun AppBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = AppColors.extended

    Box(
        modifier = modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Translucent navigation surface bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 16.dp, ambientColor = Color.Black.copy(alpha = 0.08f))
                .background(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                )
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left 2 items: Dashboard, Transactions
                BottomNavItem(
                    label = "Overview",
                    icon = Icons.Default.Dashboard,
                    isSelected = currentRoute == Screen.Dashboard.route,
                    onClick = { onNavigate(Screen.Dashboard.route) },
                    testTag = "nav_overview"
                )

                BottomNavItem(
                    label = "Transactions",
                    icon = Icons.Default.ReceiptLong,
                    isSelected = currentRoute == Screen.Transactions.route,
                    onClick = { onNavigate(Screen.Transactions.route) },
                    testTag = "nav_transactions"
                )

                // Placeholder space for center raised FAB
                Spacer(modifier = Modifier.size(56.dp))

                // Right 2 items: Balance Setup, Settings
                BottomNavItem(
                    label = "Balance",
                    icon = Icons.Default.AccountBalanceWallet,
                    isSelected = currentRoute == Screen.BalanceSetup.route,
                    onClick = { onNavigate(Screen.BalanceSetup.route) },
                    testTag = "nav_balance_setup"
                )

                BottomNavItem(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    isSelected = currentRoute == Screen.Settings.route,
                    onClick = { onNavigate(Screen.Settings.route) },
                    testTag = "nav_settings"
                )
            }
        }

        // Center Raised Circular FAB (52dp, indigo gradient, white plus icon, surface border ring)
        Box(
            modifier = Modifier
                .offset(y = (-18).dp)
                .size(58.dp)
                .shadow(elevation = 12.dp, shape = CircleShape, ambientColor = Color(0xFF4F46E5).copy(alpha = 0.4f))
                .background(color = MaterialTheme.colorScheme.surface, shape = CircleShape)
                .border(width = 3.dp, color = MaterialTheme.colorScheme.surface, shape = CircleShape)
                .padding(3.dp)
                .background(brush = HeroBalanceGradient, shape = CircleShape)
                .clickable(onClick = onFabClick)
                .testTag("fab_quick_action"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Simulate SMS or AI Analyze",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val extended = AppColors.extended
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = extended.onSurfaceFaint

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) activeColor else inactiveColor
        )
    }
}
