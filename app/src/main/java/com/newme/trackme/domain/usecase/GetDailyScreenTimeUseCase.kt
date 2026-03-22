package com.newme.trackme.domain.usecase

import com.newme.trackme.domain.model.ScreenTimeEntry
import com.newme.trackme.domain.repository.ScreenTimeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDailyScreenTimeUseCase @Inject constructor(
    private val repository: ScreenTimeRepository
) {
    operator fun invoke(date: String): Flow<List<ScreenTimeEntry>> =
        repository.getScreenTimeForDate(date)
}