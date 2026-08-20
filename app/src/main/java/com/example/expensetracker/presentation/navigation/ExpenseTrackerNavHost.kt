package com.example.expensetracker.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.expensetracker.presentation.screens.addedit.AddEditExpenseScreen
import com.example.expensetracker.presentation.screens.auth.AuthScreen
import com.example.expensetracker.presentation.screens.home.HomeScreen
import com.example.expensetracker.presentation.screens.profile.ProfileScreen
import com.example.expensetracker.presentation.screens.settings.SettingsScreen
import com.example.expensetracker.presentation.screens.stats.StatsScreen

@Composable
fun ExpenseTrackerNavHost(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Auth.route) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onAddExpense = { navController.navigate(Screen.AddEditExpense.createRoute()) },
                onEditExpense = { id -> navController.navigate(Screen.AddEditExpense.createRoute(id)) },
                onNavigateStats = { navController.navigate(Screen.Stats.route) },
                onNavigateSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateProfile = { navController.navigate(Screen.Profile.route) },
                onLoggedOut = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.AddEditExpense.route,
            arguments = listOf(navArgument("expenseId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong("expenseId") ?: -1L
            AddEditExpenseScreen(
                expenseId = if (expenseId == -1L) null else expenseId,
                onDone = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Stats.route) {
            StatsScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateProfile = { navController.navigate(Screen.Profile.route) },
                onLoggedOut = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
