package com.newme.trackme.presentation.steps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newme.trackme.domain.usecase.GetDailyStepsUseCase
import com.newme.trackme.domain.usecase.GetWeeklyStepsUseCase
import com.newme.trackme.util.Constants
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
class StepsViewModel @Inject constructor(
    private val getDailySteps: GetDailyStepsUseCase,
    private val getWeeklySteps: GetWeeklyStepsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StepsUiState())
    val uiState: StateFlow<StepsUiState> = _uiState.asStateFlow()

    init {
        loadTodaySteps()
        loadWeeklySteps()
    }

    private fun loadTodaySteps() {
        viewModelScope.launch {
            getDailySteps(DateUtils.today())
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { steps ->
                    val count    = steps?.stepCount ?: 0
                    val progress = (count.toFloat() / Constants.STEP_GOAL).coerceIn(0f, 1f)
                    _uiState.update {
                        it.copy(
                            todaySteps      = steps,
                            progressPercent = progress
                        )
                    }
                }
        }
    }

    private fun loadWeeklySteps() {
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

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}