package com.example.expensetracker.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.example.expensetracker.domain.model.AppTheme
import com.example.expensetracker.domain.model.UserPreferences
import com.example.expensetracker.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin wrapper around Android's [SharedPreferences] that exposes user
 * settings as a reactive [StateFlow], keeping the rest of the app decoupled
 * from the Android SharedPreferences API (Clean Architecture boundary).
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) : PreferencesRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(readFromDisk())
    override val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun readFromDisk(): UserPreferences = UserPreferences(
        currencySymbol = prefs.getString(KEY_CURRENCY, "$") ?: "$",
        theme = AppTheme.valueOf(prefs.getString(KEY_THEME, AppTheme.SYSTEM.name) ?: AppTheme.SYSTEM.name),
        isFirstLaunch = prefs.getBoolean(KEY_FIRST_LAUNCH, true),
        monthlyBudget = prefs.getFloat(KEY_BUDGET, 0f).toDouble()
    )

    override fun setCurrencySymbol(symbol: String) {
        prefs.edit().putString(KEY_CURRENCY, symbol).apply()
        _preferences.value = _preferences.value.copy(currencySymbol = symbol)
    }

    override fun setTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
        _preferences.value = _preferences.value.copy(theme = theme)
    }

    override fun setMonthlyBudget(budget: Double) {
        prefs.edit().putFloat(KEY_BUDGET, budget.toFloat()).apply()
        _preferences.value = _preferences.value.copy(monthlyBudget = budget)
    }

    override fun setFirstLaunchDone() {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply()
        _preferences.value = _preferences.value.copy(isFirstLaunch = false)
    }

    companion object {
        private const val PREFS_NAME = "expense_tracker_prefs"
        private const val KEY_CURRENCY = "key_currency_symbol"
        private const val KEY_THEME = "key_app_theme"
        private const val KEY_FIRST_LAUNCH = "key_first_launch"
        private const val KEY_BUDGET = "key_monthly_budget"
    }
}
