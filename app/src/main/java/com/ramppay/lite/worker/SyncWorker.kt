package com.ramppay.lite.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ramppay.lite.domain.repository.BudgetRepository

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    private val budgetRepository: BudgetRepository
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        return runCatching {
            budgetRepository.syncPendingOperations()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }
}
