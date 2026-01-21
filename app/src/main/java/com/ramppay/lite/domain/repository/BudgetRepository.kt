package com.ramppay.lite.domain.repository

import com.ramppay.lite.domain.model.Budget
import com.ramppay.lite.domain.model.BudgetStatus
import com.ramppay.lite.domain.model.BudgetWithTransactions
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getBudgets(): Flow<List<Budget>>
    fun getBudget(id: String): Flow<BudgetWithTransactions?>
    suspend fun createBudget(name: String, totalLimit: Double)
    suspend fun updateBudget(id: String, name: String, totalLimit: Double)
    suspend fun archiveBudget(id: String)
    suspend fun addTransaction(
        budgetId: String,
        amount: Double,
        merchant: String,
        category: String,
        createdAt: Long,
        note: String?
    ): BudgetStatus
    suspend fun enqueueSync()
    suspend fun syncPendingOperations()
}
