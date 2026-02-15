package com.ramppay.lite.data.remote

import com.google.gson.Gson
import com.ramppay.lite.data.remote.api.CreateBudgetRequest
import com.ramppay.lite.data.remote.api.CreateTransactionRequest
import com.ramppay.lite.data.remote.api.RampApiService
import com.ramppay.lite.data.remote.api.UpdateBudgetRequest

class FlaskRemoteDataSource(
    private val api: RampApiService,
    private val gson: Gson
) {
    suspend fun pushOperation(operation: String, targetId: String, payload: String): Boolean {
        return runCatching {
            when (operation) {
                "CREATE_BUDGET" -> {
                    val model = gson.fromJson(payload, CreateBudgetPayload::class.java)
                    api.createBudget(CreateBudgetRequest(model.name, model.totalLimit)).isSuccessful
                }
                "UPDATE_BUDGET" -> {
                    val model = gson.fromJson(payload, UpdateBudgetPayload::class.java)
                    api.updateBudget(targetId, UpdateBudgetRequest(model.name, model.totalLimit)).isSuccessful
                }
                "ARCHIVE_BUDGET" -> {
                    api.archiveBudget(targetId).isSuccessful
                }
                "ADD_TRANSACTION" -> {
                    val model = gson.fromJson(payload, AddTransactionPayload::class.java)
                    api.createTransaction(
                        targetId,
                        CreateTransactionRequest(
                            amount = model.amount,
                            merchant = model.merchant,
                            category = model.category,
                            createdAt = model.createdAt,
                            note = model.note
                        )
                    ).isSuccessful
                }
                "SYNC_ALL" -> true
                else -> false
            }
        }.getOrDefault(false)
    }

    private data class CreateBudgetPayload(
        val name: String,
        val totalLimit: Double
    )

    private data class UpdateBudgetPayload(
        val name: String,
        val totalLimit: Double
    )

    private data class AddTransactionPayload(
        val amount: Double,
        val merchant: String,
        val category: String,
        val createdAt: Long,
        val note: String?
    )
}
