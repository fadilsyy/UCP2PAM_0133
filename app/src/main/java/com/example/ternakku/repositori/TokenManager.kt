package com.example.ternakku.repositori

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences(NAMA_BERKAS, Context.MODE_PRIVATE)

    fun simpan(token: String) {
        prefs.edit().putString(KUNCI_TOKEN, token).apply()
    }

    fun ambil(): String? = prefs.getString(KUNCI_TOKEN, null)

    fun hapus() {
        prefs.edit().remove(KUNCI_TOKEN).apply()
    }

    private companion object {
        const val NAMA_BERKAS = "ternakku_prefs"
        const val KUNCI_TOKEN = "token"
    }
}