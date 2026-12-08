package com.example.ucp2pam.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam.ui.viewmodel.AuthViewModel

/**
 * Layar masuk pengguna menggunakan email dan kata sandi untuk memperoleh token JWT.
 */
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    keHalamanDaftar: () -> Unit
) {
    val statusUi by authViewModel.statusUi.collectAsStateWithLifecycle()
    val fokusManager = LocalFocusManager.current

    var email by remember { mutableStateOf("") }
    var kataSandi by remember { mutableStateOf("") }
    var tampilkanSandi by remember { mutableStateOf(false) }

    LaunchedEffect(statusUi.loginBerhasil) {
        if (statusUi.loginBerhasil) {
            authViewModel.resetPesan()
        }
    }

    Scaffold { paddingDalam ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingDalam)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = "Logo TernakKU",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Masuk untuk mengelola katalog hewan ternak",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (statusUi.pesanError != null) {
                KartuPesanError(pesan = statusUi.pesanError!!)
                Spacer(modifier = Modifier.height(12.dp))
            }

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

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = kataSandi,
                onValueChange = {
                    kataSandi = it
                    if (statusUi.pesanError != null) authViewModel.resetPesan()
                },
                label = { Text("Kata Sandi") },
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
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        fokusManager.clearFocus()
                        authViewModel.login(email, kataSandi)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    fokusManager.clearFocus()
                    authViewModel.login(email, kataSandi)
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
                    Text("Masuk")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    authViewModel.resetPesan()
                    keHalamanDaftar()
                },
                enabled = !statusUi.sedangMemuat
            ) {
                Text("Belum punya akun? Daftar di sini")
            }
        }
    }
}

@Composable
internal fun KartuPesanError(pesan: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = pesan,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}
