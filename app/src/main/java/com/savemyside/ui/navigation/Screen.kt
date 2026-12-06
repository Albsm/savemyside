package com.savemyside.ui.navigation

sealed class Screen(val route: String) {
    object Lock : Screen("lock")
    object Journal : Screen("journal")
    object Insights : Screen("insights")
    object Settings : Screen("settings")
}
