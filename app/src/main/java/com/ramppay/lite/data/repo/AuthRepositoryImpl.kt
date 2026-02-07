package com.ramppay.lite.data.repo

import com.ramppay.lite.data.local.AuthLocalDataSource
import com.ramppay.lite.domain.model.UserSession
import com.ramppay.lite.domain.repository.AuthRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepositoryImpl(
    private val localDataSource: AuthLocalDataSource
) : AuthRepository {
    private val sessionFlow = MutableStateFlow(localDataSource.getSession())

    override fun observeSession(): Flow<UserSession?> = sessionFlow.asStateFlow()

    override suspend fun login(email: String, password: String): Result<UserSession> {
        if (!EMAIL_REGEX.matches(email)) {
            return Result.failure(IllegalArgumentException("Enter a valid email"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }
        val session = UserSession(
            userId = UUID.randomUUID().toString(),
            email = email.trim(),
            token = UUID.randomUUID().toString()
        )
        localDataSource.setSession(session)
        sessionFlow.value = session
        return Result.success(session)
    }

    override suspend fun logout() {
        localDataSource.clearSession()
        sessionFlow.value = null
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    }
}
