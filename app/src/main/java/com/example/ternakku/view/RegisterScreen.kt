@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onKembali: () -> Unit,
    onBerhasilDaftar: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.berhasilDaftar) {
        if (viewModel.berhasilDaftar) onBerhasilDaftar()
    }

    Scaffold(
        topBar = {
            BarAtas(
                judul = stringResource(R.string.register_judul),
                onKembali = onKembali
            )
        }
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
            val pesanError = viewModel.pesanError
            if (pesanError != null) {
                KotakPesan(teks = pesanError.ambilTeks(), adalahError = true)
            }

            OutlinedTextField(
                value = viewModel.username,
                onValueChange = viewModel::ubahUsername,
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.sedangMemuat,
                singleLine = true,
                label = { Text(stringResource(R.string.register_username)) },
                isError = viewModel.errorUsername != null,
                supportingText = pesanBantu(viewModel.errorUsername)
            )

            OutlinedTextField(
                value = viewModel.email,
                onValueChange = viewModel::ubahEmail,
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.sedangMemuat,
                singleLine = true,
                label = { Text(stringResource(R.string.register_email)) },
                isError = viewModel.errorEmail != null,
                supportingText = pesanBantu(viewModel.errorEmail),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            KolomPassword(
                nilai = viewModel.password,
                onNilaiBerubah = viewModel::ubahPassword,
                label = stringResource(R.string.register_password),
                terlihat = viewModel.passwordTerlihat,
                onAlihkanTerlihat = viewModel::alihkanPasswordTerlihat,
                enabled = !viewModel.sedangMemuat,
                idError = viewModel.errorPassword
            )

            Button(
                onClick = viewModel::daftar,
                enabled = !viewModel.sedangMemuat,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.sedangMemuat) {
                    IndikatorTombol()
                } else {
                    Text(stringResource(R.string.register_tombol_daftar))
                }
            }
        }
    }
}