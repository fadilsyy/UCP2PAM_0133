@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.STATUS_TERJUAL
import com.example.ternakku.viewmodel.DetailUiState
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun DetailScreen(
    onKembali: () -> Unit,
    onUbah: () -> Unit,
    onSelesaiHapus: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Muat ulang setiap kali layar ditampilkan kembali (mis. setelah Ubah)
    LifecycleResumeEffect(Unit) {
        viewModel.muat()
        onPauseOrDispose { }
    }

    LaunchedEffect(viewModel.selesaiHapus) {
        if (viewModel.selesaiHapus) onSelesaiHapus()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val teksPesanAksi = viewModel.pesanAksi?.ambilTeks()
    LaunchedEffect(teksPesanAksi) {
        if (teksPesanAksi != null) {
            snackbarHostState.showSnackbar(teksPesanAksi)
            viewModel.pesanAksiDibaca()
        }
    }

    if (viewModel.tampilkanDialogHapus) {
        DialogKonfirmasiHapus(
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus
        )
    }

    Scaffold(
        topBar = {
            BarAtas(
                judul = stringResource(R.string.detail_judul),
                onKembali = onKembali
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = viewModel.uiState) {
                DetailUiState.Loading -> IndikatorLoading(Modifier.fillMaxSize())

                is DetailUiState.Error -> TampilanError(
                    pesan = state.pesan,
                    onCobaLagi = { viewModel.muat(paksaLoading = true) },
                    modifier = Modifier.fillMaxSize()
                )

                is DetailUiState.Success -> KontenDetail(
                    hewan = state.hewan,
                    sedangMenghapus = viewModel.sedangMenghapus,
                    onUbah = onUbah,
                    onHapus = viewModel::mintaHapus
                )
            }
        }
    }
}

@Composable
private fun KontenDetail(
    hewan: Hewan,
    sedangMenghapus: Boolean,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    // Hewan yang sudah terjual tidak dapat diubah lagi
    val terkunci = hewan.status == STATUS_TERJUAL

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.jarak_sedang)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang))
    ) {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.jarak_sedang)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang))
            ) {
                BarisDetail(label = stringResource(R.string.label_nama), nilai = hewan.nama)
                BarisDetail(label = stringResource(R.string.label_jenis), nilai = hewan.jenis)
                BarisDetail(
                    label = stringResource(R.string.label_tanggal_lahir),
                    nilai = teksTanggal(hewan.tanggalLahir)
                )
                BarisDetail(
                    label = stringResource(R.string.label_harga),
                    nilai = teksRupiah(hewan.harga)
                )
                Column {
                    Text(
                        text = stringResource(R.string.label_status),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LabelStatus(status = hewan.status)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onUbah,
                enabled = !sedangMenghapus && !terkunci,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.cd_ubah)
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.aksi_ubah))
            }

            OutlinedButton(
                onClick = onHapus,
                enabled = !sedangMenghapus,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.weight(1f)
            ) {
                if (sedangMenghapus) {
                    IndikatorTombol()
                } else {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_hapus)
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.aksi_hapus))
                }
            }
        }

        if (terkunci) {
            Text(
                text = stringResource(R.string.detail_catatan_terjual),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BarisDetail(label: String, nilai: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}