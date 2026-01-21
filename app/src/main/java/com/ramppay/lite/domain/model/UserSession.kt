package com.ramppay.lite.domain.model

data class UserSession(
    val userId: String,
    val email: String,
    val token: String
)
