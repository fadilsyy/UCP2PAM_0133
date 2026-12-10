@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.viewmodel.KatalogUiState
import com.example.ternakku.viewmodel.KatalogViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun KatalogScreen(
    onItemClick: (Int) -> Unit,
    onTambah: () -> Unit,
    onKeluar: () -> Unit,
    viewModel: KatalogViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilkanDialogKeluar by rememberSaveable { mutableStateOf(false) }

    // Muat ulang setiap kali layar ditampilkan kembali (setelah tambah, ubah, hapus)
    LifecycleResumeEffect(Unit) {
        viewModel.muat()
        onPauseOrDispose { }
    }

    if (tampilkanDialogKeluar) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_keluar_judul),
            pesan = stringResource(R.string.dialog_keluar_pesan),
            teksKonfirmasi = stringResource(R.string.aksi_keluar),
            onKonfirmasi = {
                tampilkanDialogKeluar = false
                viewModel.keluar()
                onKeluar()
            },
            onBatal = { tampilkanDialogKeluar = false }
        )
    }

    Scaffold(
        topBar = {
            BarAtas(
                judul = stringResource(R.string.katalog_judul),
                aksi = {
                    IconButton(onClick = { tampilkanDialogKeluar = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.cd_keluar)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTambah,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_tambah)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            KolomPencarian(
                kueri = viewModel.kueri,
                onKueriBerubah = viewModel::ubahKueri
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val state = viewModel.uiState) {
                    KatalogUiState.Loading -> IndikatorLoading(Modifier.fillMaxSize())

                    is KatalogUiState.Error -> TampilanError(
                        pesan = state.pesan,
                        onCobaLagi = { viewModel.muat(paksaLoading = true) },
                        modifier = Modifier.fillMaxSize()
                    )

                    is KatalogUiState.Success -> {
                        val tersaring = viewModel.saring(state.daftar)
                        when {
                            state.daftar.isEmpty() -> TampilanKosong(
                                teks = stringResource(R.string.katalog_kosong),
                                modifier = Modifier.fillMaxSize()
                            )

                            tersaring.isEmpty() -> TampilanKosong(
                                teks = stringResource(R.string.katalog_tidak_ditemukan),
                                modifier = Modifier.fillMaxSize()
                            )

                            else -> LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = dimensionResource(R.dimen.jarak_sedang),
                                    end = dimensionResource(R.dimen.jarak_sedang),
                                    top = dimensionResource(R.dimen.jarak_kecil),
                                    bottom = dimensionResource(R.dimen.ruang_bawah_fab)
                                ),
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.jarak_kecil)
                                )
                            ) {
                                items(items = tersaring, key = { it.id }) { hewan ->
                                    ItemHewan(hewan = hewan, onClick = { onItemClick(hewan.id) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KolomPencarian(
    kueri: String,
    onKueriBerubah: (String) -> Unit
) {
    OutlinedTextField(
        value = kueri,
        onValueChange = onKueriBerubah,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.jarak_sedang),
                vertical = dimensionResource(R.dimen.jarak_kecil)
            ),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.katalog_cari)) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.cd_cari)
            )
        },
        trailingIcon = {
            if (kueri.isNotEmpty()) {
                IconButton(onClick = { onKueriBerubah("") }) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = stringResource(R.string.cd_bersihkan_pencarian)
                    )
                }
            }
        }
    )
}

@Composable
private fun ItemHewan(hewan: Hewan, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.jarak_sedang)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sangat_kecil))
        ) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = teksRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LabelStatus(status = hewan.status)
            }
        }
    }
}