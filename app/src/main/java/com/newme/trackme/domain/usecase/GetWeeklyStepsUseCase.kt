package com.newme.trackme.domain.usecase

import com.newme.trackme.domain.model.StepsEntry
import com.newme.trackme.domain.repository.StepsRepository
import com.newme.trackme.util.DateUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWeeklyStepsUseCase @Inject constructor(
    private val repository: StepsRepository
) {
    operator fun invoke(): Flow<List<StepsEntry>> {
        val days = DateUtils.lastNDays(7)
        val from = days.first()
        val to   = days.last()
        return repository.getStepsForRange(from, to)
    }
}