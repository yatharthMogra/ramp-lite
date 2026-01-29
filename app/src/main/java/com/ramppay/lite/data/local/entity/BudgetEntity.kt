package com.ramppay.lite.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val owner: String,
    val totalLimit: Double,
    val spentAmount: Double,
    val remainingAmount: Double,
    val status: String,
    val archived: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
