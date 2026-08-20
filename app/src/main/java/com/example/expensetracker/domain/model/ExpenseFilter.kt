package com.example.expensetracker.domain.model

/**
 * Holds the current filter + sort selection applied to the transaction list.
 * [types] empty means "no type filter" (show everything).
 * [categoryIds] empty means "no category filter" (show everything).
 */
data class ExpenseFilter(
    val types: Set<TransactionType> = emptySet(),
    val categoryIds: Set<Long> = emptySet(),
    val sortOption: SortOption = SortOption.DATE_DESC
) {
    val isActive: Boolean
        get() = types.isNotEmpty() || categoryIds.isNotEmpty() || sortOption != SortOption.DATE_DESC
}
