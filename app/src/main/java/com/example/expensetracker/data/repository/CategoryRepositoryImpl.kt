package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.CategoryDao
import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.data.mapper.toEntity
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> =
        dao.getAllCategories().map { list -> list.map { it.toDomain() } }

    override fun getCategoriesByType(type: TransactionType): Flow<List<Category>> =
        dao.getCategoriesByType(type.name).map { list -> list.map { it.toDomain() } }

    override suspend fun addCategory(category: Category): Long =
        dao.insert(category.toEntity())

    override suspend fun updateCategory(category: Category) =
        dao.update(category.toEntity())

    override suspend fun deleteCategory(category: Category) =
        dao.delete(category.toEntity())

    override suspend fun ensureDefaultCategories() {
        if (dao.count() > 0) return
        dao.insertAll(DEFAULT_CATEGORIES)
    }

    companion object {
        private val DEFAULT_CATEGORIES = listOf(
            // Expense categories
            CategoryEntity(name = "Food & Dining", iconKey = "restaurant", colorHex = "#FF7043", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Groceries", iconKey = "local_grocery_store", colorHex = "#66BB6A", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Transport", iconKey = "directions_car", colorHex = "#42A5F5", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Fuel", iconKey = "local_gas_station", colorHex = "#FB8C00", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Shopping", iconKey = "shopping_bag", colorHex = "#AB47BC", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Rent & Housing", iconKey = "home", colorHex = "#8D6E63", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Bills & Utilities", iconKey = "receipt_long", colorHex = "#EF5350", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Entertainment", iconKey = "movie", colorHex = "#FFCA28", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Health", iconKey = "favorite", colorHex = "#EC407A", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Education", iconKey = "school", colorHex = "#5C6BC0", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Travel", iconKey = "flight", colorHex = "#26C6DA", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Personal Care", iconKey = "spa", colorHex = "#EF6C9E", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Subscriptions", iconKey = "subscriptions", colorHex = "#7E57C2", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Insurance", iconKey = "shield", colorHex = "#455A64", type = TransactionType.EXPENSE.name),
            CategoryEntity(name = "Other", iconKey = "category", colorHex = "#78909C", type = TransactionType.EXPENSE.name),
            // Income categories
            CategoryEntity(name = "Salary", iconKey = "work", colorHex = "#26A69A", type = TransactionType.INCOME.name),
            CategoryEntity(name = "Business", iconKey = "storefront", colorHex = "#4CAF50", type = TransactionType.INCOME.name),
            CategoryEntity(name = "Freelance", iconKey = "laptop_mac", colorHex = "#5C6BC0", type = TransactionType.INCOME.name),
            CategoryEntity(name = "Investments", iconKey = "trending_up", colorHex = "#00897B", type = TransactionType.INCOME.name),
            CategoryEntity(name = "Gifts", iconKey = "card_giftcard", colorHex = "#8D6E63", type = TransactionType.INCOME.name),
            CategoryEntity(name = "Refunds", iconKey = "replay", colorHex = "#607D8B", type = TransactionType.INCOME.name),
            CategoryEntity(name = "Other Income", iconKey = "attach_money", colorHex = "#26C6DA", type = TransactionType.INCOME.name)
        )
    }
}
