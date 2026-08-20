package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.ExpenseFilter
import com.example.expensetracker.domain.model.SortOption
import com.example.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ApplyExpenseFilterUseCaseTest {

    private val useCase = ApplyExpenseFilterUseCase()

    private val food = Category(id = 1, name = "Food", iconKey = "restaurant", colorHex = "#FF0000", type = TransactionType.EXPENSE)
    private val salary = Category(id = 2, name = "Salary", iconKey = "work", colorHex = "#00FF00", type = TransactionType.INCOME)

    private fun expense(
        id: Long,
        amount: Double,
        date: LocalDate,
        category: Category = food,
        type: TransactionType = TransactionType.EXPENSE
    ) = Expense(id = id, amount = amount, note = "", date = date, category = category, type = type)

    private val sample = listOf(
        expense(1, 50.0, LocalDate.of(2026, 1, 1)),
        expense(2, 200.0, LocalDate.of(2026, 1, 15)),
        expense(3, 10.0, LocalDate.of(2026, 1, 10), category = salary, type = TransactionType.INCOME)
    )

    @Test
    fun `no filter returns all items sorted by date descending by default`() {
        val result = useCase(sample, ExpenseFilter())
        assertEquals(listOf(2L, 3L, 1L), result.map { it.id })
    }

    @Test
    fun `filtering by type keeps only matching transactions`() {
        val result = useCase(sample, ExpenseFilter(types = setOf(TransactionType.INCOME)))
        assertEquals(listOf(3L), result.map { it.id })
    }

    @Test
    fun `filtering by category keeps only matching transactions`() {
        val result = useCase(sample, ExpenseFilter(categoryIds = setOf(food.id)))
        assertEquals(setOf(1L, 2L), result.map { it.id }.toSet())
    }

    @Test
    fun `sort by amount descending orders highest first`() {
        val result = useCase(sample, ExpenseFilter(sortOption = SortOption.AMOUNT_DESC))
        assertEquals(listOf(2L, 1L, 3L), result.map { it.id })
    }

    @Test
    fun `sort by amount ascending orders lowest first`() {
        val result = useCase(sample, ExpenseFilter(sortOption = SortOption.AMOUNT_ASC))
        assertEquals(listOf(3L, 1L, 2L), result.map { it.id })
    }

    @Test
    fun `sort by date ascending orders earliest first`() {
        val result = useCase(sample, ExpenseFilter(sortOption = SortOption.DATE_ASC))
        assertEquals(listOf(1L, 3L, 2L), result.map { it.id })
    }

    @Test
    fun `combining type filter and amount sort applies both`() {
        val result = useCase(
            sample,
            ExpenseFilter(types = setOf(TransactionType.EXPENSE), sortOption = SortOption.AMOUNT_ASC)
        )
        assertEquals(listOf(1L, 2L), result.map { it.id })
    }

    @Test
    fun `empty input returns empty output`() {
        val result = useCase(emptyList(), ExpenseFilter())
        assertEquals(emptyList<Expense>(), result)
    }
}
