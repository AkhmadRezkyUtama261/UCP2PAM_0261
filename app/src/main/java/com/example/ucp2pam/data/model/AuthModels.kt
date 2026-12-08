package com.example.ucp2pam.data.model

import com.google.gson.annotations.SerializedName

/**
 * Payload permintaan untuk registrasi akun pengguna baru.
 */
data class PermintaanRegister(
    val username: String,
    val email: String,
    val password: String
)

/**
 * Payload permintaan untuk autentikasi login pengguna.
 */
data class PermintaanLogin(
    val email: String,
    val password: String
)

/**
 * Data informasi akun pengguna dari server.
 */
data class DataPengguna(
    val id: String,
    val username: String,
    val email: String? = null,
    @SerializedName("createdAt")
    val dibuatPada: String? = null,
    @SerializedName("updatedAt")
    val diperbaruiPada: String? = null
)

/**
 * Respon endpoint POST /api/v1/auth/register.
 */
data class ResponRegister(
    val message: String,
    val data: DataPengguna? = null
)

/**
 * Respon endpoint POST /api/v1/auth/login yang membawa token JWT.
 */
data class ResponLogin(
    val message: String,
    val token: String? = null,
    val user: DataPengguna? = null
)

/**
 * Item detail error validasi dari express-validator pada backend.
 */
data class ItemValidasiError(
    val msg: String? = null,
    val path: String? = null
)

/**
 * Struktur respon error umum dari backend RESTful API.
 */
data class ResponError(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ItemValidasiError>? = null
)
