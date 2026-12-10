package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.HasilApi
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.PesanUi
import com.example.ternakku.repositori.AuthRepository
import com.example.ternakku.repositori.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface KatalogUiState {
    data object Loading : KatalogUiState
    data class Success(val daftar: List<Hewan>) : KatalogUiState
    data class Error(val pesan: PesanUi) : KatalogUiState
}

class KatalogViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState: KatalogUiState by mutableStateOf(KatalogUiState.Loading)
        private set
    var kueri by mutableStateOf("")
        private set

    private var jobMuat: Job? = null

    /**
     * Memuat daftar hewan. Bila data sudah tampil, pemuatan ulang berjalan tanpa indikator
     * loading agar layar tidak berkedip (mis. saat kembali dari layar lain atau rotasi).
     */
    fun muat(paksaLoading: Boolean = false) {
        jobMuat?.cancel()
        if (paksaLoading || uiState !is KatalogUiState.Success) {
            uiState = KatalogUiState.Loading
        }
        jobMuat = viewModelScope.launch {
            uiState = when (val hasil = hewanRepository.daftar()) {
                is HasilApi.Berhasil -> KatalogUiState.Success(hasil.data)
                is HasilApi.Gagal -> KatalogUiState.Error(hasil.pesan)
            }
        }
    }

    fun ubahKueri(nilai: String) {
        kueri = nilai
    }

    /** Pencarian lokal pada nama (tidak peka huruf besar-kecil, mengandung teks). */
    fun saring(data: List<Hewan>): List<Hewan> {
        val kataKunci = kueri.trim()
        return if (kataKunci.isEmpty()) {
            data
        } else {
            data.filter { it.nama.contains(kataKunci, ignoreCase = true) }
        }
    }

    fun keluar() {
        authRepository.logout()
    }
}