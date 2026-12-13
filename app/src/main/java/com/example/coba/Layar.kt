
package com.example.coba

import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LayarBeranda(viewModel: CatatanViewModel) {

    val daftar by viewModel.daftarCatatan.collectAsStateWithLifecycle()

    var catatanEdit by remember { mutableStateOf<Catatan?>(null) }
    var catatanUntukDihapus by remember { mutableStateOf<Catatan?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {

        if (catatanEdit != null) {

            FormEditCatatan(
                catatan = catatanEdit!!,
                onSimpan = { judul, isi, kategori ->

                    viewModel.editCatatan(
                        catatanEdit!!.copy(
                            judul = judul,
                            isi = isi,
                            kategori = kategori
                        )
                    )

                    catatanEdit = null
                },
                onBatal = {
                    catatanEdit = null
                }
            )

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                Text(
                    text = "Daftar Catatan",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Pemeriksaan apakah daftar catatan kosong
                if (daftar.isEmpty()) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada catatan",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                } else {

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(top = 8.dp)
                    ) {

                        items(daftar) { catatan ->

                            KomponenCatatan(
                                catatan = catatan,

                                onEdit = {
                                    catatanEdit = catatan
                                },

                                onHapus = {
                                    catatanUntukDihapus = catatan
                                }
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    // Dialog konfirmasi hapus
    if (catatanUntukDihapus != null) {

        AlertDialog(
            onDismissRequest = {
                catatanUntukDihapus = null
            },

            title = {
                Text("Hapus Catatan?")
            },

            text = {
                Text("Apakah kamu yakin ingin menghapus catatan ini?")
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        val catatan = catatanUntukDihapus

                        if (catatan != null) {

                            viewModel.hapusCatatan(catatan)

                            scope.launch {

                                val hasil = snackbarHostState.showSnackbar(
                                    message = "Catatan berhasil dihapus",
                                    actionLabel = "Urungkan",
                                    withDismissAction = true,
                                    duration = SnackbarDuration.Short
                                )

                                if (hasil == SnackbarResult.ActionPerformed) {
                                    viewModel.pulihkanCatatan(catatan)
                                }
                            }
                        }

                        catatanUntukDihapus = null
                    }
                ) {
                    Text("Hapus")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        catatanUntukDihapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


// =====================================
// LAYAR TAMBAH CATATAN
// =====================================

@Composable
fun LayarTambah(viewModel: CatatanViewModel) {

    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("Kuliah") }

    val pilihanKategori = listOf(
        "Kuliah",
        "Pribadi",
        "Pekerjaan"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text("Tambah Catatan")

        OutlinedTextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = isi,
            onValueChange = { isi = it },
            label = { Text("Isi catatan") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Pilih kategori")

        pilihanKategori.forEach { pilihan ->

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                RadioButton(
                    selected = kategori == pilihan,
                    onClick = { kategori = pilihan }
                )

                Text(
                    text = pilihan,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Button(
            onClick = {

                if (judul.isNotBlank() && isi.isNotBlank()) {

                    viewModel.tambahCatatan(
                        judul.trim(),
                        isi.trim(),
                        kategori
                    )

                    judul = ""
                    isi = ""
                }
            },

            enabled = judul.isNotBlank() && isi.isNotBlank()
        ) {
            Text("Simpan Catatan")
        }
    }
}


// =====================================
// LAYAR PENCARIAN
// =====================================

@Composable
fun LayarCari(viewModel: CatatanViewModel) {

    var kunci by remember { mutableStateOf("") }
    var catatanEdit by remember { mutableStateOf<Catatan?>(null) }

    val daftar by viewModel
        .cariCatatan(kunci)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    if (catatanEdit != null) {

        FormEditCatatan(
            catatan = catatanEdit!!,

            onSimpan = { judul, isi, kategori ->

                viewModel.editCatatan(
                    catatanEdit!!.copy(
                        judul = judul,
                        isi = isi,
                        kategori = kategori
                    )
                )

                catatanEdit = null
            },

            onBatal = {
                catatanEdit = null
            }
        )

    } else {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = kunci,
                onValueChange = { kunci = it },
                placeholder = {
                    Text("Cari berdasarkan judul")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (daftar.isEmpty()) {

                Text(
                    text = if (kunci.isBlank()) {
                        "Belum ada catatan"
                    } else {
                        "Catatan tidak ditemukan"
                    },
                    modifier = Modifier.padding(top = 20.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )

            } else {

                LazyColumn {

                    items(daftar) { catatan ->

                        KomponenCatatan(
                            catatan = catatan,

                            onEdit = {
                                catatanEdit = catatan
                            },

                            onHapus = {
                                viewModel.hapusCatatan(catatan)
                            }
                        )
                    }
                }
            }
        }
    }
}


// =====================================
// FORM EDIT CATATAN
// =====================================

@Composable
fun FormEditCatatan(
    catatan: Catatan,
    onSimpan: (String, String, String) -> Unit,
    onBatal: () -> Unit
) {

    var judul by remember(catatan.id) {
        mutableStateOf(catatan.judul)
    }

    var isi by remember(catatan.id) {
        mutableStateOf(catatan.isi)
    }

    var kategori by remember(catatan.id) {
        mutableStateOf(catatan.kategori)
    }

    val pilihanKategori = listOf(
        "Kuliah",
        "Pribadi",
        "Pekerjaan"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = "Edit Catatan",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = isi,
            onValueChange = { isi = it },
            label = { Text("Isi catatan") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Pilih kategori")

        pilihanKategori.forEach { pilihan ->

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                RadioButton(
                    selected = kategori == pilihan,
                    onClick = { kategori = pilihan }
                )

                Text(
                    text = pilihan,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                onClick = {

                    if (judul.isNotBlank() && isi.isNotBlank()) {

                        onSimpan(
                            judul.trim(),
                            isi.trim(),
                            kategori
                        )
                    }
                },

                enabled = judul.isNotBlank() && isi.isNotBlank()
            ) {
                Text("Simpan Perubahan")
            }

            OutlinedButton(
                onClick = onBatal
            ) {
                Text("Batal")
            }
        }
    }
}
