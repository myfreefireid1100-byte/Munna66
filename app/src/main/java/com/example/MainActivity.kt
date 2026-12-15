package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.preferences.AppPreferences
import com.example.ui.components.AppBottomBar
import com.example.ui.components.SimulateSmsDialog
import com.example.ui.navigation.Screen
import com.example.ui.screens.balancesetup.BalanceSetupScreen
import com.example.ui.screens.balancesetup.BalanceSetupViewModel
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.dashboard.DashboardViewModel
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel
import com.example.ui.screens.transactions.TransactionsScreen
import com.example.ui.screens.transactions.TransactionsViewModel
import com.example.ui.theme.SmsReceiverTheme

class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val transactionsViewModel: TransactionsViewModel by viewModels()
    private val balanceSetupViewModel: BalanceSetupViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs = remember { AppPreferences(applicationContext) }
            val themeMode by prefs.themeMode.collectAsStateWithLifecycle(initialValue = "LIGHT")
            val darkTheme = when (themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> false
            }

            SmsReceiverTheme(darkTheme = darkTheme) {
                MainAppContent(
                    dashboardViewModel = dashboardViewModel,
                    transactionsViewModel = transactionsViewModel,
                    balanceSetupViewModel = balanceSetupViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

@Composable
fun MainAppContent(
    dashboardViewModel: DashboardViewModel,
    transactionsViewModel: TransactionsViewModel,
    balanceSetupViewModel: BalanceSetupViewModel,
    settingsViewModel: SettingsViewModel
) {
    val windowSizeClass = com.example.ui.responsive.rememberWindowSizeClass()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

    var showSimulateDialog by remember { mutableStateOf(false) }

    val onNavigateTo: (String) -> Unit = { route ->
        if (route != currentRoute) {
            navController.navigate(route) {
                popUpTo(Screen.Dashboard.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    if (windowSizeClass.useNavigationRail) {
        // Tablet / Foldable / Landscape: Navigation Rail layout
        Row(modifier = Modifier.fillMaxSize()) {
            com.example.ui.components.AppNavigationRail(
                currentRoute = currentRoute,
                onNavigate = onNavigateTo,
                onFabClick = { showSimulateDialog = true }
            )

            Scaffold(
                modifier = Modifier.weight(1f)
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF4F46E5).copy(alpha = 0.06f),
                                    Color(0xFF10B981).copy(alpha = 0.02f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = 400f
                            )
                        )
                        .padding(innerPadding)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = windowSizeClass.horizontalPadding),
                        contentAlignment = androidx.compose.ui.Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (windowSizeClass.maxContentWidth != androidx.compose.ui.unit.Dp.Unspecified) {
                                        Modifier.widthIn(max = windowSizeClass.maxContentWidth)
                                    } else Modifier
                                )
                        ) {
                            AppNavGraph(
                                navController = navController,
                                dashboardViewModel = dashboardViewModel,
                                transactionsViewModel = transactionsViewModel,
                                balanceSetupViewModel = balanceSetupViewModel,
                                settingsViewModel = settingsViewModel
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Phone Portrait / Compact: Standard Scaffold with Bottom Bar
        Scaffold(
            bottomBar = {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = onNavigateTo,
                    onFabClick = {
                        showSimulateDialog = true
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF4F46E5).copy(alpha = 0.06f),
                                Color(0xFF10B981).copy(alpha = 0.02f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = 400f
                        )
                    )
                    .padding(innerPadding)
            ) {
                AppNavGraph(
                    navController = navController,
                    dashboardViewModel = dashboardViewModel,
                    transactionsViewModel = transactionsViewModel,
                    balanceSetupViewModel = balanceSetupViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }

    if (showSimulateDialog) {
        SimulateSmsDialog(
            onDismiss = { showSimulateDialog = false }
        )
    }
}

@Composable
private fun AppNavGraph(
    navController: androidx.navigation.NavHostController,
    dashboardViewModel: DashboardViewModel,
    transactionsViewModel: TransactionsViewModel,
    balanceSetupViewModel: BalanceSetupViewModel,
    settingsViewModel: SettingsViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToTransactions = {
                    navController.navigate(Screen.Transactions.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.Transactions.route) {
            TransactionsScreen(
                viewModel = transactionsViewModel
            )
        }

        composable(Screen.BalanceSetup.route) {
            BalanceSetupScreen(
                viewModel = balanceSetupViewModel
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel
            )
        }
    }
}
