package com.newme.trackme.domain.usecase

import com.newme.trackme.domain.model.ScreenTimeEntry
import com.newme.trackme.domain.repository.ScreenTimeRepository
import com.newme.trackme.util.DateUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWeeklyScreenTimeUseCase @Inject constructor(
    private val repository: ScreenTimeRepository
) {
    operator fun invoke(): Flow<List<ScreenTimeEntry>> {
        val days  = DateUtils.lastNDays(7)
        val from  = days.first()
        val to    = days.last()
        return repository.getScreenTimeForRange(from, to)
    }
}