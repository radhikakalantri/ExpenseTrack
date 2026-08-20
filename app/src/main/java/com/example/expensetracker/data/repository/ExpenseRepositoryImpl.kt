package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.ExpenseDao
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.data.mapper.toEntity
import com.example.expensetracker.domain.model.CategoryTotal
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.MonthlySummary
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao
) : ExpenseRepository {

    override fun getAllExpenses(userId: Long): Flow<List<Expense>> =
        dao.getAllExpenses(userId).map { list -> list.map { it.toDomain() } }

    override fun getExpensesForMonth(userId: Long, yearMonth: YearMonth): Flow<List<Expense>> =
        getExpensesInRange(userId, yearMonth.atDay(1), yearMonth.atEndOfMonth())

    override fun getExpensesInRange(userId: Long, start: LocalDate, end: LocalDate): Flow<List<Expense>> =
        dao.getExpensesBetween(userId, start.toEpochDay(), end.toEpochDay())
            .map { list -> list.map { it.toDomain() } }

    override fun searchExpenses(userId: Long, query: String): Flow<List<Expense>> =
        dao.searchExpenses(userId, query).map { list -> list.map { it.toDomain() } }

    override suspend fun getExpenseById(id: Long): Expense? =
        dao.getExpenseById(id)?.toDomain()

    override suspend fun addExpense(userId: Long, expense: Expense): Long =
        dao.insert(expense.toEntity(userId))

    override suspend fun updateExpense(userId: Long, expense: Expense) =
        dao.update(expense.toEntity(userId))

    override suspend fun deleteExpense(userId: Long, expense: Expense) =
        dao.delete(expense.toEntity(userId))

    override fun getMonthlySummary(userId: Long, yearMonth: YearMonth): Flow<MonthlySummary> =
        getSummaryInRange(userId, yearMonth.atDay(1), yearMonth.atEndOfMonth())

    override fun getSummaryInRange(userId: Long, start: LocalDate, end: LocalDate): Flow<MonthlySummary> =
        getExpensesInRange(userId, start, end).map { expenses -> summarize(expenses) }

    private fun summarize(expenses: List<Expense>): MonthlySummary {
        val income = expenses.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = expenses.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

        val byCategory = expenses
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category }
            .map { (category, items) ->
                val total = items.sumOf { it.amount }
                CategoryTotal(
                    category = category,
                    total = total,
                    percentage = if (expense > 0) (total / expense * 100).toFloat() else 0f
                )
            }
            .sortedByDescending { it.total }

        return MonthlySummary(
            totalIncome = income,
            totalExpense = expense,
            balance = income - expense,
            byCategory = byCategory
        )
    }
}
