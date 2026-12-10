package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.modeldata.HasilApi
import com.example.ternakku.modeldata.PesanUi
import com.example.ternakku.repositori.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var username by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var passwordTerlihat by mutableStateOf(false)
        private set
    var errorUsername by mutableStateOf<Int?>(null)
        private set
    var errorEmail by mutableStateOf<Int?>(null)
        private set
    var errorPassword by mutableStateOf<Int?>(null)
        private set
    var pesanError by mutableStateOf<PesanUi?>(null)
        private set
    var sedangMemuat by mutableStateOf(false)
        private set
    var berhasilDaftar by mutableStateOf(false)
        private set

    fun ubahUsername(nilai: String) {
        username = nilai
        errorUsername = null
        pesanError = null
    }

    fun ubahEmail(nilai: String) {
        email = nilai
        errorEmail = null
        pesanError = null
    }

    fun ubahPassword(nilai: String) {
        password = nilai
        errorPassword = null
        pesanError = null
    }

    fun alihkanPasswordTerlihat() {
        passwordTerlihat = !passwordTerlihat
    }

    fun daftar() {
        if (sedangMemuat) return
        val usernameBersih = username.trim()
        val emailBersih = email.trim().lowercase()

        errorUsername =
            if (usernameBersih.length < 3 || usernameBersih.any { it.isWhitespace() }) {
                R.string.error_username_tidak_valid
            } else {
                null
            }
        errorEmail = if (emailValid(emailBersih)) null else R.string.error_email_tidak_valid
        errorPassword = if (password.length < 8) R.string.error_password_pendek else null
        if (errorUsername != null || errorEmail != null || errorPassword != null) return

        viewModelScope.launch {
            sedangMemuat = true
            pesanError = null
            when (val hasil = authRepository.register(usernameBersih, emailBersih, password)) {
                is HasilApi.Berhasil -> berhasilDaftar = true
                is HasilApi.Gagal -> pesanError = hasil.pesan
            }
            sedangMemuat = false
        }
    }
}