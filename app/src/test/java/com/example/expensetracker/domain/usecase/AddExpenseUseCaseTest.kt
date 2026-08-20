package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.fake.FakeExpenseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class AddExpenseUseCaseTest {

    private lateinit var repository: FakeExpenseRepository
    private lateinit var addExpense: AddExpenseUseCase
    private lateinit var updateExpense: UpdateExpenseUseCase

    private val food = Category(id = 1, name = "Food", iconKey = "restaurant", colorHex = "#FF0000", type = TransactionType.EXPENSE)
    private val userId = 42L

    @Before
    fun setUp() {
        repository = FakeExpenseRepository()
        addExpense = AddExpenseUseCase(repository)
        updateExpense = UpdateExpenseUseCase(repository)
    }

    private fun expense(amount: Double) = Expense(
        amount = amount,
        note = "test",
        date = LocalDate.of(2026, 1, 1),
        category = food,
        type = TransactionType.EXPENSE
    )

    @Test
    fun `adding a valid expense succeeds and is persisted`() = runTest {
        val result = addExpense(userId, expense(25.0))
        assertTrue(result.isSuccess)

        val stored = repository.getAllExpenses(userId).first()
        assertEquals(1, stored.size)
        assertEquals(25.0, stored.first().amount, 0.0)
    }

    @Test
    fun `adding an expense with zero amount fails validation`() = runTest {
        val result = addExpense(userId, expense(0.0))
        assertTrue(result.isFailure)

        val stored = repository.getAllExpenses(userId).first()
        assertEquals(0, stored.size)
    }

    @Test
    fun `adding an expense with negative amount fails validation`() = runTest {
        val result = addExpense(userId, expense(-10.0))
        assertTrue(result.isFailure)
    }

    @Test
    fun `updating an expense with an invalid amount fails validation and does not overwrite`() = runTest {
        addExpense(userId, expense(50.0))
        val original = repository.getAllExpenses(userId).first().first()

        val result = updateExpense(userId, original.copy(amount = -5.0))
        assertTrue(result.isFailure)

        val stillStored = repository.getAllExpenses(userId).first().first()
        assertEquals(50.0, stillStored.amount, 0.0)
    }

    @Test
    fun `expenses added for one user are not visible to another user`() = runTest {
        addExpense(userId, expense(30.0))
        addExpense(userId + 1, expense(99.0))

        val userExpenses = repository.getAllExpenses(userId).first()
        assertEquals(1, userExpenses.size)
        assertEquals(30.0, userExpenses.first().amount, 0.0)
    }
}
