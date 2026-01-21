package com.ramppay.lite.domain.model

data class Budget(
    val id: String,
    val name: String,
    val owner: String,
    val totalLimit: Double,
    val spentAmount: Double,
    val remainingAmount: Double,
    val status: BudgetStatus,
    val archived: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
