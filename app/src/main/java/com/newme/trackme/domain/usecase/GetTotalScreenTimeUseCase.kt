package com.newme.trackme.domain.usecase

import com.newme.trackme.domain.repository.ScreenTimeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTotalScreenTimeUseCase @Inject constructor(
    private val repository: ScreenTimeRepository
) {
    operator fun invoke(date: String): Flow<Long?> =
        repository.getTotalDurationForDate(date)
}