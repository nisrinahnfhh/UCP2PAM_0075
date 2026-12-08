package com.example.ucp2.data.model

import com.google.gson.annotations.SerializedName

// ---------- AUTH ----------
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null
)

// ---------- KATALOG HEWAN ----------
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String? = null,
    val data: T? = null
)

object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}