package com.example.ucp2pam.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.repository.HasilApi
import com.example.ucp2pam.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Status sesi autentikasi pengguna di aplikasi.
 */
sealed class StatusSesi {
    data object Memuat : StatusSesi()
    data object BelumMasuk : StatusSesi()
    data class SudahMasuk(val namaPengguna: String) : StatusSesi()
}

/**
 * State UI untuk layar Login dan Register.
 */
data class StatusUiAuth(
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val pesanSukses: String? = null,
    val loginBerhasil: Boolean = false,
    val registerBerhasil: Boolean = false
)

/**
 * ViewModel yang mengelola proses login, registrasi, logout, dan pemantauan sesi JWT.
 */
class AuthViewModel(
    private val repository: TernakRepository,
    tokenManager: TokenManager
) : ViewModel() {

    private val _statusUi = MutableStateFlow(StatusUiAuth())
    val statusUi: StateFlow<StatusUiAuth> = _statusUi.asStateFlow()

    val statusSesi: StateFlow<StatusSesi> = combine(
        tokenManager.alurToken,
        tokenManager.alurNamaPengguna
    ) { token, namaPengguna ->
        if (!token.isNullOrBlank()) {
            StatusSesi.SudahMasuk(namaPengguna ?: "Pengguna")
        } else {
            StatusSesi.BelumMasuk
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatusSesi.Memuat
    )

    fun login(email: String, password: String) {
        val emailBersih = email.trim()
        val errorValidasi = when {
            emailBersih.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(emailBersih).matches() -> "Format email tidak valid"
            password.isEmpty() -> "Kata sandi wajib diisi"
            else -> null
        }

        if (errorValidasi != null) {
            _statusUi.update { it.copy(pesanError = errorValidasi, pesanSukses = null) }
            return
        }

        viewModelScope.launch {
            _statusUi.update {
                it.copy(
                    sedangMemuat = true,
                    pesanError = null,
                    pesanSukses = null,
                    loginBerhasil = false
                )
            }

            when (val hasil = repository.login(emailBersih, password)) {
                is HasilApi.Berhasil -> {
                    _statusUi.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanSukses = hasil.pesan,
                            loginBerhasil = true
                        )
                    }
                }
                is HasilApi.Gagal -> {
                    _statusUi.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = hasil.pesan
                        )
                    }
                }
            }
        }
    }

    fun register(
        username: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    ) {
        val usernameBersih = username.trim()
        val emailBersih = email.trim()

        val errorValidasi = when {
            usernameBersih.isEmpty() -> "Nama pengguna wajib diisi"
            usernameBersih.length < 3 -> "Nama pengguna minimal 3 karakter"
            usernameBersih.contains(Regex("\\s")) -> "Nama pengguna tidak boleh mengandung spasi"
            emailBersih.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(emailBersih).matches() -> "Format email tidak valid"
            password.length < 8 -> "Kata sandi minimal 8 karakter"
            password != konfirmasiPassword -> "Konfirmasi kata sandi tidak cocok"
            else -> null
        }

        if (errorValidasi != null) {
            _statusUi.update { it.copy(pesanError = errorValidasi, pesanSukses = null) }
            return
        }

        viewModelScope.launch {
            _statusUi.update {
                it.copy(
                    sedangMemuat = true,
                    pesanError = null,
                    pesanSukses = null,
                    registerBerhasil = false
                )
            }

            when (val hasil = repository.register(usernameBersih, emailBersih, password)) {
                is HasilApi.Berhasil -> {
                    _statusUi.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanSukses = "Registrasi berhasil! Silakan masuk dengan akun Anda.",
                            registerBerhasil = true
                        )
                    }
                }
                is HasilApi.Gagal -> {
                    _statusUi.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = hasil.pesan
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _statusUi.value = StatusUiAuth()
        }
    }

    fun tampilkanPesanSesiBerakhir(pesan: String) {
        _statusUi.update {
            it.copy(
                sedangMemuat = false,
                pesanError = pesan,
                loginBerhasil = false
            )
        }
    }

    fun resetPesan() {
        _statusUi.update {
            it.copy(
                pesanError = null,
                pesanSukses = null,
                loginBerhasil = false,
                registerBerhasil = false
            )
        }
    }

    companion object {
        fun buatFactory(
            repository: TernakRepository,
            tokenManager: TokenManager
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(repository, tokenManager) as T
                }
            }
        }
    }
}
