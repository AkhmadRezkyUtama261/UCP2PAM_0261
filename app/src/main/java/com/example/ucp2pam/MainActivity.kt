package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.network.RetrofitClient
import com.example.ucp2pam.data.repository.TernakRepository
import com.example.ucp2pam.ui.navigation.AppNavHost
import com.example.ucp2pam.ui.theme.UCP2PAMTheme
import com.example.ucp2pam.ui.viewmodel.AuthViewModel
import com.example.ucp2pam.ui.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val layananApi = RetrofitClient.ambilLayanan(tokenManager)
        val repository = TernakRepository(layananApi, tokenManager)

        setContent {
            UCP2PAMTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.buatFactory(repository, tokenManager)
                )
                val hewanViewModel: HewanViewModel = viewModel(
                    factory = HewanViewModel.buatFactory(repository)
                )
                AppNavHost(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}
