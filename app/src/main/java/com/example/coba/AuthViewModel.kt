
package com.example.coba

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface AuthUiState {
    data object Memeriksa : AuthUiState

    data class BelumLogin(
        val sedangMemproses: Boolean = false,
        val pesanGalat: String? = null
    ) : AuthUiState

    data class SudahLogin(val pengguna: Pengguna) : AuthUiState

    data class GagalMemuat(val pesan: String) : AuthUiState
}

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AuthRepository(
        api = RetrofitClient.authApi,
        sesi = SesiStore(app)
    )

    private val _state = MutableStateFlow<AuthUiState>(
        AuthUiState.Memeriksa
    )

    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        periksaSesi()
    }

    // Memeriksa apakah token sudah tersimpan
    fun periksaSesi() {
        _state.value = AuthUiState.Memeriksa

        viewModelScope.launch {
            val token = repo.tokenTersimpan()

            if (token == null) {
                _state.value = AuthUiState.BelumLogin()
            } else {
                muatProfil(token)
            }
        }
    }

    // Proses login
    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _state.value = AuthUiState.BelumLogin(
                pesanGalat = "Username dan password wajib diisi."
            )
            return
        }

        _state.value = AuthUiState.BelumLogin(
            sedangMemproses = true
        )

        viewModelScope.launch {
            try {
                val token = repo.login(username.trim(), password)
                muatProfil(token)

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {
                val pesan = if (e.code() == 400 || e.code() == 401) {
                    "Username atau password salah."
                } else {
                    "Server menolak permintaan (kode ${e.code()})."
                }

                _state.value = AuthUiState.BelumLogin(
                    pesanGalat = pesan
                )

            } catch (e: IOException) {
                _state.value = AuthUiState.BelumLogin(
                    pesanGalat = "Tidak dapat terhubung. Periksa koneksi internet Anda."
                )

            } catch (e: Exception) {
                _state.value = AuthUiState.BelumLogin(
                    pesanGalat = "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }

    // Proses logout
    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _state.value = AuthUiState.BelumLogin()
        }
    }

    // Mengambil profil pengguna dari API
    private suspend fun muatProfil(token: String) {
        try {
            _state.value = AuthUiState.SudahLogin(
                repo.ambilProfil(token)
            )

        } catch (e: CancellationException) {
            throw e

        } catch (e: HttpException) {
            if (e.code() == 401 || e.code() == 403) {
                repo.logout()
                _state.value = AuthUiState.BelumLogin(
                    pesanGalat = "Sesi berakhir. Silakan masuk lagi."
                )
            } else {
                _state.value = AuthUiState.GagalMemuat(
                    "Server menolak permintaan (kode ${e.code()})."
                )
            }

        } catch (e: IOException) {
            _state.value = AuthUiState.GagalMemuat(
                "Tidak dapat terhubung. Periksa koneksi internet Anda."
            )

        } catch (e: Exception) {
            _state.value = AuthUiState.GagalMemuat(
                "Terjadi kesalahan: ${e.message}"
            )
        }
    }
}
