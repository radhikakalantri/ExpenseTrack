package com.example.expensetracker.presentation.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

fun Double.formatAmount(currencySymbol: String): String {
    val sign = if (this < 0) "-" else ""
    return "$sign$currencySymbol${"%,.2f".format(abs(this))}"
}

fun LocalDate.formatShort(): String =
    this.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()))

fun LocalDate.formatDayHeader(): String {
    val today = LocalDate.now()
    return when (this) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> this.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
    }
}

fun java.time.YearMonth.displayLabel(): String =
    "${this.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${this.year}"
