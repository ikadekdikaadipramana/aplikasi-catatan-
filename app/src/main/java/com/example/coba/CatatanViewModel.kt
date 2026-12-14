package com.example.coba

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatatanViewModel(application: Application) :
    AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)

    private val repository =
        CatatanRepository(database.catatanDao())

    val daftarCatatan: StateFlow<List<Catatan>> =
        repository.ambilSemua().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // CREATE
    fun tambahCatatan(
        judul: String,
        isi: String,
        kategori: String
    ) {
        viewModelScope.launch {
            repository.tambah(
                Catatan(
                    judul = judul,
                    isi = isi,
                    kategori = kategori
                )
            )
        }
    }

    // READ BERDASARKAN ID
    suspend fun ambilPerId(id: Int): Catatan? {
        return repository.ambilPerId(id)
    }

    // DELETE BIASA
    fun hapusCatatan(catatan: Catatan) {
        viewModelScope.launch {
            repository.hapus(catatan)
        }
    }

    // DELETE UNTUK PROSES UNDO
    suspend fun hapusCatatanSekarang(catatan: Catatan) {
        repository.hapus(catatan)
    }

    // UPDATE
    fun editCatatan(
        catatan: Catatan,
        selesai: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.update(catatan)
            selesai()
        }
    }

    // RESTORE BIASA
    fun pulihkanCatatan(catatan: Catatan) {
        viewModelScope.launch {
            repository.pulihkan(catatan)
        }
    }

    // RESTORE UNTUK PROSES UNDO
    suspend fun pulihkanCatatanSekarang(catatan: Catatan) {
        repository.pulihkan(catatan)
    }

    // SEARCH
    fun cariCatatan(kunci: String): Flow<List<Catatan>> {
        return repository.cari(kunci)
    }
}