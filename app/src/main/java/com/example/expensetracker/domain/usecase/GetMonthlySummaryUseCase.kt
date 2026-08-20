package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.MonthlySummary
import com.example.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth
import javax.inject.Inject

class GetMonthlySummaryUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(userId: Long, yearMonth: YearMonth): Flow<MonthlySummary> =
        repository.getMonthlySummary(userId, yearMonth)
}
