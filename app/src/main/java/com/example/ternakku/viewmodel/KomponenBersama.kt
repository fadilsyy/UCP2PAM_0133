@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.view

import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import com.example.ternakku.R
import com.example.ternakku.modeldata.DAFTAR_STATUS
import com.example.ternakku.modeldata.PesanUi
import com.example.ternakku.modeldata.STATUS_TERJUAL
import com.example.ternakku.modeldata.STATUS_TERSEDIA
import com.example.ternakku.viewmodel.FormHewanState
import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ---------- Format dan konversi (tanpa java.time) ----------

internal val LOKAL_INDONESIA: Locale = Locale.forLanguageTag("id-ID")

private fun buatFormatTanggalApi(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

/** Milidetik UTC dari Material 3 DatePicker menjadi yyyy-MM-dd. */
internal fun milidetikKeTanggalApi(milidetik: Long): String =
    buatFormatTanggalApi().format(Date(milidetik))

/** yyyy-MM-dd menjadi milidetik UTC untuk nilai awal DatePicker. */
internal fun tanggalApiKeMilidetik(tanggal: String): Long? =
    try {
        buatFormatTanggalApi().parse(tanggal)?.time
    } catch (e: ParseException) {
        null
    }

/** yyyy-MM-dd menjadi tampilan terbaca, mis. 20 Mei 2023. Null bila format tidak dikenali. */
internal fun formatTanggalBaca(tanggal: String): String? {
    val tanggalDate: Date? = try {
        buatFormatTanggalApi().parse(tanggal)
    } catch (e: ParseException) {
        null
    }
    if (tanggalDate == null) return null
    val formatBaca = SimpleDateFormat("d MMMM yyyy", LOKAL_INDONESIA).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatBaca.format(tanggalDate)
}

@Composable
fun PesanUi.ambilTeks(): String = when (this) {
    is PesanUi.Teks -> teks
    is PesanUi.Sumber -> stringResource(id)
}

@Composable
fun teksRupiah(harga: Int): String =
    stringResource(
        R.string.format_rupiah,
        NumberFormat.getIntegerInstance(LOKAL_INDONESIA).format(harga)
    )

@Composable
fun teksTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return stringResource(R.string.tanggal_kosong)
    return formatTanggalBaca(tanggal) ?: tanggal
}

@Composable
fun teksStatus(status: String): String = when (status) {
    STATUS_TERSEDIA -> stringResource(R.string.status_tersedia)
    STATUS_TERJUAL -> stringResource(R.string.status_terjual)
    else -> status
}

/** Slot supportingText untuk pesan error validasi; null bila tidak ada error. */
internal fun pesanBantu(@StringRes id: Int?): (@Composable () -> Unit)? {
    if (id == null) return null
    return { Text(stringResource(id)) }
}

// ---------- Komponen umum ----------

@Composable
fun BarAtas(
    judul: String,
    modifier: Modifier = Modifier,
    onKembali: (() -> Unit)? = null,
    aksi: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(judul) },
        modifier = modifier,
        navigationIcon = {
            if (onKembali != null) {
                IconButton(onClick = onKembali) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_kembali)
                    )
                }
            }
        },
        actions = aksi,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
fun IndikatorLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/** Indikator kecil di dalam tombol saat request berjalan. */
@Composable
fun IndikatorTombol() {
    CircularProgressIndicator(
        modifier = Modifier.size(dimensionResource(R.dimen.ukuran_loading_tombol)),
        strokeWidth = dimensionResource(R.dimen.tebal_garis_loading_tombol)
    )
}

@Composable
fun TampilanError(
    pesan: PesanUi,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.jarak_sedang)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = pesan.ambilTeks(),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_sedang)))
        Button(onClick = onCobaLagi) {
            Text(stringResource(R.string.aksi_coba_lagi))
        }
    }
}

@Composable
fun TampilanKosong(teks: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(dimensionResource(R.dimen.jarak_sedang)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun KotakPesan(teks: String, adalahError: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (adalahError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (adalahError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        }
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(dimensionResource(R.dimen.jarak_sedang))
        )
    }
}

@Composable
fun LabelStatus(status: String, modifier: Modifier = Modifier) {
    val tersedia = status == STATUS_TERSEDIA
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (tersedia) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (tersedia) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    ) {
        Text(
            text = teksStatus(status),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.jarak_kecil),
                vertical = dimensionResource(R.dimen.jarak_sangat_kecil)
            )
        )
    }
}

@Composable
fun DialogKonfirmasiHapus(onKonfirmasi: () -> Unit, onBatal: () -> Unit) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(stringResource(R.string.detail_dialog_hapus_judul)) },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) {
                Text(stringResource(R.string.aksi_hapus))
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(stringResource(R.string.aksi_batal))
            }
        }
    )
}

/** Dialog konfirmasi umum (tandai terjual, keluar). */
@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    teksKonfirmasi: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = { Text(pesan) },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) {
                Text(teksKonfirmasi)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(stringResource(R.string.aksi_batal))
            }
        }
    )
}

