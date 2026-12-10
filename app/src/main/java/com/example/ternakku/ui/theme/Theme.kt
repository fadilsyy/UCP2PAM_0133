package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.ternakku.R

/** Satu skema terang dari colors.xml. Dynamic color dan tema gelap tidak dipakai. */
@Composable
fun TernakkuTheme(content: @Composable () -> Unit) {
    val skemaTerang = lightColorScheme(
        primary = colorResource(R.color.hijau_utama),
        onPrimary = colorResource(R.color.putih_di_atas_hijau),
        primaryContainer = colorResource(R.color.hijau_wadah),
        onPrimaryContainer = colorResource(R.color.hijau_tua_di_atas_wadah),
        inversePrimary = colorResource(R.color.hijau_muda_terbalik),
        secondary = colorResource(R.color.kuning_utama),
        onSecondary = colorResource(R.color.cokelat_di_atas_kuning),
        secondaryContainer = colorResource(R.color.kuning_wadah),
        onSecondaryContainer = colorResource(R.color.cokelat_di_atas_kuning_wadah),
        tertiary = colorResource(R.color.kuning_tersier),
        onTertiary = colorResource(R.color.cokelat_di_atas_tersier),
        tertiaryContainer = colorResource(R.color.kuning_tersier_wadah),
        onTertiaryContainer = colorResource(R.color.cokelat_di_atas_tersier_wadah),
        background = colorResource(R.color.putih_latar),
        onBackground = colorResource(R.color.teks_di_atas_latar),
        surface = colorResource(R.color.putih_permukaan),
        onSurface = colorResource(R.color.teks_di_atas_permukaan),
        surfaceVariant = colorResource(R.color.permukaan_varian),
        onSurfaceVariant = colorResource(R.color.teks_di_atas_permukaan_varian),
        surfaceTint = colorResource(R.color.hijau_utama),
        inverseSurface = colorResource(R.color.permukaan_terbalik),
        inverseOnSurface = colorResource(R.color.teks_di_atas_permukaan_terbalik),
        error = colorResource(R.color.kesalahan),
        onError = colorResource(R.color.putih_di_atas_kesalahan),
        errorContainer = colorResource(R.color.kesalahan_wadah),
        onErrorContainer = colorResource(R.color.teks_di_atas_kesalahan_wadah),
        outline = colorResource(R.color.garis_tepi),
        outlineVariant = colorResource(R.color.garis_tepi_varian),
        scrim = colorResource(R.color.black),
        surfaceBright = colorResource(R.color.permukaan_terang),
        surfaceDim = colorResource(R.color.permukaan_redup),
        surfaceContainerLowest = colorResource(R.color.permukaan_wadah_terendah),
        surfaceContainerLow = colorResource(R.color.permukaan_wadah_rendah),
        surfaceContainer = colorResource(R.color.permukaan_wadah),
        surfaceContainerHigh = colorResource(R.color.permukaan_wadah_tinggi),
        surfaceContainerHighest = colorResource(R.color.permukaan_wadah_tertinggi)
    )

    MaterialTheme(
        colorScheme = skemaTerang,
        typography = Typography,
        content = content
    )
}