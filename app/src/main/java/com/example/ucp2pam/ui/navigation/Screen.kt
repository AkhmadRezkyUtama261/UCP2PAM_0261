package com.example.ucp2pam.ui.navigation

/**
 * Daftar rute navigasi layar aplikasi TernakKU untuk Navigation Compose.
 */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object DaftarHewan : Screen("daftar_hewan")
    data object DetailHewan : Screen("detail_hewan/{hewanId}") {
        fun buatRute(hewanId: Int): String = "detail_hewan/$hewanId"
    }
    data object TambahHewan : Screen("tambah_hewan")
    data object EditHewan : Screen("edit_hewan/{hewanId}") {
        fun buatRute(hewanId: Int): String = "edit_hewan/$hewanId"
    }
}
