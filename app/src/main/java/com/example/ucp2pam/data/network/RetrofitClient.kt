package com.example.ucp2pam.data.network

import com.example.ucp2pam.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Konfigurasi singleton Retrofit dan OkHttpClient untuk mengakses API backend.
 */
object RetrofitClient {

    // 10.0.2.2 mengarah ke localhost komputer host saat dijalankan di Android Emulator.
    // Jika memakai perangkat fisik, ubah ke alamat IP lokal laptop (misal: http://192.168.x.x:3000/api/v1/).
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    @Volatile
    private var layananApi: ApiService? = null

    fun ambilLayanan(tokenManager: TokenManager): ApiService {
        return layananApi ?: synchronized(this) {
            layananApi ?: buatRetrofit(tokenManager).also { layananApi = it }
        }
    }

    private fun buatRetrofit(tokenManager: TokenManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val klienHttp = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(klienHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
