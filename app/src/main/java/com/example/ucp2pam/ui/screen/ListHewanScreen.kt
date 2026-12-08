package com.example.ucp2pam.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import java.text.NumberFormat
import java.util.Locale

/**
 * Layar utama katalog hewan ternak dengan fitur pencarian, filter status, dan akses CRUD.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListHewanScreen(
    namaPengguna: String,
    hewanViewModel: HewanViewModel,
    keDetailHewan: (Int) -> Unit,
    keTambahHewan: () -> Unit,
    keEditHewan: (Int) -> Unit,
    onKeluar: () -> Unit
) {
    val statusDaftar by hewanViewModel.statusDaftar.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var hewanAkanDihapus by remember { mutableStateOf<Hewan?>(null) }
    var tampilkanDialogKeluar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        hewanViewModel.muatDaftarHewan()
    }

    LaunchedEffect(statusDaftar.pesanAksi) {
        val pesan = statusDaftar.pesanAksi
        if (!pesan.isNullOrBlank()) {
            snackbarHostState.showSnackbar(pesan)
            hewanViewModel.hapusPesanDaftar()
        }
    }

    if (tampilkanDialogKeluar) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogKeluar = false },
            title = { Text("Keluar dari Akun") },
            text = { Text("Apakah Anda yakin ingin keluar dari aplikasi TernakKU?") },
            confirmButton = {
                Button(
                    onClick = {
                        tampilkanDialogKeluar = false
                        onKeluar()
                    }
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogKeluar = false }) {
                    Text("Batal")
                }
            }
        )
    }

    hewanAkanDihapus?.let { hewan ->
        DialogKonfirmasiHapus(
            namaHewan = hewan.nama,
            onTutup = { hewanAkanDihapus = null },
            onKonfirmasiHapus = {
                hewanViewModel.hapusHewan(hewan.id, dariHalamanDetail = false)
                hewanAkanDihapus = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Katalog TernakKU",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Halo, $namaPengguna",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { hewanViewModel.muatDaftarHewan() },
                        enabled = !statusDaftar.sedangMemuat
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat ulang data"
                        )
                    }
                    IconButton(onClick = { tampilkanDialogKeluar = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Keluar"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = keTambahHewan,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah hewan"
                )
            }
        }
    ) { paddingDalam ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingDalam)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = statusDaftar.kataKunciPencarian,
                onValueChange = { hewanViewModel.ubahKataKunciPencarian(it) },
                placeholder = { Text("Cari nama atau jenis hewan...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari"
                    )
                },
                trailingIcon = {
                    if (statusDaftar.kataKunciPencarian.isNotEmpty()) {
                        IconButton(onClick = { hewanViewModel.ubahKataKunciPencarian("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Bersihkan pencarian"
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val pilihanFilter = listOf(
                    "semua" to "Semua",
                    "tersedia" to "Tersedia",
                    "terjual" to "Terjual"
                )
                pilihanFilter.forEach { (nilai, label) ->
                    FilterChip(
                        selected = statusDaftar.filterStatus == nilai,
                        onClick = { hewanViewModel.ubahFilterStatus(nilai) },
                        label = { Text(label) }
                    )
                }
            }

            if (statusDaftar.semuaHewan.isNotEmpty()) {
                Text(
                    text = "Menampilkan ${statusDaftar.daftarTampil.size} dari ${statusDaftar.semuaHewan.size} hewan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            when {
                statusDaftar.sedangMemuat && statusDaftar.semuaHewan.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Memuat data hewan ternak...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                statusDaftar.pesanError != null && statusDaftar.semuaHewan.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            KartuPesanError(pesan = statusDaftar.pesanError!!)
                            Button(onClick = { hewanViewModel.muatDaftarHewan() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                statusDaftar.daftarTampil.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = if (statusDaftar.semuaHewan.isEmpty()) {
                                    "Belum ada data hewan ternak"
                                } else {
                                    "Data hewan tidak ditemukan"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (statusDaftar.semuaHewan.isEmpty()) {
                                    "Tekan tombol + untuk menambah data baru"
                                } else {
                                    "Ubah kata kunci pencarian atau filter status"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = statusDaftar.daftarTampil,
                            key = { it.id }
                        ) { hewan ->
                            KartuHewan(
                                hewan = hewan,
                                onKlikDetail = { keDetailHewan(hewan.id) },
                                onKlikUbah = { keEditHewan(hewan.id) },
                                onKlikHapus = { hewanAkanDihapus = hewan }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuHewan(
    hewan: Hewan,
    onKlikDetail: () -> Unit,
    onKlikUbah: () -> Unit,
    onKlikHapus: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlikDetail)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BadgeStatusHewan(status = hewan.status)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Jenis: ${hewan.jenis}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!hewan.tanggalLahir.isNullOrBlank()) {
                Text(
                    text = "Tanggal Lahir: ${hewan.tanggalLahir}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row {
                    IconButton(onClick = onKlikUbah) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Ubah data hewan",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onKlikHapus) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus data hewan",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BadgeStatusHewan(status: String) {
    val tersedia = status.equals("tersedia", ignoreCase = true)
    val warnaLatar = if (tersedia) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val warnaTeks = if (tersedia) Color(0xFF2E7D32) else Color(0xFFC62828)
    val label = if (tersedia) "Tersedia" else "Terjual"

    Surface(
        color = warnaLatar,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            color = warnaTeks,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
internal fun DialogKonfirmasiHapus(
    namaHewan: String,
    onTutup: () -> Unit,
    onKonfirmasiHapus: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("Hapus Data Hewan") },
        text = { Text("Apakah Anda yakin ingin menghapus \"$namaHewan\"? Tindakan ini tidak dapat dibatalkan.") },
        confirmButton = {
            Button(
                onClick = onKonfirmasiHapus,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Hapus")
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup) {
                Text("Batal")
            }
        }
    )
}

internal fun formatRupiah(nominal: Int): String {
    val pemformat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${pemformat.format(nominal)}"
}
