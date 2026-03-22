package com.newme.trackme.presentation.screentime

import com.newme.trackme.domain.model.ScreenTimeEntry

data class ScreenTimeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedDate: String = "",
    val entries: List<ScreenTimeEntry> = emptyList(),
    val totalDurationMs: Long = 0L,
    val weeklyEntries: List<ScreenTimeEntry> = emptyList()
)