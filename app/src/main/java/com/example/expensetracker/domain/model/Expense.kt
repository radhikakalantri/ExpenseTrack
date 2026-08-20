package com.example.expensetracker.domain.model

import java.time.LocalDate

data class Expense(
    val id: Long = 0,
    val amount: Double,
    val note: String,
    val date: LocalDate,
    val category: Category,
    val type: TransactionType
)
