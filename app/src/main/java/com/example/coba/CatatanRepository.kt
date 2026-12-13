package com.example.coba

import kotlinx.coroutines.flow.Flow

class CatatanRepository(
    private val catatanDao: CatatanDao
) {

    fun ambilSemua(): Flow<List<Catatan>> {
        return catatanDao.ambilSemua()
    }

    fun cari(kunci: String): Flow<List<Catatan>> {
        return catatanDao.cari(kunci)
    }

    suspend fun tambah(catatan: Catatan) {
        catatanDao.sisipkan(catatan)
    }

    suspend fun ambilPerId(id: Int): Catatan? {
        return catatanDao.ambilPerId(id)
    }

    suspend fun hapus(catatan: Catatan) {
        catatanDao.hapus(catatan)
    }

    suspend fun update(catatan: Catatan) {
        catatanDao.update(catatan)
    }

    suspend fun pulihkan(catatan: Catatan) {
        catatanDao.sisipkan(catatan)
    }
}