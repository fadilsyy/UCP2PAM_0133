package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.modeldata.HasilApi
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.PesanUi
import com.example.ternakku.modeldata.STATUS_TERJUAL
import com.example.ternakku.modeldata.STATUS_TERSEDIA
import com.example.ternakku.repositori.HewanRepository
import kotlinx.coroutines.launch

/** State form yang dipakai bersama oleh TambahViewModel dan UbahViewModel. */
class FormHewanState {
    var nama by mutableStateOf("")
        private set
    var jenis by mutableStateOf("")
        private set
    var tanggalLahir by mutableStateOf<String?>(null)
        private set
    var harga by mutableStateOf("")
        private set
    var status by mutableStateOf(STATUS_TERSEDIA)
        private set

    var errorNama by mutableStateOf<Int?>(null)
        private set
    var errorJenis by mutableStateOf<Int?>(null)
        private set
    var errorHarga by mutableStateOf<Int?>(null)
        private set

    var tampilkanKonfirmasiTerjual by mutableStateOf(false)
        private set

    fun ubahNama(nilai: String) {
        nama = nilai
        errorNama = null
    }

    fun ubahJenis(nilai: String) {
        jenis = nilai
        errorJenis = null
    }

    /** [nilai] berformat yyyy-MM-dd, atau null bila dikosongkan. */
    fun ubahTanggal(nilai: String?) {
        tanggalLahir = nilai
    }

    fun ubahHarga(nilai: String) {
        harga = nilai.filter { it.isDigit() }.take(10)
        errorHarga = null
    }

    fun ubahStatus(nilai: String) {
        status = nilai
    }

    fun isi(hewan: Hewan) {
        nama = hewan.nama
        jenis = hewan.jenis
        tanggalLahir = hewan.tanggalLahir
        harga = hewan.harga.toString()
        status = hewan.status
        errorNama = null
        errorJenis = null
        errorHarga = null
    }

    /** Mengembalikan request bila valid; bila tidak, menandai error per field dan mengembalikan null. */
    fun validasi(): HewanRequest? {
        val namaBersih = nama.trim()
        val jenisBersih = jenis.trim()
        val hargaInt = harga.trim().toIntOrNull()?.takeIf { it > 0 }

        errorNama = if (namaBersih.isEmpty()) R.string.error_nama_kosong else null
        errorJenis = if (jenisBersih.isEmpty()) R.string.error_jenis_kosong else null
        errorHarga = if (hargaInt == null) R.string.error_harga_tidak_valid else null

        if (namaBersih.isEmpty() || jenisBersih.isEmpty() || hargaInt == null) return null

        return HewanRequest(
            nama = namaBersih,
            jenis = jenisBersih,
            tanggalLahir = tanggalLahir,
            harga = hargaInt,
            status = status
        )
    }

    /**
     * Validasi, lalu: bila status terjual, tampilkan konfirmasi dan kembalikan null;
     * selain itu kembalikan request yang boleh langsung dikirim.
     */
    fun siapkanPengiriman(): HewanRequest? {
        val request = validasi() ?: return null
        if (request.status == STATUS_TERJUAL) {
            tampilkanKonfirmasiTerjual = true
            return null
        }
        return request
    }

    /** Dipanggil saat pengguna menyetujui dialog konfirmasi terjual. */
    fun konfirmasiTerjual(): HewanRequest? {
        tampilkanKonfirmasiTerjual = false
        return validasi()
    }

    fun batalkanKonfirmasiTerjual() {
        tampilkanKonfirmasiTerjual = false
    }
}

class TambahViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    val form = FormHewanState()

    var sedangMenyimpan by mutableStateOf(false)
        private set
    var pesanError by mutableStateOf<PesanUi?>(null)
        private set
    var berhasil by mutableStateOf(false)
        private set

    fun simpan() {
        if (sedangMenyimpan) return
        pesanError = null
        val request = form.siapkanPengiriman() ?: return
        kirim(request)
    }

    fun simpanSetelahKonfirmasi() {
        if (sedangMenyimpan) return
        pesanError = null
        val request = form.konfirmasiTerjual() ?: return
        kirim(request)
    }

    fun batalkanKonfirmasi() {
        form.batalkanKonfirmasiTerjual()
    }

    private fun kirim(request: HewanRequest) {
        viewModelScope.launch {
            sedangMenyimpan = true
            when (val hasil = hewanRepository.tambah(request)) {
                is HasilApi.Berhasil -> berhasil = true
                is HasilApi.Gagal -> pesanError = hasil.pesan
            }
            sedangMenyimpan = false
        }
    }
}