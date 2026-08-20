package com.example.expensetracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PeriodCalculatorTest {

    @Test
    fun `daily range is a single day`() {
        val date = LocalDate.of(2026, 3, 15)
        val range = PeriodCalculator.rangeFor(StatsPeriod.DAILY, date)
        assertEquals(date, range.start)
        assertEquals(date, range.end)
    }

    @Test
    fun `weekly range starts on Monday and ends on Sunday`() {
        // 2026-03-18 is a Wednesday
        val wednesday = LocalDate.of(2026, 3, 18)
        val range = PeriodCalculator.rangeFor(StatsPeriod.WEEKLY, wednesday)

        assertEquals(LocalDate.of(2026, 3, 16), range.start) // Monday
        assertEquals(LocalDate.of(2026, 3, 22), range.end)   // Sunday
    }

    @Test
    fun `weekly range on a Monday starts on itself`() {
        val monday = LocalDate.of(2026, 3, 16)
        val range = PeriodCalculator.rangeFor(StatsPeriod.WEEKLY, monday)
        assertEquals(monday, range.start)
        assertEquals(monday.plusDays(6), range.end)
    }

    @Test
    fun `monthly range spans the full calendar month`() {
        val date = LocalDate.of(2026, 2, 10)
        val range = PeriodCalculator.rangeFor(StatsPeriod.MONTHLY, date)
        assertEquals(LocalDate.of(2026, 2, 1), range.start)
        assertEquals(LocalDate.of(2026, 2, 28), range.end) // 2026 is not a leap year
    }

    @Test
    fun `yearly range spans Jan 1 to Dec 31`() {
        val date = LocalDate.of(2026, 7, 4)
        val range = PeriodCalculator.rangeFor(StatsPeriod.YEARLY, date)
        assertEquals(LocalDate.of(2026, 1, 1), range.start)
        assertEquals(LocalDate.of(2026, 12, 31), range.end)
    }

    @Test
    fun `step forward moves by exactly one unit for each period`() {
        val date = LocalDate.of(2026, 1, 31)
        assertEquals(LocalDate.of(2026, 2, 1), PeriodCalculator.step(StatsPeriod.DAILY, date, forward = true))
        assertEquals(date.plusWeeks(1), PeriodCalculator.step(StatsPeriod.WEEKLY, date, forward = true))
        assertEquals(date.plusMonths(1), PeriodCalculator.step(StatsPeriod.MONTHLY, date, forward = true))
        assertEquals(date.plusYears(1), PeriodCalculator.step(StatsPeriod.YEARLY, date, forward = true))
    }

    @Test
    fun `step backward moves by exactly one unit for each period`() {
        val date = LocalDate.of(2026, 3, 1)
        assertEquals(date.minusDays(1), PeriodCalculator.step(StatsPeriod.DAILY, date, forward = false))
        assertEquals(date.minusWeeks(1), PeriodCalculator.step(StatsPeriod.WEEKLY, date, forward = false))
        assertEquals(date.minusMonths(1), PeriodCalculator.step(StatsPeriod.MONTHLY, date, forward = false))
        assertEquals(date.minusYears(1), PeriodCalculator.step(StatsPeriod.YEARLY, date, forward = false))
    }
}
