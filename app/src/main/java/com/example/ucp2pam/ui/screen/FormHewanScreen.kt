package com.example.ucp2pam.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Layar formulir untuk menambah data hewan baru (idEdit = null) atau mengubah data yang ada.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    idEdit: Int?,
    hewanViewModel: HewanViewModel,
    onKembali: () -> Unit
) {
    val statusForm by hewanViewModel.statusForm.collectAsStateWithLifecycle()
    val modeUbah = idEdit != null

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var tampilkanKalender by remember { mutableStateOf(false) }
    var sudahIsiAwal by remember(idEdit) { mutableStateOf(false) }

    LaunchedEffect(idEdit) {
        if (idEdit != null) {
            hewanViewModel.muatHewanUntukEdit(idEdit)
        } else {
            hewanViewModel.siapkanFormTambah()
        }
    }

    LaunchedEffect(statusForm.hewanAwal) {
        val hewan = statusForm.hewanAwal
        if (modeUbah && hewan != null && !sudahIsiAwal) {
            nama = hewan.nama
            jenis = hewan.jenis
            tanggalLahir = hewan.tanggalLahir ?: ""
            harga = hewan.harga.toString()
            status = hewan.status
            sudahIsiAwal = true
        }
    }

    LaunchedEffect(statusForm.berhasilSimpan) {
        if (statusForm.berhasilSimpan) {
            hewanViewModel.resetStatusForm()
            onKembali()
        }
    }

    if (tampilkanKalender) {
        val stateTanggal = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        stateTanggal.selectedDateMillis?.let { milis ->
                            val pemformat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalLahir = pemformat.format(Date(milis))
                        }
                        tampilkanKalender = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = stateTanggal)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (modeUbah) "Ubah Data Hewan" else "Tambah Data Hewan")
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            hewanViewModel.resetStatusForm()
                            onKembali()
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
        if (statusForm.sedangMemuat) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingDalam),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingDalam)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (statusForm.pesanError != null) {
                    KartuPesanError(pesan = statusForm.pesanError!!)
                }

                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Hewan") },
                    placeholder = { Text("Contoh: Sapi Limosin") },
                    singleLine = true,
                    enabled = !statusForm.sedangMenyimpan,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis Hewan") },
                    placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                    singleLine = true,
                    enabled = !statusForm.sedangMenyimpan,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Sapi", "Kambing", "Domba", "Ayam").forEach { pilihan ->
                        FilterChip(
                            selected = jenis.equals(pilihan, ignoreCase = true),
                            onClick = { jenis = pilihan },
                            label = { Text(pilihan) }
                        )
                    }
                }

                OutlinedTextField(
                    value = harga,
                    onValueChange = { input ->
                        harga = input.filter { it.isDigit() }
                    },
                    label = { Text("Harga (Rp)") },
                    placeholder = { Text("Contoh: 15000000") },
                    singleLine = true,
                    enabled = !statusForm.sedangMenyimpan,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = { tanggalLahir = it },
                    label = { Text("Tanggal Lahir (Opsional)") },
                    placeholder = { Text("YYYY-MM-DD (contoh: 2024-05-12)") },
                    singleLine = true,
                    enabled = !statusForm.sedangMenyimpan,
                    trailingIcon = {
                        Row {
                            if (tanggalLahir.isNotEmpty()) {
                                IconButton(onClick = { tanggalLahir = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Hapus tanggal"
                                    )
                                }
                            }
                            IconButton(onClick = { tampilkanKalender = true }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Pilih tanggal"
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Status Hewan",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("tersedia" to "Tersedia", "terjual" to "Terjual").forEach { (nilai, label) ->
                        FilterChip(
                            selected = status == nilai,
                            onClick = { status = nilai },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        hewanViewModel.simpanHewan(
                            idEdit = idEdit,
                            nama = nama,
                            jenis = jenis,
                            tanggalLahir = tanggalLahir,
                            hargaTeks = harga,
                            status = status
                        )
                    },
                    enabled = !statusForm.sedangMenyimpan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (statusForm.sedangMenyimpan) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(if (modeUbah) "Perbarui Data" else "Simpan Data")
                    }
                }
            }
        }
    }
}
