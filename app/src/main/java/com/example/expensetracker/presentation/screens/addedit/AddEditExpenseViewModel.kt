package com.example.expensetracker.presentation.screens.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.ExpenseRepository
import com.example.expensetracker.domain.usecase.AddExpenseUseCase
import com.example.expensetracker.domain.usecase.DeleteExpenseUseCase
import com.example.expensetracker.domain.usecase.GetCategoriesUseCase
import com.example.expensetracker.domain.usecase.GetCurrentUserUseCase
import com.example.expensetracker.domain.usecase.GetPreferencesUseCase
import com.example.expensetracker.domain.usecase.UpdateExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AddEditUiState(
    val id: Long = 0,
    val amountText: String = "",
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val type: TransactionType = TransactionType.EXPENSE,
    val selectedCategory: Category? = null,
    val categories: List<Category> = emptyList(),
    val isEditMode: Boolean = false,
    val amountError: String? = null,
    val categoryError: String? = null,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
    val currencySymbol: String = "$"
)

@HiltViewModel
class AddEditExpenseViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val expenseRepository: ExpenseRepository,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addExpenseUseCase: AddExpenseUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getPreferencesUseCase: GetPreferencesUseCase
) : ViewModel() {

    private val expenseId: Long? = savedStateHandle.get<Long>("expenseId")?.takeIf { it != -1L }
    private val currentUser = getCurrentUserUseCase()

    private val _uiState = MutableStateFlow(AddEditUiState(isEditMode = expenseId != null))
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private var categoryObserverJob: kotlinx.coroutines.Job? = null

    init {
        observeCategoriesForCurrentType(_uiState.value.type)
        expenseId?.let { loadExpense(it) }
        viewModelScope.launch {
            getPreferencesUseCase().collect { prefs ->
                _uiState.value = _uiState.value.copy(currencySymbol = prefs.currencySymbol)
            }
        }
    }

    /** Loads categories for [type], keeping the current selection if it's still valid, else picking the first. */
    private fun observeCategoriesForCurrentType(type: TransactionType) {
        categoryObserverJob?.cancel()
        categoryObserverJob = viewModelScope.launch {
            getCategoriesUseCase.byType(type).collect { list ->
                val current = _uiState.value
                val stillValid = list.firstOrNull { it.id == current.selectedCategory?.id }
                _uiState.value = current.copy(
                    categories = list,
                    selectedCategory = stillValid ?: list.firstOrNull()
                )
            }
        }
    }

    private fun loadExpense(id: Long) {
        viewModelScope.launch {
            expenseRepository.getExpenseById(id)?.let { expense ->
                _uiState.value = _uiState.value.copy(
                    id = expense.id,
                    amountText = expense.amount.toString(),
                    note = expense.note,
                    date = expense.date,
                    type = expense.type,
                    selectedCategory = expense.category
                )
            }
        }
    }

    fun onAmountChange(value: String) {
        // Allow only valid decimal input
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.value = _uiState.value.copy(amountText = value, amountError = null)
        }
    }

    fun onNoteChange(value: String) {
        _uiState.value = _uiState.value.copy(note = value)
    }

    fun onDateChange(date: LocalDate) {
        _uiState.value = _uiState.value.copy(date = date)
    }

    fun onTypeChange(type: TransactionType) {
        _uiState.value = _uiState.value.copy(type = type, selectedCategory = null)
        observeCategoriesForCurrentType(type)
    }

    fun onCategorySelected(category: Category) {
        _uiState.value = _uiState.value.copy(selectedCategory = category, categoryError = null)
    }

    fun save() {
        val state = _uiState.value
        val amount = state.amountText.toDoubleOrNull()
        val userId = currentUser.value?.id

        if (amount == null || amount <= 0.0) {
            _uiState.value = state.copy(amountError = "Enter a valid amount")
            return
        }
        if (state.selectedCategory == null) {
            _uiState.value = state.copy(categoryError = "Select a category")
            return
        }
        if (userId == null) {
            _uiState.value = state.copy(amountError = "You're not signed in")
            return
        }

        val expense = Expense(
            id = state.id,
            amount = amount,
            note = state.note.trim(),
            date = state.date,
            category = state.selectedCategory,
            type = state.type
        )

        viewModelScope.launch {
            val result = if (state.isEditMode) updateExpenseUseCase(userId, expense) else addExpenseUseCase(userId, expense)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(isSaved = true)
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(amountError = e.message)
            }
        }
    }

    fun delete() {
        val state = _uiState.value
        val userId = currentUser.value?.id ?: return
        if (!state.isEditMode) return
        viewModelScope.launch {
            deleteExpenseUseCase(
                userId,
                Expense(
                    id = state.id,
                    amount = state.amountText.toDoubleOrNull() ?: 0.0,
                    note = state.note,
                    date = state.date,
                    category = state.selectedCategory ?: return@launch,
                    type = state.type
                )
            )
            _uiState.value = _uiState.value.copy(isDeleted = true)
        }
    }
}
