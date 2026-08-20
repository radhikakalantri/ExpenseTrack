package com.example.expensetracker.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorHex: String,
    val type: TransactionType
)
