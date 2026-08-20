package com.example.expensetracker.domain.model

enum class AppTheme { LIGHT, DARK, SYSTEM }

data class UserPreferences(
    val currencySymbol: String = "$",
    val theme: AppTheme = AppTheme.SYSTEM,
    val isFirstLaunch: Boolean = true,
    val monthlyBudget: Double = 0.0
)
