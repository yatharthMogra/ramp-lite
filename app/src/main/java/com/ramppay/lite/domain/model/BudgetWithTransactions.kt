package com.ramppay.lite.domain.model

data class BudgetWithTransactions(
    val budget: Budget,
    val transactions: List<Transaction>
)
