package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Transactions : Screen("transactions")
    object BalanceSetup : Screen("balance_setup")
    object Settings : Screen("settings")
}
