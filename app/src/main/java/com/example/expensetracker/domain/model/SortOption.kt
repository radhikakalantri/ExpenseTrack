package com.example.expensetracker.domain.model

enum class SortOption(val label: String) {
    DATE_DESC("Newest first"),
    DATE_ASC("Oldest first"),
    AMOUNT_DESC("Amount: High to low"),
    AMOUNT_ASC("Amount: Low to high")
}
