package com.ramppay.lite.domain.repository

import com.ramppay.lite.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeSession(): Flow<UserSession?>
    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun logout()
}
