package com.example.expensetracker.presentation.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.MonthlySummary
import com.example.expensetracker.domain.model.PeriodCalculator
import com.example.expensetracker.domain.model.StatsPeriod
import com.example.expensetracker.domain.model.UserPreferences
import com.example.expensetracker.domain.usecase.GetCurrentUserUseCase
import com.example.expensetracker.domain.usecase.GetPeriodSummaryUseCase
import com.example.expensetracker.domain.usecase.GetPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class StatsUiState(
    val period: StatsPeriod = StatsPeriod.MONTHLY,
    val referenceDate: LocalDate = LocalDate.now(),
    val periodLabel: String = "",
    val summary: MonthlySummary = MonthlySummary(0.0, 0.0, 0.0, emptyList()),
    val preferences: UserPreferences = UserPreferences()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getPeriodSummaryUseCase: GetPeriodSummaryUseCase,
    getPreferencesUseCase: GetPreferencesUseCase,
    getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val period = MutableStateFlow(StatsPeriod.MONTHLY)
    private val referenceDate = MutableStateFlow(LocalDate.now())
    private val currentUser = getCurrentUserUseCase()

    private val summaryFlow = combine(currentUser, period, referenceDate) { user, p, ref -> Triple(user, p, ref) }
        .flatMapLatest { (user, p, ref) ->
            if (user == null) flowOf(MonthlySummary(0.0, 0.0, 0.0, emptyList()))
            else getPeriodSummaryUseCase(user.id, p, ref)
        }

    val uiState: StateFlow<StatsUiState> = combine(
        period,
        referenceDate,
        summaryFlow,
        getPreferencesUseCase()
    ) { p, ref, summary, prefs ->
        StatsUiState(
            period = p,
            referenceDate = ref,
            periodLabel = PeriodCalculator.label(p, ref),
            summary = summary,
            preferences = prefs
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun selectPeriod(newPeriod: StatsPeriod) {
        period.value = newPeriod
        referenceDate.value = LocalDate.now()
    }

    fun previousPeriod() {
        referenceDate.value = PeriodCalculator.step(period.value, referenceDate.value, forward = false)
    }

    fun nextPeriod() {
        referenceDate.value = PeriodCalculator.step(period.value, referenceDate.value, forward = true)
    }
}
