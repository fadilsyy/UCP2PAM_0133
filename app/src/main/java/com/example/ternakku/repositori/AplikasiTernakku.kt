package com.example.ternakku.repositori

import android.app.Application

class AplikasiTernakku : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}