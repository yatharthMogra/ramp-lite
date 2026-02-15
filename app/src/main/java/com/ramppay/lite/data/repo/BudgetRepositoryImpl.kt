package com.ramppay.lite.data.repo

import androidx.room.withTransaction
import com.ramppay.lite.data.local.AppDatabase
import com.ramppay.lite.data.local.entity.BudgetEntity
import com.ramppay.lite.data.local.entity.PendingSyncEntity
import com.ramppay.lite.data.local.entity.TransactionEntity
import com.ramppay.lite.data.local.model.BudgetWithTransactionsEntity
import com.ramppay.lite.data.remote.FlaskRemoteDataSource
import com.ramppay.lite.domain.model.Budget
import com.ramppay.lite.domain.model.BudgetStatus
import com.ramppay.lite.domain.model.BudgetWithTransactions
import com.ramppay.lite.domain.model.Transaction
import com.ramppay.lite.domain.repository.BudgetRepository
import com.ramppay.lite.domain.usecase.ComputeBudgetStatusUseCase
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl(
    private val db: AppDatabase,
    private val computeBudgetStatus: ComputeBudgetStatusUseCase,
    private val remoteDataSource: FlaskRemoteDataSource
) : BudgetRepository {

    override fun getBudgets(): Flow<List<Budget>> {
        return db.budgetDao().observeBudgets().map { budgets ->
            budgets.map { it.toDomain() }
        }
    }

    override fun getBudget(id: String): Flow<BudgetWithTransactions?> {
        return db.budgetDao().observeBudgetWithTransactions(id).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun createBudget(name: String, totalLimit: Double) {
        val now = System.currentTimeMillis()
        val remaining = totalLimit
        val status = computeBudgetStatus(totalLimit, remaining)
        val entity = BudgetEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            owner = "you",
            totalLimit = totalLimit,
            spentAmount = 0.0,
            remainingAmount = remaining,
            status = status.name,
            archived = false,
            createdAt = now,
            updatedAt = now
        )
        db.budgetDao().upsertBudget(entity)
        queueOperation(
            "CREATE_BUDGET",
            entity.id,
            """{"name":"${escape(entity.name)}","totalLimit":${entity.totalLimit}}"""
        )
    }

    override suspend fun updateBudget(id: String, name: String, totalLimit: Double) {
        val current = db.budgetDao().getBudgetById(id) ?: return
        val now = System.currentTimeMillis()
        val remaining = totalLimit - current.spentAmount
        val updated = current.copy(
            name = name.trim(),
            totalLimit = totalLimit,
            remainingAmount = remaining,
            status = computeBudgetStatus(totalLimit, remaining).name,
            updatedAt = now
        )
        db.budgetDao().upsertBudget(updated)
        queueOperation(
            "UPDATE_BUDGET",
            id,
            """{"name":"${escape(updated.name)}","totalLimit":${updated.totalLimit}}"""
        )
    }

    override suspend fun archiveBudget(id: String) {
        val current = db.budgetDao().getBudgetById(id) ?: return
        db.budgetDao().upsertBudget(
            current.copy(
                archived = true,
                updatedAt = System.currentTimeMillis()
            )
        )
        queueOperation("ARCHIVE_BUDGET", id, "{}")
    }

    override suspend fun addTransaction(
        budgetId: String,
        amount: Double,
        merchant: String,
        category: String,
        createdAt: Long,
        note: String?
    ): BudgetStatus {
        var nextStatus = BudgetStatus.OK
        db.withTransaction {
            val budget = db.budgetDao().getBudgetById(budgetId)
                ?: throw IllegalArgumentException("Budget not found")
            val tx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                budgetId = budgetId,
                amount = amount,
                merchant = merchant.trim(),
                category = category.trim(),
                createdAt = createdAt,
                note = note?.trim()?.takeIf { it.isNotEmpty() }
            )
            db.transactionDao().upsertTransaction(tx)

            val spent = budget.spentAmount + amount
            val remaining = budget.totalLimit - spent
            nextStatus = computeBudgetStatus(budget.totalLimit, remaining)
            db.budgetDao().upsertBudget(
                budget.copy(
                    spentAmount = spent,
                    remainingAmount = remaining,
                    status = nextStatus.name,
                    updatedAt = System.currentTimeMillis()
                )
            )
            queueOperation(
                "ADD_TRANSACTION",
                budgetId,
                """{"merchant":"${escape(tx.merchant)}","amount":${tx.amount},"category":"${escape(tx.category)}","createdAt":${tx.createdAt},"note":${toJsonStringOrNull(tx.note)}}"""
            )
        }
        return nextStatus
    }

    override suspend fun enqueueSync() {
        queueOperation("SYNC_ALL", "all", "{}")
    }

    override suspend fun syncPendingOperations() {
        val pending = db.pendingSyncDao().getAll()
        pending.forEach { op ->
            val pushed = remoteDataSource.pushOperation(op.operation, op.targetId, op.payload)
            if (pushed) db.pendingSyncDao().deleteById(op.id)
        }
    }

    private suspend fun queueOperation(operation: String, targetId: String, payload: String) {
        db.pendingSyncDao().insert(
            PendingSyncEntity(
                id = UUID.randomUUID().toString(),
                operation = operation,
                targetId = targetId,
                payload = payload,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    private fun BudgetEntity.toDomain(): Budget {
        return Budget(
            id = id,
            name = name,
            owner = owner,
            totalLimit = totalLimit,
            spentAmount = spentAmount,
            remainingAmount = remainingAmount,
            status = BudgetStatus.valueOf(status),
            archived = archived,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun BudgetWithTransactionsEntity.toDomain(): BudgetWithTransactions {
        return BudgetWithTransactions(
            budget = budget.toDomain(),
            transactions = transactions.map { tx ->
                Transaction(
                    id = tx.id,
                    budgetId = tx.budgetId,
                    amount = tx.amount,
                    merchant = tx.merchant,
                    category = tx.category,
                    createdAt = tx.createdAt,
                    note = tx.note
                )
            }
        )
    }

    private fun escape(value: String): String {
        return value.replace("\"", "\\\"")
    }

    private fun toJsonStringOrNull(value: String?): String {
        return if (value == null) "null" else "\"${escape(value)}\""
    }
}
