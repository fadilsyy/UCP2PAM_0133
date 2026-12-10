package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val STATUS_TERSEDIA = "tersedia"
const val STATUS_TERJUAL = "terjual"
val DAFTAR_STATUS = listOf(STATUS_TERSEDIA, STATUS_TERJUAL)

@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

// Tanpa nilai default pada tanggalLahir agar null terkirim eksplisit
@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

@Serializable
data class HewanResponse(val success: Boolean, val message: String, val data: Hewan)

@Serializable
data class HewanListResponse(val success: Boolean, val message: String, val data: List<Hewan>)

@Serializable
data class HapusResponse(val success: Boolean, val message: String)