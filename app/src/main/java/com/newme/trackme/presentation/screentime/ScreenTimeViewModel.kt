package com.newme.trackme.presentation.screentime

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newme.trackme.domain.usecase.GetDailyScreenTimeUseCase
import com.newme.trackme.domain.usecase.GetTotalScreenTimeUseCase
import com.newme.trackme.domain.usecase.GetWeeklyScreenTimeUseCase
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
class ScreenTimeViewModel @Inject constructor(
    private val getDailyScreenTime: GetDailyScreenTimeUseCase,
    private val getTotalScreenTime: GetTotalScreenTimeUseCase,
    private val getWeeklyScreenTime: GetWeeklyScreenTimeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScreenTimeUiState())
    val uiState: StateFlow<ScreenTimeUiState> = _uiState.asStateFlow()

    init {
        loadForDate(DateUtils.today())
        loadWeekly()
    }

    fun loadForDate(date: String) {
        _uiState.update { it.copy(selectedDate = date, isLoading = true) }

        // per app entries
        viewModelScope.launch {
            getDailyScreenTime(date)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
                .collect { entries ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            entries   = entries.sortedByDescending { e -> e.usageDurationMs }
                        )
                    }
                }
        }

        // total duration
        viewModelScope.launch {
            getTotalScreenTime(date)
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { total ->
                    _uiState.update { it.copy(totalDurationMs = total ?: 0L) }
                }
        }
    }

    private fun loadWeekly() {
        viewModelScope.launch {
            getWeeklyScreenTime()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { entries ->
                    _uiState.update { it.copy(weeklyEntries = entries) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}