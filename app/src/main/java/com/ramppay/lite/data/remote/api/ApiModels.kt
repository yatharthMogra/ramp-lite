package com.ramppay.lite.data.remote.api

data class CreateBudgetRequest(
    val name: String,
    val totalLimit: Double
)

data class UpdateBudgetRequest(
    val name: String,
    val totalLimit: Double
)

data class CreateTransactionRequest(
    val amount: Double,
    val merchant: String,
    val category: String,
    val createdAt: Long,
    val note: String?
)
