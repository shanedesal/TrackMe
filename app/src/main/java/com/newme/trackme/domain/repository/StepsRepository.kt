package com.newme.trackme.domain.repository

import com.newme.trackme.domain.model.StepsEntry
import kotlinx.coroutines.flow.Flow

interface StepsRepository {
    fun getStepsForDate(date: String): Flow<StepsEntry?>
    fun getStepsForRange(from: String, to: String): Flow<List<StepsEntry>>
    suspend fun saveSteps(entry: StepsEntry)
    suspend fun syncPendingToRemote()
}