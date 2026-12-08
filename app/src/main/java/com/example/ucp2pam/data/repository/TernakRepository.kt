package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.DataPengguna
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.PermintaanHewan
import com.example.ucp2pam.data.model.PermintaanLogin
import com.example.ucp2pam.data.model.PermintaanRegister
import com.example.ucp2pam.data.model.ResponError
import com.example.ucp2pam.data.model.ResponLogin
import com.example.ucp2pam.data.network.ApiService
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException

/**
 * Pembungkus hasil operasi API agar ViewModel dapat menangani sukses, error, dan sesi berakhir secara konsisten.
 */
sealed class HasilApi<out T> {
    data class Berhasil<T>(val data: T, val pesan: String = "") : HasilApi<T>()
    data class Gagal(val pesan: String, val sesiBerakhir: Boolean = false) : HasilApi<Nothing>()
}

/**
 * Repository utama yang mengelola autentikasi pengguna dan operasi CRUDS katalog hewan ternak.
 */
class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()

    suspend fun register(username: String, email: String, password: String): HasilApi<DataPengguna> {
        return jalankanPermintaan {
            val respon = apiService.register(PermintaanRegister(username, email, password))
            prosesRespon(respon, butuhAuth = false) { body ->
                val pengguna = body.data ?: throw IllegalStateException("Data akun tidak diterima dari server")
                HasilApi.Berhasil(pengguna, body.message)
            }
        }
    }

    suspend fun login(email: String, password: String): HasilApi<ResponLogin> {
        return jalankanPermintaan {
            val respon = apiService.login(PermintaanLogin(email, password))
            prosesRespon(respon, butuhAuth = false) { body ->
                val token = body.token
                val pengguna = body.user
                if (token.isNullOrBlank() || pengguna == null) {
                    HasilApi.Gagal("Token autentikasi tidak diterima dari server")
                } else {
                    tokenManager.simpanSesi(
                        token = token,
                        idPengguna = pengguna.id,
                        namaPengguna = pengguna.username
                    )
                    HasilApi.Berhasil(body, body.message)
                }
            }
        }
    }

    suspend fun logout() {
        tokenManager.hapusSesi()
    }

    suspend fun ambilSemuaHewan(): HasilApi<List<Hewan>> {
        return jalankanPermintaan {
            val respon = apiService.ambilSemuaHewan()
            prosesRespon(respon, butuhAuth = true) { body ->
                HasilApi.Berhasil(body.data.orEmpty(), body.message)
            }
        }
    }

    suspend fun ambilDetailHewan(id: Int): HasilApi<Hewan> {
        return jalankanPermintaan {
            val respon = apiService.ambilDetailHewan(id)
            prosesRespon(respon, butuhAuth = true) { body ->
                val hewan = body.data ?: return@prosesRespon HasilApi.Gagal("Data hewan tidak ditemukan")
                HasilApi.Berhasil(hewan, body.message)
            }
        }
    }

    suspend fun tambahHewan(permintaan: PermintaanHewan): HasilApi<Hewan> {
        return jalankanPermintaan {
            val respon = apiService.tambahHewan(permintaan)
            prosesRespon(respon, butuhAuth = true) { body ->
                val hewan = body.data ?: return@prosesRespon HasilApi.Gagal("Data hewan gagal disimpan")
                HasilApi.Berhasil(hewan, body.message)
            }
        }
    }

    suspend fun ubahHewan(id: Int, permintaan: PermintaanHewan): HasilApi<Hewan> {
        return jalankanPermintaan {
            val respon = apiService.ubahHewan(id, permintaan)
            prosesRespon(respon, butuhAuth = true) { body ->
                val hewan = body.data ?: return@prosesRespon HasilApi.Gagal("Data hewan gagal diperbarui")
                HasilApi.Berhasil(hewan, body.message)
            }
        }
    }

    suspend fun hapusHewan(id: Int): HasilApi<String> {
        return jalankanPermintaan {
            val respon = apiService.hapusHewan(id)
            prosesRespon(respon, butuhAuth = true) { body ->
                HasilApi.Berhasil(body.message, body.message)
            }
        }
    }

    private suspend inline fun <T> jalankanPermintaan(
        blok: suspend () -> HasilApi<T>
    ): HasilApi<T> {
        return try {
            blok()
        } catch (e: ConnectException) {
            HasilApi.Gagal("Tidak dapat terhubung ke server. Pastikan backend dan MySQL sudah aktif.")
        } catch (e: SocketTimeoutException) {
            HasilApi.Gagal("Koneksi ke server melebihi batas waktu. Coba lagi.")
        } catch (e: IOException) {
            HasilApi.Gagal("Gangguan jaringan: ${e.localizedMessage ?: "Periksa koneksi Anda"}")
        } catch (e: Exception) {
            HasilApi.Gagal(e.localizedMessage ?: "Terjadi kesalahan yang tidak terduga")
        }
    }

    private suspend inline fun <R, T> prosesRespon(
        respon: Response<R>,
        butuhAuth: Boolean,
        konversiSukses: (R) -> HasilApi<T>
    ): HasilApi<T> {
        if (respon.isSuccessful) {
            val isi = respon.body()
            return if (isi != null) {
                konversiSukses(isi)
            } else {
                HasilApi.Gagal("Respon server kosong")
            }
        }

        val kode = respon.code()
        val isiError = respon.errorBody()?.string()
        val pesan = parsePesanError(isiError, kode)

        if (butuhAuth && (kode == 401 || kode == 403)) {
            tokenManager.hapusSesi()
            return HasilApi.Gagal(
                pesan = "$pesan. Silakan masuk kembali.",
                sesiBerakhir = true
            )
        }

        return HasilApi.Gagal(pesan = pesan)
    }

    private fun parsePesanError(isiError: String?, kodeHttp: Int): String {
        if (!isiError.isNullOrBlank()) {
            try {
                val responError = gson.fromJson(isiError, ResponError::class.java)
                val daftarErrorValidasi = responError?.errors
                    ?.mapNotNull { it.msg?.takeIf { pesan -> pesan.isNotBlank() } }
                if (!daftarErrorValidasi.isNullOrEmpty()) {
                    return daftarErrorValidasi.joinToString("\n")
                }
                if (!responError?.message.isNullOrBlank()) {
                    return responError.message
                }
            } catch (_: Exception) {
                // Abaikan jika format error bukan JSON standar
            }
        }

        return when (kodeHttp) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang dimasukkan."
            401 -> "Autentikasi gagal atau akses ditolak"
            403 -> "Token tidak valid atau sudah kedaluwarsa"
            404 -> "Data tidak ditemukan"
            500, 503 -> "Terjadi gangguan pada server atau database"
            else -> "Gagal memproses permintaan (Kode HTTP $kodeHttp)"
        }
    }
}
