package com.example.ucp2pam.data.model

import com.google.gson.annotations.SerializedName

/**
 * Representasi entitas hewan ternak sesuai model Sequelize Hewan.
 */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    @SerializedName("createdAt")
    val dibuatPada: String? = null,
    @SerializedName("updatedAt")
    val diperbaruiPada: String? = null
)

/**
 * Payload permintaan untuk menambah atau mengubah data hewan ternak.
 */
data class PermintaanHewan(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

/**
 * Respon endpoint GET /api/v1/hewan.
 */
data class ResponDaftarHewan(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>? = null
)

/**
 * Respon endpoint GET /api/v1/hewan/{id}, POST, dan PUT.
 */
data class ResponDetailHewan(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

/**
 * Respon endpoint DELETE /api/v1/hewan/{id}.
 */
data class ResponHapusHewan(
    val success: Boolean,
    val message: String
)
