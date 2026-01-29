package com.ramppay.lite.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ramppay.lite.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE budgetId = :budgetId ORDER BY createdAt DESC")
    fun observeByBudgetId(budgetId: String): Flow<List<TransactionEntity>>
}