@Composable
fun KolomPassword(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    terlihat: Boolean,
    onAlihkanTerlihat: () -> Unit,
    enabled: Boolean,
    @StringRes idError: Int?,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        isError = idError != null,
        supportingText = pesanBantu(idError),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (terlihat) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = onAlihkanTerlihat) {
                Icon(
                    imageVector = if (terlihat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = stringResource(
                        if (terlihat) R.string.cd_sembunyikan_password else R.string.cd_tampilkan_password
                    )
                )
            }
        }
    )
}

// ---------- Form hewan (dipakai layar Tambah dan Ubah) ----------

@Composable
fun FormHewan(
    form: FormHewanState,
    sedangMenyimpan: Boolean,
    pesanError: PesanUi?,
    onSimpan: () -> Unit,
    onKonfirmasiTerjual: () -> Unit,
    onBatalKonfirmasiTerjual: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aktif = !sedangMenyimpan
    var tampilkanPicker by rememberSaveable { mutableStateOf(false) }
    var menuStatusTerbuka by remember { mutableStateOf(false) }

    // Field read-only dibuka lewat ketukan (Release), bukan lewat input teks
    val sumberTanggal = remember { MutableInteractionSource() }
    LaunchedEffect(sumberTanggal) {
        sumberTanggal.interactions.collect { interaksi ->
            if (interaksi is PressInteraction.Release) tampilkanPicker = true
        }
    }
    val sumberStatus = remember { MutableInteractionSource() }
    LaunchedEffect(sumberStatus) {
        sumberStatus.interactions.collect { interaksi ->
            if (interaksi is PressInteraction.Release) menuStatusTerbuka = true
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.jarak_sedang)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang))
    ) {
        OutlinedTextField(
            value = form.nama,
            onValueChange = form::ubahNama,
            modifier = Modifier.fillMaxWidth(),
            enabled = aktif,
            singleLine = true,
            label = { Text(stringResource(R.string.form_nama)) },
            isError = form.errorNama != null,
            supportingText = pesanBantu(form.errorNama)
        )

        OutlinedTextField(
            value = form.jenis,
            onValueChange = form::ubahJenis,
            modifier = Modifier.fillMaxWidth(),
            enabled = aktif,
            singleLine = true,
            label = { Text(stringResource(R.string.form_jenis)) },
            isError = form.errorJenis != null,
            supportingText = pesanBantu(form.errorJenis)
        )

        OutlinedTextField(
            value = form.tanggalLahir?.let { formatTanggalBaca(it) ?: it }.orEmpty(),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = aktif,
            readOnly = true,
            singleLine = true,
            label = { Text(stringResource(R.string.form_tanggal_lahir)) },
            placeholder = { Text(stringResource(R.string.form_tanggal_placeholder)) },
            trailingIcon = {
                if (form.tanggalLahir != null) {
                    IconButton(onClick = { form.ubahTanggal(null) }, enabled = aktif) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.cd_kosongkan_tanggal)
                        )
                    }
                }
            },
            interactionSource = sumberTanggal
        )

        OutlinedTextField(
            value = form.harga,
            onValueChange = form::ubahHarga,
            modifier = Modifier.fillMaxWidth(),
            enabled = aktif,
            singleLine = true,
            label = { Text(stringResource(R.string.form_harga)) },
            isError = form.errorHarga != null,
            supportingText = pesanBantu(form.errorHarga),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = teksStatus(form.status),
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                enabled = aktif,
                readOnly = true,
                singleLine = true,
                label = { Text(stringResource(R.string.form_status)) },
                interactionSource = sumberStatus
            )
            DropdownMenu(
                expanded = menuStatusTerbuka,
                onDismissRequest = { menuStatusTerbuka = false }
            ) {
                DAFTAR_STATUS.forEach { pilihan ->
                    DropdownMenuItem(
                        text = { Text(teksStatus(pilihan)) },
                        onClick = {
                            form.ubahStatus(pilihan)
                            menuStatusTerbuka = false
                        }
                    )
                }
            }
        }

        if (pesanError != null) {
            KotakPesan(teks = pesanError.ambilTeks(), adalahError = true)
        }

        Button(
            onClick = onSimpan,
            enabled = aktif,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sedangMenyimpan) {
                IndikatorTombol()
            } else {
                Text(stringResource(R.string.aksi_simpan))
            }
        }
    }

    if (tampilkanPicker) {
        val stateTanggal = rememberDatePickerState(
            initialSelectedDateMillis = form.tanggalLahir?.let { tanggalApiKeMilidetik(it) }
        )
        DatePickerDialog(
            onDismissRequest = { tampilkanPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        stateTanggal.selectedDateMillis?.let {
                            form.ubahTanggal(milidetikKeTanggalApi(it))
                        }
                        tampilkanPicker = false
                    }
                ) {
                    Text(stringResource(R.string.aksi_pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanPicker = false }) {
                    Text(stringResource(R.string.aksi_batal))
                }
            }
        ) {
            DatePicker(state = stateTanggal)
        }
    }

    if (form.tampilkanKonfirmasiTerjual) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_terjual_judul),
            pesan = stringResource(R.string.dialog_terjual_pesan),
            teksKonfirmasi = stringResource(R.string.dialog_terjual_konfirmasi),
            onKonfirmasi = onKonfirmasiTerjual,
            onBatal = onBatalKonfirmasiTerjual
        )
    }
}