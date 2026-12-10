package com.example.ternakku.viewmodel

import android.util.Patterns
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

internal fun emailValid(email: String): Boolean =
    email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var passwordTerlihat by mutableStateOf(false)
        private set
    var errorEmail by mutableStateOf<Int?>(null)
        private set
    var errorPassword by mutableStateOf<Int?>(null)
        private set
    var pesanError by mutableStateOf<PesanUi?>(null)
        private set
    var sedangMemuat by mutableStateOf(false)
        private set
    var berhasilMasuk by mutableStateOf(false)
        private set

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

    fun masuk() {
        if (sedangMemuat) return
        val emailBersih = email.trim().lowercase()

        errorEmail = if (emailValid(emailBersih)) null else R.string.error_email_tidak_valid
        errorPassword = if (password.isEmpty()) R.string.error_password_kosong else null
        if (errorEmail != null || errorPassword != null) return

        viewModelScope.launch {
            sedangMemuat = true
            pesanError = null
            when (val hasil = authRepository.login(emailBersih, password)) {
                is HasilApi.Berhasil -> berhasilMasuk = true
                is HasilApi.Gagal -> pesanError = hasil.pesan
            }
            sedangMemuat = false
        }
    }
}