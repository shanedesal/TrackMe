package com.newme.trackme.domain.usecase

import com.newme.trackme.domain.model.StepsEntry
import com.newme.trackme.domain.repository.StepsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDailyStepsUseCase @Inject constructor(
    private val repository: StepsRepository
) {
    operator fun invoke(date: String): Flow<StepsEntry?> =
        repository.getStepsForDate(date)
}