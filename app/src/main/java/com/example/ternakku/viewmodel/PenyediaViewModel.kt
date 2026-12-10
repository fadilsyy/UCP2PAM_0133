package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernakku

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(aplikasiTernakku().container.authRepository)
        }
        initializer {
            RegisterViewModel(aplikasiTernakku().container.authRepository)
        }
        initializer {
            val container = aplikasiTernakku().container
            KatalogViewModel(container.hewanRepository, container.authRepository)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakku().container.hewanRepository
            )
        }
        initializer {
            TambahViewModel(aplikasiTernakku().container.hewanRepository)
        }
        initializer {
            UbahViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakku().container.hewanRepository
            )
        }
    }
}

fun CreationExtras.aplikasiTernakku(): AplikasiTernakku =
    this[AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernakku