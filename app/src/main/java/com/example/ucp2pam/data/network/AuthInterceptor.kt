package com.example.ucp2pam.data.network

import com.example.ucp2pam.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor OkHttp yang menyisipkan header Authorization Bearer JWT
 * pada setiap request yang membutuhkan autentikasi pengguna.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val permintaanAsli = chain.request()
        val jalurUrl = permintaanAsli.url.encodedPath

        // Endpoint login dan register tidak memerlukan token JWT
        if (jalurUrl.endsWith("/auth/login") || jalurUrl.endsWith("/auth/register")) {
            return chain.proceed(permintaanAsli)
        }

        val token = runBlocking { tokenManager.ambilTokenAktif() }
        val permintaanDenganToken = if (!token.isNullOrBlank()) {
            permintaanAsli.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            permintaanAsli
        }

        return chain.proceed(permintaanDenganToken)
    }
}
