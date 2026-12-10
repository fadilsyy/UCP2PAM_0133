package com.example.ternakku.apiservice

import com.example.ternakku.repositori.TokenManager
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

internal fun Request.adalahEndpointAuth(): Boolean = url.pathSegments.contains("auth")

class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val onSesiBerakhir: () -> Unit
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.adalahEndpointAuth()) return chain.proceed(request)

        val token = tokenManager.ambil()
        val requestFinal = if (token.isNullOrEmpty()) {
            request
        } else {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        }

        val response = chain.proceed(requestFinal)
        if (response.code == 401 || response.code == 403) {
            tokenManager.hapus()
            onSesiBerakhir()
        }
        return response
    }
}