package com.ramppay.lite.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ramppay.lite.data.local.entity.BudgetEntity
import com.ramppay.lite.data.local.model.BudgetWithTransactionsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE archived = 0 ORDER BY updatedAt DESC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Transaction
    @Query("SELECT * FROM budgets WHERE id = :budgetId LIMIT 1")
    fun observeBudgetWithTransactions(budgetId: String): Flow<BudgetWithTransactionsEntity?>

    @Query("SELECT * FROM budgets WHERE id = :budgetId LIMIT 1")
    suspend fun getBudgetById(budgetId: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)
}
