@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.UbahUiState
import com.example.ternakku.viewmodel.UbahViewModel

@Composable
fun FormUbahScreen(
    onKembali: () -> Unit,
    onBerhasil: () -> Unit,
    viewModel: UbahViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.berhasil) {
        if (viewModel.berhasil) onBerhasil()
    }

    Scaffold(
        topBar = {
            BarAtas(
                judul = stringResource(R.string.form_ubah_judul),
                onKembali = onKembali
            )
        }
    ) { innerPadding ->
        when (val state = viewModel.uiState) {
            UbahUiState.Loading -> IndikatorLoading(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            is UbahUiState.Error -> TampilanError(
                pesan = state.pesan,
                onCobaLagi = viewModel::muat,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            UbahUiState.Siap -> FormHewan(
                form = viewModel.form,
                sedangMenyimpan = viewModel.sedangMenyimpan,
                pesanError = viewModel.pesanError,
                onSimpan = viewModel::simpan,
                onKonfirmasiTerjual = viewModel::simpanSetelahKonfirmasi,
                onBatalKonfirmasiTerjual = viewModel::batalkanKonfirmasi,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
            )
        }
    }
}