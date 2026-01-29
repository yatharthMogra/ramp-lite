package com.ramppay.lite.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ramppay.lite.data.local.dao.BudgetDao
import com.ramppay.lite.data.local.dao.PendingSyncDao
import com.ramppay.lite.data.local.dao.TransactionDao
import com.ramppay.lite.data.local.entity.BudgetEntity
import com.ramppay.lite.data.local.entity.PendingSyncEntity
import com.ramppay.lite.data.local.entity.TransactionEntity

@Database(
    entities = [BudgetEntity::class, TransactionEntity::class, PendingSyncEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun budgetDao(): BudgetDao
    abstract fun transactionDao(): TransactionDao
    abstract fun pendingSyncDao(): PendingSyncDao
}
