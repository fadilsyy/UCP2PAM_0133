package com.example.ternakku.repositori

import com.example.ternakku.R
import com.example.ternakku.apiservice.AuthApiService
import com.example.ternakku.modeldata.ErrorResponse
import com.example.ternakku.modeldata.HasilApi
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.PesanUi
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class AuthRepository(
    private val api: AuthApiService,
    private val tokenManager: TokenManager,
    private val json: Json
) {
    suspend fun register(username: String, email: String, password: String): HasilApi<RegisterResponse> =
        panggilApi(json, periksaSesi = false) {
            api.register(RegisterRequest(username, email, password))
        }

    suspend fun login(email: String, password: String): HasilApi<LoginResponse> {
        val hasil = panggilApi(json, periksaSesi = false) {
            api.login(LoginRequest(email, password))
        }
        if (hasil is HasilApi.Berhasil) {
            tokenManager.simpan(hasil.data.token)
        }
        return hasil
    }

    fun logout() {
        tokenManager.hapus()
    }
}

internal suspend fun <T> panggilApi(
    json: Json,
    periksaSesi: Boolean,
    blok: suspend () -> T
): HasilApi<T> {
    return try {
        HasilApi.Berhasil(blok())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (periksaSesi && (e.code() == 401 || e.code() == 403)) {
            HasilApi.Gagal(PesanUi.Sumber(R.string.pesan_sesi_berakhir))
        } else {
            HasilApi.Gagal(uraiPesanServer(e, json))
        }
    } catch (e: IOException) {
        HasilApi.Gagal(PesanUi.Sumber(R.string.error_jaringan))
    } catch (e: Exception) {
        HasilApi.Gagal(PesanUi.Sumber(R.string.error_umum))
    }
}

private fun uraiPesanServer(e: HttpException, json: Json): PesanUi {
    val isi = try {
        e.response()?.errorBody()?.string()
    } catch (ex: IOException) {
        null
    }
    if (isi.isNullOrBlank()) return PesanUi.Sumber(R.string.error_umum)

    val error = try {
        json.decodeFromString(ErrorResponse.serializer(), isi)
    } catch (ex: Exception) {
        null
    } ?: return PesanUi.Sumber(R.string.error_umum)

    val pesan = error.errors?.firstOrNull()?.msg ?: error.message
    return if (pesan.isNullOrBlank()) {
        PesanUi.Sumber(R.string.error_umum)
    } else {
        PesanUi.Teks(pesan)
    }
}