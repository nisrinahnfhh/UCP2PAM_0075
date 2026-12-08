package com.example.ucp2.service

import com.example.ucp2.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response


class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenManager.getToken()
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) addHeader("Authorization", "Bearer $token")
        }.build()

        val response = chain.proceed(request)
        if (!token.isNullOrBlank() && (response.code == 401 || response.code == 403)) {
            tokenManager.clear()
            tokenManager.notifySessionExpired()
        }
        return response
    }
}