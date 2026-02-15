package com.ramppay.lite.data.remote.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RampApiService {
    @POST("budgets")
    suspend fun createBudget(
        @Body request: CreateBudgetRequest
    ): Response<Unit>

    @PUT("budgets/{id}")
    suspend fun updateBudget(
        @Path("id") budgetId: String,
        @Body request: UpdateBudgetRequest
    ): Response<Unit>

    @DELETE("budgets/{id}")
    suspend fun archiveBudget(
        @Path("id") budgetId: String
    ): Response<Unit>

    @POST("budgets/{id}/transactions")
    suspend fun createTransaction(
        @Path("id") budgetId: String,
        @Body request: CreateTransactionRequest
    ): Response<Unit>
}
