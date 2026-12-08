package com.example.ucp2pam.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi_ternakku")

/**
 * Mengelola penyimpanan token JWT dan identitas pengguna secara lokal menggunakan DataStore.
 */
class TokenManager(private val konteks: Context) {

    companion object {
        private val KUNCI_TOKEN = stringPreferencesKey("token_jwt")
        private val KUNCI_ID_PENGGUNA = stringPreferencesKey("id_pengguna")
        private val KUNCI_NAMA_PENGGUNA = stringPreferencesKey("nama_pengguna")
    }

    @Volatile
    private var tokenCache: String? = null

    val alurToken: Flow<String?> = konteks.dataStoreSesi.data.map { preferensi ->
        preferensi[KUNCI_TOKEN].also { tokenCache = it }
    }

    val alurNamaPengguna: Flow<String?> = konteks.dataStoreSesi.data.map { preferensi ->
        preferensi[KUNCI_NAMA_PENGGUNA]
    }

    /**
     * Menyimpan token JWT dan data akun pengguna setelah login berhasil.
     */
    suspend fun simpanSesi(token: String, idPengguna: String, namaPengguna: String) {
        tokenCache = token
        konteks.dataStoreSesi.edit { preferensi ->
            preferensi[KUNCI_TOKEN] = token
            preferensi[KUNCI_ID_PENGGUNA] = idPengguna
            preferensi[KUNCI_NAMA_PENGGUNA] = namaPengguna
        }
    }

    /**
     * Mengambil token JWT aktif untuk kebutuhan interceptor authorization.
     */
    suspend fun ambilTokenAktif(): String? {
        return tokenCache ?: alurToken.firstOrNull()
    }

    /**
     * Menghapus token JWT dan sesi pengguna saat logout atau token kedaluwarsa.
     */
    suspend fun hapusSesi() {
        tokenCache = null
        konteks.dataStoreSesi.edit { preferensi ->
            preferensi.clear()
        }
    }
}
