package com.example.ucp2pam

import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.ui.screen.formatRupiah
import com.example.ucp2pam.ui.viewmodel.StatusDaftarHewan
import org.junit.Assert.assertEquals
import org.junit.Test

class HewanFilterTest {

    private val contohHewan = listOf(
        Hewan(id = 1, nama = "Sapi Limosin", jenis = "Sapi", tanggalLahir = "2024-01-15", harga = 25000000, status = "tersedia"),
        Hewan(id = 2, nama = "Kambing Etawa", jenis = "Kambing", tanggalLahir = "2024-03-10", harga = 4500000, status = "terjual"),
        Hewan(id = 3, nama = "Sapi Brahman", jenis = "Sapi", tanggalLahir = null, harga = 22000000, status = "tersedia")
    )

    @Test
    fun pencarian_berdasarkan_nama_dan_jenis_berhasil() {
        val statusCariNama = StatusDaftarHewan(
            semuaHewan = contohHewan,
            kataKunciPencarian = "etawa"
        )
        assertEquals(listOf(2), statusCariNama.daftarTampil.map { it.id })

        val statusCariJenis = StatusDaftarHewan(
            semuaHewan = contohHewan,
            kataKunciPencarian = "sapi"
        )
        assertEquals(listOf(1, 3), statusCariJenis.daftarTampil.map { it.id })
    }

    @Test
    fun filter_status_dan_pencarian_berfungsi_bersamaan() {
        val statusFilter = StatusDaftarHewan(
            semuaHewan = contohHewan,
            kataKunciPencarian = "sapi",
            filterStatus = "tersedia"
        )
        assertEquals(listOf(1, 3), statusFilter.daftarTampil.map { it.id })

        val statusTerjual = StatusDaftarHewan(
            semuaHewan = contohHewan,
            filterStatus = "terjual"
        )
        assertEquals(listOf(2), statusTerjual.daftarTampil.map { it.id })
    }

    @Test
    fun format_rupiah_menghasilkan_pemisah_ribuan() {
        assertEquals("Rp 25.000.000", formatRupiah(25000000))
    }
}
