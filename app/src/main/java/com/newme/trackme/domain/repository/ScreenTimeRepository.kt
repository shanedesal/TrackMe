package com.newme.trackme.domain.repository

import com.newme.trackme.domain.model.ScreenTimeEntry
import kotlinx.coroutines.flow.Flow

interface ScreenTimeRepository {
    fun getScreenTimeForDate(date: String): Flow<List<ScreenTimeEntry>>
    fun getScreenTimeForRange(from: String, to: String): Flow<List<ScreenTimeEntry>>
    fun getTotalDurationForDate(date: String): Flow<Long?>
    suspend fun saveScreenTime(entries: List<ScreenTimeEntry>)
    suspend fun syncPendingToRemote()
}