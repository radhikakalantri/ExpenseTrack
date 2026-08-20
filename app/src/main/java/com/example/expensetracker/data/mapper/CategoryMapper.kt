package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.TransactionType

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    iconKey = iconKey,
    colorHex = colorHex,
    type = TransactionType.valueOf(type)
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    colorHex = colorHex,
    type = type.name
)
