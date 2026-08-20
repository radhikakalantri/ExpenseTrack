package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.AppTheme
import com.example.expensetracker.domain.model.UserPreferences
import kotlinx.coroutines.flow.StateFlow

interface PreferencesRepository {
    val preferences: StateFlow<UserPreferences>
    fun setCurrencySymbol(symbol: String)
    fun setTheme(theme: AppTheme)
    fun setMonthlyBudget(budget: Double)
    fun setFirstLaunchDone()
}
