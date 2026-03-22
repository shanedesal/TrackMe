package com.newme.trackme.presentation.steps

import com.newme.trackme.domain.model.StepsEntry

data class StepsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val todaySteps: StepsEntry? = null,
    val weeklySteps: List<StepsEntry> = emptyList(),
    val stepGoal: Int = 10_000,
    val progressPercent: Float = 0f
)