package com.ramppay.lite.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = BudgetEntity::class,
            parentColumns = ["id"],
            childColumns = ["budgetId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("budgetId"), Index("createdAt")]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val budgetId: String,
    val amount: Double,
    val merchant: String,
    val category: String,
    val createdAt: Long,
    val note: String?
)
