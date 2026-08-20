package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.entity.ExpenseEntity
import com.example.expensetracker.data.local.entity.ExpenseWithCategory
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Expense
import com.example.expensetracker.domain.model.TransactionType
import java.time.LocalDate

/** Fallback category shown if an expense's category was deleted from the DB. */
private val UNCATEGORIZED = Category(
    id = -1,
    name = "Uncategorized",
    iconKey = "help_outline",
    colorHex = "#9E9E9E",
    type = TransactionType.EXPENSE
)

fun ExpenseWithCategory.toDomain(): Expense = Expense(
    id = expense.id,
    amount = expense.amount,
    note = expense.note,
    date = LocalDate.ofEpochDay(expense.dateEpochDay),
    category = category?.toDomain() ?: UNCATEGORIZED,
    type = TransactionType.valueOf(expense.type)
)

/** [userId] is supplied separately by the repository (not stored on the
 * domain [Expense] model - ownership is a data-layer/session concern, kept
 * out of the domain model so use cases and UI don't need to think about it). */
fun Expense.toEntity(userId: Long): ExpenseEntity = ExpenseEntity(
    id = id,
    amount = amount,
    note = note,
    dateEpochDay = date.toEpochDay(),
    categoryId = if (category.id > 0) category.id else null,
    type = type.name,
    userId = userId
)
