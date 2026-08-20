package com.example.expensetracker.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.model.UserPreferences
import com.example.expensetracker.domain.usecase.GetCurrentUserUseCase
import com.example.expensetracker.domain.usecase.GetExpensesUseCase
import com.example.expensetracker.domain.usecase.GetPreferencesUseCase
import com.example.expensetracker.domain.usecase.LogoutUseCase
import com.example.expensetracker.domain.usecase.UpdateDisplayNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NameEditState(
    val isSaving: Boolean = false,
    val error: String? = null,
    val justSaved: Boolean = false
)

data class ProfileUiState(
    val user: User? = null,
    val preferences: UserPreferences = UserPreferences(),
    val transactionCount: Int = 0,
    val totalSpent: Double = 0.0,
    val totalIncome: Double = 0.0,
    val nameEdit: NameEditState = NameEditState()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    getCurrentUserUseCase: GetCurrentUserUseCase,
    getPreferencesUseCase: GetPreferencesUseCase,
    getExpensesUseCase: GetExpensesUseCase,
    private val updateDisplayNameUseCase: UpdateDisplayNameUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val currentUser = getCurrentUserUseCase()
    private val nameEditState = MutableStateFlow(NameEditState())

    private val allExpenses = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else getExpensesUseCase.all(user.id)
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        currentUser,
        getPreferencesUseCase(),
        allExpenses,
        nameEditState
    ) { user, prefs, expenses, editState ->
        ProfileUiState(
            user = user,
            preferences = prefs,
            transactionCount = expenses.size,
            totalSpent = expenses.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
            totalIncome = expenses.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
            nameEdit = editState
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun updateDisplayName(newName: String) {
        val userId = currentUser.value?.id ?: return
        viewModelScope.launch {
            nameEditState.value = NameEditState(isSaving = true)
            updateDisplayNameUseCase(userId, newName)
                .onSuccess {
                    nameEditState.value = NameEditState(justSaved = true)
                }
                .onFailure { e ->
                    nameEditState.value = NameEditState(error = e.message ?: "Couldn't save name")
                }
        }
    }

    fun clearNameEditFeedback() {
        nameEditState.value = NameEditState()
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }
}
