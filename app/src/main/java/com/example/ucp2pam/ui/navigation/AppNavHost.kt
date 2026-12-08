package com.example.ucp2pam.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.ui.screen.DetailHewanScreen
import com.example.ucp2pam.ui.screen.FormHewanScreen
import com.example.ucp2pam.ui.screen.ListHewanScreen
import com.example.ucp2pam.ui.screen.LoginScreen
import com.example.ucp2pam.ui.screen.RegisterScreen
import com.example.ucp2pam.ui.viewmodel.AuthViewModel
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import com.example.ucp2pam.ui.viewmodel.StatusSesi

/**
 * Pengatur grafik navigasi utama aplikasi TernakKU berbasis Jetpack Navigation Compose.
 */
@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val statusSesi by authViewModel.statusSesi.collectAsStateWithLifecycle()
    val statusDaftar by hewanViewModel.statusDaftar.collectAsStateWithLifecycle()
    val statusDetail by hewanViewModel.statusDetail.collectAsStateWithLifecycle()
    val statusForm by hewanViewModel.statusForm.collectAsStateWithLifecycle()

    val pesanSesiBerakhir = statusDaftar.pesanSesiBerakhir
        ?: statusDetail.pesanSesiBerakhir
        ?: statusForm.pesanSesiBerakhir

    LaunchedEffect(pesanSesiBerakhir) {
        if (!pesanSesiBerakhir.isNullOrBlank()) {
            authViewModel.tampilkanPesanSesiBerakhir(pesanSesiBerakhir)
            hewanViewModel.hapusPesanDaftar()
            hewanViewModel.resetStatusDetail()
            hewanViewModel.resetStatusForm()
        }
    }

    if (statusSesi is StatusSesi.Memuat) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val ruteAwal = remember {
        if (statusSesi is StatusSesi.SudahMasuk) Screen.DaftarHewan.route else Screen.Login.route
    }

    LaunchedEffect(statusSesi) {
        val ruteSekarang = navController.currentBackStackEntry?.destination?.route
        when (statusSesi) {
            is StatusSesi.SudahMasuk -> {
                if (ruteSekarang == Screen.Login.route || ruteSekarang == Screen.Register.route) {
                    navController.navigate(Screen.DaftarHewan.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            is StatusSesi.BelumMasuk -> {
                hewanViewModel.bersihkanSemuaData()
                if (ruteSekarang != null &&
                    ruteSekarang != Screen.Login.route &&
                    ruteSekarang != Screen.Register.route
                ) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            StatusSesi.Memuat -> Unit
        }
    }

    val namaPengguna = (statusSesi as? StatusSesi.SudahMasuk)?.namaPengguna ?: "Pengguna"

    NavHost(
        navController = navController,
        startDestination = ruteAwal
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                keHalamanDaftar = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                kembaliKeLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.DaftarHewan.route) {
            ListHewanScreen(
                namaPengguna = namaPengguna,
                hewanViewModel = hewanViewModel,
                keDetailHewan = { hewanId ->
                    navController.navigate(Screen.DetailHewan.buatRute(hewanId))
                },
                keTambahHewan = {
                    navController.navigate(Screen.TambahHewan.route)
                },
                keEditHewan = { hewanId ->
                    navController.navigate(Screen.EditHewan.buatRute(hewanId))
                },
                onKeluar = {
                    authViewModel.logout()
                }
            )
        }

        composable(
            route = Screen.DetailHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onKembali = { navController.popBackStack() },
                keEditHewan = { id ->
                    navController.navigate(Screen.EditHewan.buatRute(id))
                }
            )
        }

        composable(Screen.TambahHewan.route) {
            FormHewanScreen(
                idEdit = null,
                hewanViewModel = hewanViewModel,
                onKembali = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            FormHewanScreen(
                idEdit = hewanId,
                hewanViewModel = hewanViewModel,
                onKembali = { navController.popBackStack() }
            )
        }
    }
}
