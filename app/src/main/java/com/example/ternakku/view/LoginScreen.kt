@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.DestinasiLogin
import com.example.ternakku.viewmodel.LoginViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun LoginScreen(
    kodePesan: String?,
    onNavigasiDaftar: () -> Unit,
    onBerhasilMasuk: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.berhasilMasuk) {
        if (viewModel.berhasilMasuk) onBerhasilMasuk()
    }

    val idPesanInfo = when (kodePesan) {
        DestinasiLogin.PESAN_REGISTRASI_BERHASIL -> R.string.pesan_registrasi_berhasil
        DestinasiLogin.PESAN_SESI_BERAKHIR -> R.string.pesan_sesi_berakhir
        else -> null
    }

    Scaffold(
        topBar = { BarAtas(judul = stringResource(R.string.app_name)) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.jarak_sedang)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang))
        ) {
            Text(
                text = stringResource(R.string.login_judul),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            val pesanError = viewModel.pesanError
            if (pesanError != null) {
                KotakPesan(teks = pesanError.ambilTeks(), adalahError = true)
            } else if (idPesanInfo != null) {
                KotakPesan(
                    teks = stringResource(idPesanInfo),
                    adalahError = kodePesan == DestinasiLogin.PESAN_SESI_BERAKHIR
                )
            }

            OutlinedTextField(
                value = viewModel.email,
                onValueChange = viewModel::ubahEmail,
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.sedangMemuat,
                singleLine = true,
                label = { Text(stringResource(R.string.login_email)) },
                isError = viewModel.errorEmail != null,
                supportingText = pesanBantu(viewModel.errorEmail),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            KolomPassword(
                nilai = viewModel.password,
                onNilaiBerubah = viewModel::ubahPassword,
                label = stringResource(R.string.login_password),
                terlihat = viewModel.passwordTerlihat,
                onAlihkanTerlihat = viewModel::alihkanPasswordTerlihat,
                enabled = !viewModel.sedangMemuat,
                idError = viewModel.errorPassword
            )

            Button(
                onClick = viewModel::masuk,
                enabled = !viewModel.sedangMemuat,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.sedangMemuat) {
                    IndikatorTombol()
                } else {
                    Text(stringResource(R.string.login_tombol_masuk))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.login_belum_punya_akun))
                TextButton(
                    onClick = onNavigasiDaftar,
                    enabled = !viewModel.sedangMemuat
                ) {
                    Text(stringResource(R.string.login_tombol_daftar))
                }
            }
        }
    }
}