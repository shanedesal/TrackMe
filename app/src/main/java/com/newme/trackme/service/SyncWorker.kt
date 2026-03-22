package com.newme.trackme.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.newme.trackme.domain.repository.ScreenTimeRepository
import com.newme.trackme.domain.repository.StepsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val screenTimeRepository: ScreenTimeRepository,
    private val stepsRepository: StepsRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return runCatching {
            screenTimeRepository.syncPendingToRemote()
            stepsRepository.syncPendingToRemote()
            Result.success()
        }.getOrElse {
            // retry up to 3 times before giving up
            if (runAttemptCount < 3) Result.retry()
            else Result.failure()
        }
    }
}