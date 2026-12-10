package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.HasilApi
import com.example.ternakku.modeldata.PesanUi
import com.example.ternakku.repositori.HewanRepository
import com.example.ternakku.uicontroller.DestinasiUbah
import kotlinx.coroutines.launch

sealed interface UbahUiState {
    data object Loading : UbahUiState
    data object Siap : UbahUiState
    data class Error(val pesan: PesanUi) : UbahUiState
}

class UbahViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle.get<Int>(DestinasiUbah.ARG_ID))

    val form = FormHewanState()

    var uiState: UbahUiState by mutableStateOf(UbahUiState.Loading)
        private set
    var sedangMenyimpan by mutableStateOf(false)
        private set
    var pesanError by mutableStateOf<PesanUi?>(null)
        private set
    var berhasil by mutableStateOf(false)
        private set

    init {
        muat()
    }

    fun muat() {
        uiState = UbahUiState.Loading
        viewModelScope.launch {
            when (val hasil = hewanRepository.detail(idHewan)) {
                is HasilApi.Berhasil -> {
                    form.isi(hasil.data)
                    uiState = UbahUiState.Siap
                }
                is HasilApi.Gagal -> uiState = UbahUiState.Error(hasil.pesan)
            }
        }
    }

    fun simpan() {
        if (sedangMenyimpan) return
        pesanError = null
        val request = form.validasi() ?: return

        viewModelScope.launch {
            sedangMenyimpan = true
            when (val hasil = hewanRepository.ubah(idHewan, request)) {
                is HasilApi.Berhasil -> berhasil = true
                is HasilApi.Gagal -> pesanError = hasil.pesan
            }
            sedangMenyimpan = false
        }
    }
}