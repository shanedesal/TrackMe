package com.newme.trackme.domain.usecase

import com.newme.trackme.domain.repository.ScreenTimeRepository
import com.newme.trackme.domain.repository.StepsRepository
import javax.inject.Inject

class SyncUsageDataUseCase @Inject constructor(
    private val screenTimeRepository: ScreenTimeRepository,
    private val stepsRepository: StepsRepository
) {
    suspend operator fun invoke() {
        screenTimeRepository.syncPendingToRemote()
        stepsRepository.syncPendingToRemote()
    }
}