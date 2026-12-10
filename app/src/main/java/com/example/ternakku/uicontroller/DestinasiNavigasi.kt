package com.example.ternakku.uicontroller

interface DestinasiNavigasi {
    val route: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    const val ARG_PESAN = "pesan"
    const val PESAN_REGISTRASI_BERHASIL = "registrasi_berhasil"
    const val PESAN_SESI_BERAKHIR = "sesi_berakhir"
    val routeDenganArgumen = "$route?$ARG_PESAN={$ARG_PESAN}"

    fun buatRoute(kodePesan: String? = null): String =
        if (kodePesan == null) route else "$route?$ARG_PESAN=$kodePesan"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
}

object DestinasiKatalog : DestinasiNavigasi {
    override val route = "katalog"
}

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    const val ARG_ID = "id"
    val routeDenganArgumen = "$route/{$ARG_ID}"

    fun buatRoute(id: Int): String = "$route/$id"
}

object DestinasiTambah : DestinasiNavigasi {
    override val route = "tambah"
}

object DestinasiUbah : DestinasiNavigasi {
    override val route = "ubah"
    const val ARG_ID = "id"
    val routeDenganArgumen = "$route/{$ARG_ID}"

    fun buatRoute(id: Int): String = "$route/$id"
}