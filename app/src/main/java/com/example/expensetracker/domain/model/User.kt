package com.example.expensetracker.domain.model

import java.time.LocalDate

data class User(
    val id: Long = 0,
    val phoneNumber: String,
    val displayName: String,
    val memberSince: LocalDate = LocalDate.now()
)
