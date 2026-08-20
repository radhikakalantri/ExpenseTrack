package com.example.expensetracker.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class PeriodRange(val start: LocalDate, val end: LocalDate)

/**
 * Central place that turns a [StatsPeriod] + an arbitrary reference date into
 * a concrete [PeriodRange], and produces the human-readable label + the
 * "step" used when navigating to the previous/next period. Kept in the
 * domain layer since it's pure date math with no Android dependency.
 */
object PeriodCalculator {

    fun rangeFor(period: StatsPeriod, referenceDate: LocalDate): PeriodRange = when (period) {
        StatsPeriod.DAILY -> PeriodRange(referenceDate, referenceDate)
        StatsPeriod.WEEKLY -> {
            val start = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            PeriodRange(start, start.plusDays(6))
        }
        StatsPeriod.MONTHLY -> {
            val ym = YearMonth.from(referenceDate)
            PeriodRange(ym.atDay(1), ym.atEndOfMonth())
        }
        StatsPeriod.YEARLY -> PeriodRange(
            LocalDate.of(referenceDate.year, 1, 1),
            LocalDate.of(referenceDate.year, 12, 31)
        )
    }

    fun step(period: StatsPeriod, referenceDate: LocalDate, forward: Boolean): LocalDate {
        val delta = if (forward) 1L else -1L
        return when (period) {
            StatsPeriod.DAILY -> referenceDate.plusDays(delta)
            StatsPeriod.WEEKLY -> referenceDate.plusWeeks(delta)
            StatsPeriod.MONTHLY -> referenceDate.plusMonths(delta)
            StatsPeriod.YEARLY -> referenceDate.plusYears(delta)
        }
    }

    fun label(period: StatsPeriod, referenceDate: LocalDate): String {
        val range = rangeFor(period, referenceDate)
        return when (period) {
            StatsPeriod.DAILY -> referenceDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
            StatsPeriod.WEEKLY -> {
                val startFmt = range.start.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))
                val endFmt = range.end.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))
                "$startFmt – $endFmt"
            }
            StatsPeriod.MONTHLY -> "${referenceDate.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${referenceDate.year}"
            StatsPeriod.YEARLY -> referenceDate.year.toString()
        }
    }
}
