package com.example.expensetracker.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.model.MonthlySummary
import com.example.expensetracker.domain.model.UserPreferences
import com.example.expensetracker.domain.usecase.ApplyExpenseFilterUseCase
import com.example.expensetracker.domain.usecase.DeleteExpenseUseCase
import com.example.expensetracker.domain.usecase.GetCategoriesUseCase
import com.example.expensetracker.domain.usecase.GetCurrentUserUseCase
import com.example.expensetracker.domain.usecase.GetExpensesUseCase
import com.example.expensetracker.domain.usecase.GetMonthlySummaryUseCase
import com.example.expensetracker.domain.usecase.GetPreferencesUseCase
import com.example.expensetracker.domain.usecase.LogoutUseCase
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
import java.time.YearMonth
import javax.inject.Inject

data class HomeUiState(
    val expenses: List<Expense> = emptyList(),
    val summary: MonthlySummary = MonthlySummary(0.0, 0.0, 0.0, emptyList()),
    val preferences: UserPreferences = UserPreferences(),
    val selectedMonth: YearMonth = YearMonth.now(),
    val filter: ExpenseFilter = ExpenseFilter(),
    val allCategories: List<Category> = emptyList(),
    val userDisplayName: String = "",
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getExpensesUseCase: GetExpensesUseCase,
    private val getMonthlySummaryUseCase: GetMonthlySummaryUseCase,
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val applyExpenseFilterUseCase: ApplyExpenseFilterUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val filter = MutableStateFlow(ExpenseFilter())
    private val currentUser = getCurrentUserUseCase()

    private val expensesForMonth = combine(currentUser, selectedMonth) { user, month -> user to month }
        .flatMapLatest { (user, month) ->
            if (user == null) flowOf(emptyList()) else getExpensesUseCase.forMonth(user.id, month)
        }

    private val summaryForMonth = combine(currentUser, selectedMonth) { user, month -> user to month }
        .flatMapLatest { (user, month) ->
            if (user == null) flowOf(MonthlySummary(0.0, 0.0, 0.0, emptyList()))
            else getMonthlySummaryUseCase(user.id, month)
        }

    private val monthAndFilter = combine(selectedMonth, filter) { month, currentFilter -> month to currentFilter }

    val uiState: StateFlow<HomeUiState> = combine(
        expensesForMonth,
        summaryForMonth,
        getPreferencesUseCase(),
        monthAndFilter,
        getCategoriesUseCase.all()
    ) { expenses, summary, preferences, (month, currentFilter), categories ->
        HomeUiState(
            expenses = applyExpenseFilterUseCase(expenses, currentFilter),
            summary = summary,
            preferences = preferences,
            selectedMonth = month,
            filter = currentFilter,
            allCategories = categories,
            userDisplayName = currentUser.value?.displayName.orEmpty(),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun applyFilter(newFilter: ExpenseFilter) {
        filter.value = newFilter
    }

    fun deleteExpense(expense: Expense) {
        val userId = currentUser.value?.id ?: return
        viewModelScope.launch {
            deleteExpenseUseCase(userId, expense)
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }
}
