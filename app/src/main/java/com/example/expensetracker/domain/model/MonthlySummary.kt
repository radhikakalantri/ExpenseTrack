package com.example.expensetracker.domain.model

data class CategoryTotal(
    val category: Category,
    val total: Double,
    val percentage: Float
)

data class MonthlySummary(
    val totalIncome: Double,
    val totalExpense: Double,
    val balance: Double,
    val byCategory: List<CategoryTotal>
)
