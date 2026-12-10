package com.example.ternakku.modeldata

import androidx.annotation.StringRes
import kotlinx.serialization.Serializable

@Serializable
data class FieldError(val msg: String, val path: String? = null)

@Serializable
data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<FieldError>? = null
)

/** Pesan untuk UI: teks dari server apa adanya, atau referensi ke strings.xml. */
sealed interface PesanUi {
    data class Teks(val teks: String) : PesanUi
    data class Sumber(@StringRes val id: Int) : PesanUi
}

/** Hasil pemanggilan API yang dibungkus repository. */
sealed interface HasilApi<out T> {
    data class Berhasil<out T>(val data: T) : HasilApi<T>
    data class Gagal(val pesan: PesanUi) : HasilApi<Nothing>
}