package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.repositori.AplikasiTernakku
import com.example.ternakku.view.DetailScreen
import com.example.ternakku.view.FormTambahScreen
import com.example.ternakku.view.FormUbahScreen
import com.example.ternakku.view.KatalogScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen

/** Ke Login dengan seluruh back stack dibersihkan (logout, sesi berakhir, registrasi berhasil). */
private fun NavHostController.keLoginDanBersihkan(kodePesan: String? = null) {
    navigate(DestinasiLogin.buatRoute(kodePesan)) {
        popUpTo(graph.findStartDestination().id) { inclusive = true }
    }
}

/** Ke Katalog dan menghapus Login dari back stack. */
private fun NavHostController.keKatalogDariLogin() {
    navigate(DestinasiKatalog.route) {
        popUpTo(graph.findStartDestination().id) { inclusive = true }
    }
}

@Composable
fun PetaNavigasi(navController: NavHostController = rememberNavController()) {
    val container = (LocalContext.current.applicationContext as AplikasiTernakku).container

    LaunchedEffect(navController, container) {
        container.sesiBerakhir.collect {
            val tujuanSaatIni = navController.currentDestination?.route
            if (tujuanSaatIni != DestinasiLogin.routeDenganArgumen) {
                navController.keLoginDanBersihkan(DestinasiLogin.PESAN_SESI_BERAKHIR)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.routeDenganArgumen
    ) {
        composable(
            route = DestinasiLogin.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiLogin.ARG_PESAN) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            LoginScreen(
                kodePesan = entry.arguments?.getString(DestinasiLogin.ARG_PESAN),
                onNavigasiDaftar = { navController.navigate(DestinasiRegister.route) },
                onBerhasilMasuk = { navController.keKatalogDariLogin() }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                onKembali = { navController.popBackStack() },
                onBerhasilDaftar = {
                    navController.keLoginDanBersihkan(DestinasiLogin.PESAN_REGISTRASI_BERHASIL)
                }
            )
        }

        composable(DestinasiKatalog.route) {
            KatalogScreen(
                onItemClick = { id -> navController.navigate(DestinasiDetail.buatRoute(id)) },
                onTambah = { navController.navigate(DestinasiTambah.route) },
                onKeluar = { navController.keLoginDanBersihkan() }
            )
        }

        composable(
            route = DestinasiDetail.routeDenganArgumen,
            arguments = listOf(navArgument(DestinasiDetail.ARG_ID) { type = NavType.IntType })
        ) { entry ->
            val id = checkNotNull(entry.arguments).getInt(DestinasiDetail.ARG_ID)
            DetailScreen(
                onKembali = { navController.popBackStack() },
                onUbah = { navController.navigate(DestinasiUbah.buatRoute(id)) },
                onSelesaiHapus = { navController.popBackStack() }
            )
        }

        composable(DestinasiTambah.route) {
            FormTambahScreen(
                onKembali = { navController.popBackStack() },
                onBerhasil = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiUbah.routeDenganArgumen,
            arguments = listOf(navArgument(DestinasiUbah.ARG_ID) { type = NavType.IntType })
        ) {
            FormUbahScreen(
                onKembali = { navController.popBackStack() },
                onBerhasil = { navController.popBackStack() }
            )
        }
    }
}