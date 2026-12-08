package com.example.ucp2.data.repository

import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.service.TernakApiService
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val message: String) : ApiResult<Nothing>
}

class TernakRepository(
    private val api: TernakApiService,
    private val tokenManager: TokenManager
) {

    // ---------- AUTH ----------
    suspend fun login(email: String, password: String): ApiResult<String> = safeCall {
        val res = api.login(LoginRequest(email.trim(), password))
        val token = res.token ?: throw IllegalStateException("Token tidak diterima dari server")
        tokenManager.saveSession(token, res.user?.username.orEmpty())
        res.message ?: "Login berhasil"
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<String> = safeCall {
        val res = api.register(RegisterRequest(username.trim(), email.trim(), password))
        res.message ?: "Registrasi berhasil"
    }

    fun logout() = tokenManager.clear()

    fun username(): String = tokenManager.getUsername()

    // ---------- CRUDS HEWAN ----------
    suspend fun getHewanList(search: String?, status: String?): ApiResult<List<Hewan>> = safeCall {
        api.getHewanList(
            search = search?.trim()?.takeIf { it.isNotEmpty() },
            status = status
        ).data.orEmpty()
    }

    suspend fun getHewan(id: Int): ApiResult<Hewan> = safeCall {
        api.getHewan(id).data ?: throw IllegalStateException("Data hewan kosong")
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<String> = safeCall {
        api.createHewan(request).message ?: "Data berhasil ditambahkan"
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<String> = safeCall {
        api.updateHewan(id, request).message ?: "Data berhasil diperbarui"
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> = safeCall {
        api.deleteHewan(id).message ?: "Data berhasil dihapus"
    }

    // ---------- ERROR HANDLING ----------
    private suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            ApiResult.Error(parseHttpError(e))
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet dan pastikan backend sudah berjalan.")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Terjadi kesalahan yang tidak diketahui")
        }
    }

    /** Backend mengirim {message} atau {errors:[{msg}]} (express-validator). */
    private fun parseHttpError(e: HttpException): String {
        val fallback = when (e.code()) {
            401 -> "Email atau password salah / sesi berakhir"
            403 -> "Sesi berakhir, silakan login kembali"
            404 -> "Data tidak ditemukan"
            500 -> "Terjadi kesalahan pada server"
            else -> "Terjadi kesalahan (kode ${e.code()})"
        }
        return try {
            val body = e.response()?.errorBody()?.string().orEmpty()
            if (body.isBlank()) return fallback
            val json = JsonParser.parseString(body).asJsonObject
            when {
                json.has("errors") && json.get("errors").isJsonArray -> {
                    json.getAsJsonArray("errors")
                        .mapNotNull { it.asJsonObject.get("msg")?.asString }
                        .distinct()
                        .joinToString("\n")
                        .ifBlank { fallback }
                }
                json.has("message") -> json.get("message").asString
                else -> fallback
            }
        } catch (ex: Exception) {
            fallback
        }
    }
}