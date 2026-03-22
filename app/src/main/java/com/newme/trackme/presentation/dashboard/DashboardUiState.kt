package com.newme.trackme.presentation.dashboard

import com.newme.trackme.domain.model.ScreenTimeEntry
import com.newme.trackme.domain.model.StepsEntry
import com.newme.trackme.domain.model.UserProfile

data class DashboardUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val user: UserProfile? = null,
    val totalScreenTimeMs: Long = 0L,
    val topApps: List<ScreenTimeEntry> = emptyList(),
    val todaySteps: StepsEntry? = null,
    val weeklyScreenTime: List<ScreenTimeEntry> = emptyList(),
    val weeklySteps: List<StepsEntry> = emptyList()
)