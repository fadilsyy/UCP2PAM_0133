package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.HasilApi
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.PesanUi
import com.example.ternakku.repositori.HewanRepository
import com.example.ternakku.uicontroller.DestinasiDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val hewan: Hewan) : DetailUiState
    data class Error(val pesan: PesanUi) : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle.get<Int>(DestinasiDetail.ARG_ID))

    var uiState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set
    var tampilkanDialogHapus by mutableStateOf(false)
        private set
    var sedangMenghapus by mutableStateOf(false)
        private set
    var pesanAksi by mutableStateOf<PesanUi?>(null)
        private set
    var selesaiHapus by mutableStateOf(false)
        private set

    private var jobMuat: Job? = null

    fun muat(paksaLoading: Boolean = false) {
        jobMuat?.cancel()
        if (paksaLoading || uiState !is DetailUiState.Success) {
            uiState = DetailUiState.Loading
        }
        jobMuat = viewModelScope.launch {
            uiState = when (val hasil = hewanRepository.detail(idHewan)) {
                is HasilApi.Berhasil -> DetailUiState.Success(hasil.data)
                is HasilApi.Gagal -> DetailUiState.Error(hasil.pesan)
            }
        }
    }

    fun mintaHapus() {
        tampilkanDialogHapus = true
    }

    fun batalHapus() {
        tampilkanDialogHapus = false
    }

    fun konfirmasiHapus() {
        if (sedangMenghapus) return
        tampilkanDialogHapus = false
        pesanAksi = null
        viewModelScope.launch {
            sedangMenghapus = true
            when (val hasil = hewanRepository.hapus(idHewan)) {
                is HasilApi.Berhasil -> selesaiHapus = true
                is HasilApi.Gagal -> pesanAksi = hasil.pesan
            }
            sedangMenghapus = false
        }
    }

    fun pesanAksiDibaca() {
        pesanAksi = null
    }
}