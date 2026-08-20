package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.MonthlySummary
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

/**
 * All read/write methods are scoped to a [userId] so each signed-in user
 * only ever sees their own transactions.
 */
interface ExpenseRepository {
    fun getAllExpenses(userId: Long): Flow<List<Expense>>
    fun getExpensesForMonth(userId: Long, yearMonth: YearMonth): Flow<List<Expense>>
    fun getExpensesInRange(userId: Long, start: LocalDate, end: LocalDate): Flow<List<Expense>>
    fun searchExpenses(userId: Long, query: String): Flow<List<Expense>>
    suspend fun getExpenseById(id: Long): Expense?
    suspend fun addExpense(userId: Long, expense: Expense): Long
    suspend fun updateExpense(userId: Long, expense: Expense)
    suspend fun deleteExpense(userId: Long, expense: Expense)
    fun getMonthlySummary(userId: Long, yearMonth: YearMonth): Flow<MonthlySummary>
    fun getSummaryInRange(userId: Long, start: LocalDate, end: LocalDate): Flow<MonthlySummary>
}
