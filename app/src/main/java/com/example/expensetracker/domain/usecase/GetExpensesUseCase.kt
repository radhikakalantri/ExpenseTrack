package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

class GetExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    fun all(userId: Long): Flow<List<Expense>> = repository.getAllExpenses(userId)
    fun forMonth(userId: Long, yearMonth: YearMonth): Flow<List<Expense>> = repository.getExpensesForMonth(userId, yearMonth)
    fun inRange(userId: Long, start: LocalDate, end: LocalDate): Flow<List<Expense>> = repository.getExpensesInRange(userId, start, end)
    fun search(userId: Long, query: String): Flow<List<Expense>> = repository.searchExpenses(userId, query)
}
