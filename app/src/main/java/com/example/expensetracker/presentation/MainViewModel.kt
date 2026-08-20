package com.example.expensetracker.presentation

import androidx.lifecycle.ViewModel
import com.example.expensetracker.domain.usecase.GetCurrentUserUseCase
import com.example.expensetracker.domain.usecase.GetPreferencesUseCase
import com.example.expensetracker.domain.usecase.GetSessionResolvedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    getPreferencesUseCase: GetPreferencesUseCase,
    getCurrentUserUseCase: GetCurrentUserUseCase,
    getSessionResolvedUseCase: GetSessionResolvedUseCase
) : ViewModel() {
    val preferences = getPreferencesUseCase()
    val currentUser = getCurrentUserUseCase()
    val isSessionResolved = getSessionResolvedUseCase()
}
