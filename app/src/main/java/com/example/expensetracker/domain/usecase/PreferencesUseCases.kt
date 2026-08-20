package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.AppTheme
import com.example.expensetracker.domain.model.UserPreferences
import com.example.expensetracker.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class GetPreferencesUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    operator fun invoke(): StateFlow<UserPreferences> = repository.preferences
}

class UpdatePreferencesUseCase @Inject constructor(
    private val repository: PreferencesRepository
) {
    fun setCurrency(symbol: String) = repository.setCurrencySymbol(symbol)
    fun setTheme(theme: AppTheme) = repository.setTheme(theme)
    fun setMonthlyBudget(budget: Double) = repository.setMonthlyBudget(budget)
    fun setFirstLaunchDone() = repository.setFirstLaunchDone()
}
