package com.example.ucp2pam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam.ui.viewmodel.HewanViewModel

/**
 * Layar detail hewan ternak yang memuat data berdasarkan ID dari endpoint GET /api/v1/hewan/{id}.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onKembali: () -> Unit,
    keEditHewan: (Int) -> Unit
) {
    val statusDetail by hewanViewModel.statusDetail.collectAsStateWithLifecycle()
    var tampilkanDialogHapus by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        hewanViewModel.muatDetailHewan(hewanId)
    }

    LaunchedEffect(statusDetail.berhasilHapus) {
        if (statusDetail.berhasilHapus) {
            hewanViewModel.resetStatusDetail()
            onKembali()
        }
    }

    if (tampilkanDialogHapus && statusDetail.hewan != null) {
        DialogKonfirmasiHapus(
            namaHewan = statusDetail.hewan!!.nama,
            onTutup = { tampilkanDialogHapus = false },
            onKonfirmasiHapus = {
                tampilkanDialogHapus = false
                hewanViewModel.hapusHewan(hewanId, dariHalamanDetail = true)
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { paddingDalam ->
        when {
            statusDetail.sedangMemuat -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingDalam),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            statusDetail.pesanError != null && statusDetail.hewan == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingDalam)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    KartuPesanError(pesan = statusDetail.pesanError!!)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { hewanViewModel.muatDetailHewan(hewanId) }) {
                        Text("Muat Ulang")
                    }
                }
            }

            statusDetail.hewan != null -> {
                val hewan = statusDetail.hewan!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingDalam)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (statusDetail.pesanError != null) {
                        KartuPesanError(pesan = statusDetail.pesanError!!)
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BadgeStatusHewan(status = hewan.status)
                            }

                            HorizontalDivider()

                            BarisDetail(label = "ID Hewan", nilai = "#${hewan.id}")
                            BarisDetail(label = "Jenis Hewan", nilai = hewan.jenis)
                            BarisDetail(label = "Harga", nilai = formatRupiah(hewan.harga))
                            BarisDetail(
                                label = "Tanggal Lahir",
                                nilai = hewan.tanggalLahir?.takeIf { it.isNotBlank() } ?: "-"
                            )
                            BarisDetail(
                                label = "Status",
                                nilai = if (hewan.status.equals("tersedia", ignoreCase = true)) {
                                    "Tersedia"
                                } else {
                                    "Terjual"
                                }
                            )
                            BarisDetail(
                                label = "Dibuat Pada",
                                nilai = hewan.dibuatPada?.take(10) ?: "-"
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { keEditHewan(hewan.id) },
                            enabled = !statusDetail.sedangMenghapus,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ubah Data")
                        }

                        Button(
                            onClick = { tampilkanDialogHapus = true },
                            enabled = !statusDetail.sedangMenghapus,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            if (statusDetail.sedangMenghapus) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onError
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hapus")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisDetail(label: String, nilai: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
