package com.ramppay.lite.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.ramppay.lite.data.local.entity.BudgetEntity
import com.ramppay.lite.data.local.entity.TransactionEntity

data class BudgetWithTransactionsEntity(
    @Embedded val budget: BudgetEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "budgetId"
    )
    val transactions: List<TransactionEntity>
)
