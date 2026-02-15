package com.ramppay.lite.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.ramppay.lite.domain.repository.BudgetRepository

class SyncWorkerFactory(
    private val budgetRepository: BudgetRepository
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {
        return when (workerClassName) {
            SyncWorker::class.java.name -> SyncWorker(appContext, workerParameters, budgetRepository)
            else -> null
        }
    }
}
