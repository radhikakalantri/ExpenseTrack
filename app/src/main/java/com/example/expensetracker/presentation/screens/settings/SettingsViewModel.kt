package com.example.expensetracker.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.AppTheme
import com.example.expensetracker.domain.usecase.GetPreferencesUseCase
import com.example.expensetracker.domain.usecase.LogoutUseCase
import com.example.expensetracker.domain.usecase.UpdatePreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    getPreferencesUseCase: GetPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    val preferences = getPreferencesUseCase()

    fun setCurrency(symbol: String) = updatePreferencesUseCase.setCurrency(symbol)
    fun setTheme(theme: AppTheme) = updatePreferencesUseCase.setTheme(theme)
    fun setMonthlyBudget(budget: Double) = updatePreferencesUseCase.setMonthlyBudget(budget)

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }
}
