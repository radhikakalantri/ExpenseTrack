package com.example.expensetracker.fake

import com.example.expensetracker.domain.model.CategoryTotal
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.MonthlySummary
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

/** In-memory fake for domain-layer unit tests — no Room/Android involved. */
class FakeExpenseRepository : ExpenseRepository {

    private val storage = mutableMapOf<Long, MutableList<Expense>>() // userId -> expenses
    private val flows = mutableMapOf<Long, MutableStateFlow<List<Expense>>>()
    private var nextId = 1L

    private fun flowFor(userId: Long) = flows.getOrPut(userId) { MutableStateFlow(emptyList()) }

    private fun publish(userId: Long) {
        flowFor(userId).value = storage[userId].orEmpty().toList()
    }

    override fun getAllExpenses(userId: Long): Flow<List<Expense>> = flowFor(userId)

    override fun getExpensesForMonth(userId: Long, yearMonth: YearMonth): Flow<List<Expense>> =
        getExpensesInRange(userId, yearMonth.atDay(1), yearMonth.atEndOfMonth())

    override fun getExpensesInRange(userId: Long, start: LocalDate, end: LocalDate): Flow<List<Expense>> =
        flowFor(userId).map { list -> list.filter { it.date in start..end } }

    override fun searchExpenses(userId: Long, query: String): Flow<List<Expense>> =
        flowFor(userId).map { list -> list.filter { it.note.contains(query, ignoreCase = true) } }

    override suspend fun getExpenseById(id: Long): Expense? =
        storage.values.flatten().firstOrNull { it.id == id }

    override suspend fun addExpense(userId: Long, expense: Expense): Long {
        val assigned = expense.copy(id = nextId++)
        storage.getOrPut(userId) { mutableListOf() }.add(assigned)
        publish(userId)
        return assigned.id
    }

    override suspend fun updateExpense(userId: Long, expense: Expense) {
        val list = storage.getOrPut(userId) { mutableListOf() }
        val index = list.indexOfFirst { it.id == expense.id }
        if (index >= 0) list[index] = expense
        publish(userId)
    }

    override suspend fun deleteExpense(userId: Long, expense: Expense) {
        storage[userId]?.removeAll { it.id == expense.id }
        publish(userId)
    }

    override fun getMonthlySummary(userId: Long, yearMonth: YearMonth): Flow<MonthlySummary> =
        getSummaryInRange(userId, yearMonth.atDay(1), yearMonth.atEndOfMonth())

    override fun getSummaryInRange(userId: Long, start: LocalDate, end: LocalDate): Flow<MonthlySummary> =
        getExpensesInRange(userId, start, end).map { expenses ->
            val income = expenses.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val expense = expenses.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            MonthlySummary(
                totalIncome = income,
                totalExpense = expense,
                balance = income - expense,
                byCategory = expenses
                    .filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.category }
                    .map { (category, items) ->
                        val total = items.sumOf { it.amount }
                        CategoryTotal(category, total, if (expense > 0) (total / expense * 100).toFloat() else 0f)
                    }
            )
        }
}
