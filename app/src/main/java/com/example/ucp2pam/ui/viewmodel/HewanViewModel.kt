package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.PermintaanHewan
import com.example.ucp2pam.data.repository.HasilApi
import com.example.ucp2pam.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * State UI untuk layar daftar katalog & pencarian hewan ternak.
 */
data class StatusDaftarHewan(
    val sedangMemuat: Boolean = false,
    val semuaHewan: List<Hewan> = emptyList(),
    val kataKunciPencarian: String = "",
    val filterStatus: String = "semua",
    val pesanError: String? = null,
    val pesanAksi: String? = null,
    val pesanSesiBerakhir: String? = null
) {
    val daftarTampil: List<Hewan>
        get() = semuaHewan.filter { hewan ->
            val cocokStatus = filterStatus == "semua" ||
                hewan.status.equals(filterStatus, ignoreCase = true)
            val kataKunci = kataKunciPencarian.trim()
            val cocokKataKunci = kataKunci.isEmpty() ||
                hewan.nama.contains(kataKunci, ignoreCase = true) ||
                hewan.jenis.contains(kataKunci, ignoreCase = true)
            cocokStatus && cocokKataKunci
        }
}

/**
 * State UI untuk layar detail hewan ternak.
 */
data class StatusDetailHewan(
    val sedangMemuat: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val hewan: Hewan? = null,
    val pesanError: String? = null,
    val berhasilHapus: Boolean = false,
    val pesanSesiBerakhir: String? = null
)

/**
 * State UI untuk layar tambah dan ubah data hewan ternak.
 */
data class StatusFormHewan(
    val sedangMemuat: Boolean = false,
    val sedangMenyimpan: Boolean = false,
    val hewanAwal: Hewan? = null,
    val pesanError: String? = null,
    val pesanSukses: String? = null,
    val berhasilSimpan: Boolean = false,
    val pesanSesiBerakhir: String? = null
)

/**
 * ViewModel utama untuk operasi CRUDS (Create, Read, Update, Delete, Search) katalog hewan ternak.
 */
class HewanViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    private val _statusDaftar = MutableStateFlow(StatusDaftarHewan())
    val statusDaftar: StateFlow<StatusDaftarHewan> = _statusDaftar.asStateFlow()

    private val _statusDetail = MutableStateFlow(StatusDetailHewan())
    val statusDetail: StateFlow<StatusDetailHewan> = _statusDetail.asStateFlow()

    private val _statusForm = MutableStateFlow(StatusFormHewan())
    val statusForm: StateFlow<StatusFormHewan> = _statusForm.asStateFlow()

    fun muatDaftarHewan() {
        viewModelScope.launch {
            _statusDaftar.update { it.copy(sedangMemuat = true, pesanError = null) }
            when (val hasil = repository.ambilSemuaHewan()) {
                is HasilApi.Berhasil -> {
                    _statusDaftar.update {
                        it.copy(
                            sedangMemuat = false,
                            semuaHewan = hasil.data,
                            pesanError = null
                        )
                    }
                }
                is HasilApi.Gagal -> {
                    _statusDaftar.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = hasil.pesan,
                            pesanSesiBerakhir = if (hasil.sesiBerakhir) hasil.pesan else null
                        )
                    }
                }
            }
        }
    }

    fun ubahKataKunciPencarian(kataKunci: String) {
        _statusDaftar.update { it.copy(kataKunciPencarian = kataKunci) }
    }

    fun ubahFilterStatus(status: String) {
        _statusDaftar.update { it.copy(filterStatus = status) }
    }

    fun muatDetailHewan(id: Int) {
        viewModelScope.launch {
            _statusDetail.update {
                StatusDetailHewan(sedangMemuat = true)
            }
            when (val hasil = repository.ambilDetailHewan(id)) {
                is HasilApi.Berhasil -> {
                    _statusDetail.update {
                        it.copy(sedangMemuat = false, hewan = hasil.data)
                    }
                }
                is HasilApi.Gagal -> {
                    _statusDetail.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = hasil.pesan,
                            pesanSesiBerakhir = if (hasil.sesiBerakhir) hasil.pesan else null
                        )
                    }
                }
            }
        }
    }

    fun siapkanFormTambah() {
        _statusForm.value = StatusFormHewan()
    }

    fun muatHewanUntukEdit(id: Int) {
        viewModelScope.launch {
            _statusForm.value = StatusFormHewan(sedangMemuat = true)
            when (val hasil = repository.ambilDetailHewan(id)) {
                is HasilApi.Berhasil -> {
                    _statusForm.update {
                        it.copy(sedangMemuat = false, hewanAwal = hasil.data)
                    }
                }
                is HasilApi.Gagal -> {
                    _statusForm.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanError = hasil.pesan,
                            pesanSesiBerakhir = if (hasil.sesiBerakhir) hasil.pesan else null
                        )
                    }
                }
            }
        }
    }

    fun simpanHewan(
        idEdit: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaTeks: String,
        status: String
    ) {
        val namaBersih = nama.trim()
        val jenisBersih = jenis.trim()
        val tanggalBersih = tanggalLahir.trim()
        val hargaAngka = hargaTeks.trim().toIntOrNull()

        val errorValidasi = when {
            namaBersih.isEmpty() -> "Nama hewan wajib diisi"
            jenisBersih.isEmpty() -> "Jenis hewan wajib diisi"
            hargaAngka == null || hargaAngka <= 0 -> "Harga harus berupa angka lebih dari 0"
            tanggalBersih.isNotEmpty() && !validasiTanggal(tanggalBersih) ->
                "Format tanggal lahir harus YYYY-MM-DD (contoh: 2024-01-15)"
            status !in listOf("tersedia", "terjual") -> "Status hewan tidak valid"
            else -> null
        }

        if (errorValidasi != null) {
            _statusForm.update { it.copy(pesanError = errorValidasi) }
            return
        }

        val permintaan = PermintaanHewan(
            nama = namaBersih,
            jenis = jenisBersih,
            tanggalLahir = tanggalBersih.ifEmpty { null },
            harga = hargaAngka!!,
            status = status
        )

        viewModelScope.launch {
            _statusForm.update {
                it.copy(
                    sedangMenyimpan = true,
                    pesanError = null,
                    berhasilSimpan = false
                )
            }

            val hasil = if (idEdit == null) {
                repository.tambahHewan(permintaan)
            } else {
                repository.ubahHewan(idEdit, permintaan)
            }

            when (hasil) {
                is HasilApi.Berhasil -> {
                    val pesanSukses = if (idEdit == null) {
                        "Data hewan berhasil ditambahkan"
                    } else {
                        "Data hewan berhasil diperbarui"
                    }
                    _statusForm.update {
                        it.copy(
                            sedangMenyimpan = false,
                            pesanSukses = pesanSukses,
                            berhasilSimpan = true
                        )
                    }
                    if (idEdit != null && _statusDetail.value.hewan?.id == idEdit) {
                        _statusDetail.update { it.copy(hewan = hasil.data) }
                    }
                    _statusDaftar.update { it.copy(pesanAksi = pesanSukses) }
                    muatDaftarHewan()
                }
                is HasilApi.Gagal -> {
                    _statusForm.update {
                        it.copy(
                            sedangMenyimpan = false,
                            pesanError = hasil.pesan,
                            pesanSesiBerakhir = if (hasil.sesiBerakhir) hasil.pesan else null
                        )
                    }
                }
            }
        }
    }

    fun hapusHewan(id: Int, dariHalamanDetail: Boolean = false) {
        viewModelScope.launch {
            if (dariHalamanDetail) {
                _statusDetail.update { it.copy(sedangMenghapus = true, pesanError = null) }
            } else {
                _statusDaftar.update { it.copy(sedangMemuat = true, pesanError = null) }
            }

            when (val hasil = repository.hapusHewan(id)) {
                is HasilApi.Berhasil -> {
                    _statusDaftar.update {
                        it.copy(
                            sedangMemuat = false,
                            semuaHewan = it.semuaHewan.filterNot { item -> item.id == id },
                            pesanAksi = hasil.pesan
                        )
                    }
                    if (dariHalamanDetail) {
                        _statusDetail.update {
                            it.copy(sedangMenghapus = false, berhasilHapus = true)
                        }
                    }
                }
                is HasilApi.Gagal -> {
                    if (dariHalamanDetail) {
                        _statusDetail.update {
                            it.copy(
                                sedangMenghapus = false,
                                pesanError = hasil.pesan,
                                pesanSesiBerakhir = if (hasil.sesiBerakhir) hasil.pesan else null
                            )
                        }
                    } else {
                        _statusDaftar.update {
                            it.copy(
                                sedangMemuat = false,
                                pesanError = hasil.pesan,
                                pesanSesiBerakhir = if (hasil.sesiBerakhir) hasil.pesan else null
                            )
                        }
                    }
                }
            }
        }
    }

    fun hapusPesanDaftar() {
        _statusDaftar.update {
            it.copy(pesanAksi = null, pesanError = null, pesanSesiBerakhir = null)
        }
    }

    fun resetStatusDetail() {
        _statusDetail.value = StatusDetailHewan()
    }

    fun resetStatusForm() {
        _statusForm.value = StatusFormHewan()
    }

    fun bersihkanSemuaData() {
        _statusDaftar.value = StatusDaftarHewan()
        _statusDetail.value = StatusDetailHewan()
        _statusForm.value = StatusFormHewan()
    }

    private fun validasiTanggal(tanggal: String): Boolean {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tanggal)) return false
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.isLenient = false
            sdf.parse(tanggal) != null
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        fun buatFactory(repository: TernakRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanViewModel(repository) as T
                }
            }
        }
    }
}
