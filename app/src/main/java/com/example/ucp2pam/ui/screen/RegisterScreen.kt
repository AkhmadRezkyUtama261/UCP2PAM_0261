package com.example.ucp2pam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam.ui.viewmodel.AuthViewModel

/**
 * Layar pendaftaran akun pengguna baru.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    kembaliKeLogin: () -> Unit
) {
    val statusUi by authViewModel.statusUi.collectAsStateWithLifecycle()
    val fokusManager = LocalFocusManager.current

    var namaPengguna by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var kataSandi by remember { mutableStateOf("") }
    var konfirmasiSandi by remember { mutableStateOf("") }
    var tampilkanSandi by remember { mutableStateOf(false) }

    if (statusUi.registerBerhasil) {
        AlertDialog(
            onDismissRequest = {
                authViewModel.resetPesan()
                kembaliKeLogin()
            },
            title = { Text("Registrasi Berhasil") },
            text = {
                Text(statusUi.pesanSukses ?: "Akun berhasil dibuat. Silakan masuk dengan akun Anda.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        authViewModel.resetPesan()
                        kembaliKeLogin()
                    }
                ) {
                    Text("Ke Halaman Masuk")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Akun") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            authViewModel.resetPesan()
                            kembaliKeLogin()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { paddingDalam ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingDalam)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Buat akun baru untuk mengakses aplikasi manajemen peternakan TernakKU.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (statusUi.pesanError != null) {
                KartuPesanError(pesan = statusUi.pesanError!!)
            }

            OutlinedTextField(
                value = namaPengguna,
                onValueChange = {
                    namaPengguna = it
                    if (statusUi.pesanError != null) authViewModel.resetPesan()
                },
                label = { Text("Nama Pengguna") },
                supportingText = { Text("Minimal 3 karakter dan tanpa spasi") },
                singleLine = true,
                enabled = !statusUi.sedangMemuat,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    if (statusUi.pesanError != null) authViewModel.resetPesan()
                },
                label = { Text("Email") },
                placeholder = { Text("contoh@email.com") },
                singleLine = true,
                enabled = !statusUi.sedangMemuat,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = kataSandi,
                onValueChange = {
                    kataSandi = it
                    if (statusUi.pesanError != null) authViewModel.resetPesan()
                },
                label = { Text("Kata Sandi") },
                supportingText = { Text("Minimal 8 karakter") },
                singleLine = true,
                enabled = !statusUi.sedangMemuat,
                visualTransformation = if (tampilkanSandi) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { tampilkanSandi = !tampilkanSandi }) {
                        Icon(
                            imageVector = if (tampilkanSandi) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = "Ubah tampilan kata sandi"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = konfirmasiSandi,
                onValueChange = {
                    konfirmasiSandi = it
                    if (statusUi.pesanError != null) authViewModel.resetPesan()
                },
                label = { Text("Konfirmasi Kata Sandi") },
                singleLine = true,
                enabled = !statusUi.sedangMemuat,
                visualTransformation = if (tampilkanSandi) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        fokusManager.clearFocus()
                        authViewModel.register(namaPengguna, email, kataSandi, konfirmasiSandi)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    fokusManager.clearFocus()
                    authViewModel.register(namaPengguna, email, kataSandi, konfirmasiSandi)
                },
                enabled = !statusUi.sedangMemuat,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (statusUi.sedangMemuat) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Daftar")
                }
            }

            TextButton(
                onClick = {
                    authViewModel.resetPesan()
                    kembaliKeLogin()
                },
                enabled = !statusUi.sedangMemuat,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sudah punya akun? Masuk")
            }
        }
    }
}
