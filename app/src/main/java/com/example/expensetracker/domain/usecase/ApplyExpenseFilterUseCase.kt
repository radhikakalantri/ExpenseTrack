package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.model.SortOption
import javax.inject.Inject

/**
 * Pure, side-effect-free filtering/sorting logic — deliberately kept out of
 * the ViewModel so it can be unit tested directly without needing a
 * ViewModel, Android framework classes, or coroutines.
 */
class ApplyExpenseFilterUseCase @Inject constructor() {
    operator fun invoke(expenses: List<Expense>, filter: ExpenseFilter): List<Expense> {
        var result = expenses

        if (filter.types.isNotEmpty()) {
            result = result.filter { it.type in filter.types }
        }
        if (filter.categoryIds.isNotEmpty()) {
            result = result.filter { it.category.id in filter.categoryIds }
        }

        return when (filter.sortOption) {
            SortOption.DATE_DESC -> result.sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.id })
            SortOption.DATE_ASC -> result.sortedWith(compareBy<Expense> { it.date }.thenBy { it.id })
            SortOption.AMOUNT_DESC -> result.sortedByDescending { it.amount }
            SortOption.AMOUNT_ASC -> result.sortedBy { it.amount }
        }
    }
}
