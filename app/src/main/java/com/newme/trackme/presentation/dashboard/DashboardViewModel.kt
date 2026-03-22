package com.newme.trackme.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newme.trackme.domain.usecase.GetCurrentUserUseCase
import com.newme.trackme.domain.usecase.GetDailyStepsUseCase
import com.newme.trackme.domain.usecase.GetTotalScreenTimeUseCase
import com.newme.trackme.domain.usecase.GetDailyScreenTimeUseCase
import com.newme.trackme.domain.usecase.GetWeeklyScreenTimeUseCase
import com.newme.trackme.domain.usecase.GetWeeklyStepsUseCase
import com.newme.trackme.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val getDailyScreenTime: GetDailyScreenTimeUseCase,
    private val getTotalScreenTime: GetTotalScreenTimeUseCase,
    private val getWeeklyScreenTime: GetWeeklyScreenTimeUseCase,
    private val getDailySteps: GetDailyStepsUseCase,
    private val getWeeklySteps: GetWeeklyStepsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        val today = DateUtils.today()

        // current user
        viewModelScope.launch {
            getCurrentUser()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { user ->
                    _uiState.update { it.copy(user = user) }
                }
        }

        // total screen time today
        viewModelScope.launch {
            getTotalScreenTime(today)
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { total ->
                    _uiState.update { it.copy(totalScreenTimeMs = total ?: 0L) }
                }
        }

        // top apps today — take top 5 by usage
        viewModelScope.launch {
            getDailyScreenTime(today)
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { entries ->
                    val total = entries.sumOf { it.usageDurationMs }  // ← calculate here
                    _uiState.update {
                        it.copy(
                            totalScreenTimeMs = total,
                            topApps = entries
                                .sortedByDescending { e -> e.usageDurationMs }
                                .take(5)
                        )
                    }
                }
        }

        // weekly screen time
        viewModelScope.launch {
            getWeeklyScreenTime()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { entries ->
                    _uiState.update { it.copy(weeklyScreenTime = entries) }
                }
        }

        // today steps
        viewModelScope.launch {
            getDailySteps(today)
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { steps ->
                    _uiState.update { it.copy(todaySteps = steps) }
                }
        }

        // weekly steps
        viewModelScope.launch {
            getWeeklySteps()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { steps ->
                    _uiState.update { it.copy(weeklySteps = steps) }
                }
        }
    }

    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        loadDashboard()
        _uiState.update { it.copy(isLoading = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}