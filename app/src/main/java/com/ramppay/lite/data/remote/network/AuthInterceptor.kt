package com.ramppay.lite.data.remote.network

import com.ramppay.lite.data.local.AuthLocalDataSource
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val authLocalDataSource: AuthLocalDataSource
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = authLocalDataSource.getSession()?.token
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $token")
            }
        }.build()
        return chain.proceed(request)
    }
}
