package com.example.expensetracker.presentation.navigation

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object Home : Screen("home")
    data object Profile : Screen("profile")
    data object AddEditExpense : Screen("add_edit_expense?expenseId={expenseId}") {
        fun createRoute(expenseId: Long? = null) =
            "add_edit_expense?expenseId=${expenseId ?: -1L}"
    }
    data object Stats : Screen("stats")
    data object Settings : Screen("settings")
}
