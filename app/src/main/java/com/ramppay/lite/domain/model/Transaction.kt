package com.ramppay.lite.domain.model

data class Transaction(
    val id: String,
    val budgetId: String,
    val amount: Double,
    val merchant: String,
    val category: String,
    val createdAt: Long,
    val note: String?
)
