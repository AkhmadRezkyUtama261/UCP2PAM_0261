package com.example.ucp2pam.data.network

import com.example.ucp2pam.data.model.PermintaanHewan
import com.example.ucp2pam.data.model.PermintaanLogin
import com.example.ucp2pam.data.model.PermintaanRegister
import com.example.ucp2pam.data.model.ResponDaftarHewan
import com.example.ucp2pam.data.model.ResponDetailHewan
import com.example.ucp2pam.data.model.ResponHapusHewan
import com.example.ucp2pam.data.model.ResponLogin
import com.example.ucp2pam.data.model.ResponRegister
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Antarmuka layanan RESTful API TernakKU menggunakan Retrofit.
 */
interface ApiService {

    @POST("auth/register")
    suspend fun register(
        @Body permintaan: PermintaanRegister
    ): Response<ResponRegister>

    @POST("auth/login")
    suspend fun login(
        @Body permintaan: PermintaanLogin
    ): Response<ResponLogin>

    @GET("hewan")
    suspend fun ambilSemuaHewan(): Response<ResponDaftarHewan>

    @GET("hewan/{id}")
    suspend fun ambilDetailHewan(
        @Path("id") id: Int
    ): Response<ResponDetailHewan>

    @POST("hewan")
    suspend fun tambahHewan(
        @Body permintaan: PermintaanHewan
    ): Response<ResponDetailHewan>

    @PUT("hewan/{id}")
    suspend fun ubahHewan(
        @Path("id") id: Int,
        @Body permintaan: PermintaanHewan
    ): Response<ResponDetailHewan>

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(
        @Path("id") id: Int
    ): Response<ResponHapusHewan>
}
