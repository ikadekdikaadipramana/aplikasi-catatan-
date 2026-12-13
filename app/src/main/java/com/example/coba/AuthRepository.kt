
package com.example.coba

import kotlinx.coroutines.flow.first

class AuthRepository(
    private val api: AuthApi,
    private val sesi: SesiStore
) {

    // Memeriksa token yang tersimpan
    suspend fun tokenTersimpan(): String? {
        return sesi.token.first()
    }

    // Login dan menyimpan token
    suspend fun login(
        username: String,
        password: String
    ): String {

        val hasil = api.login(
            LoginRequest(username, password)
        )

        sesi.simpanToken(hasil.accessToken)

        return hasil.accessToken
    }

    // Mengambil profil pengguna
    suspend fun ambilProfil(token: String): Pengguna {
        return api.saya("Bearer $token")
    }

    // Logout dan menghapus token
    suspend fun logout() {
        sesi.hapusToken()
    }
}
