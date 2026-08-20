package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.MonthlySummary
import com.example.expensetracker.domain.model.PeriodCalculator
import com.example.expensetracker.domain.model.StatsPeriod
import com.example.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetPeriodSummaryUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(userId: Long, period: StatsPeriod, referenceDate: LocalDate): Flow<MonthlySummary> {
        val range = PeriodCalculator.rangeFor(period, referenceDate)
        return repository.getSummaryInRange(userId, range.start, range.end)
    }
}
