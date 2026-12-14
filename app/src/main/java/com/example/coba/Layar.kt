
package com.example.coba

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarDuration
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle







@Composable
fun LayarBeranda(viewModel: CatatanViewModel) {

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var kunci by remember { mutableStateOf("") }
    var catatanEdit by remember { mutableStateOf<Catatan?>(null) }
    var catatanUntukDihapus by remember {
        mutableStateOf<Catatan?>(null)
    }

    val daftarCatatan by viewModel
        .cariCatatan(kunci)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    // Tampilan form edit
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
                ) {
                    catatanEdit = null
                }
            },

            onBatal = {
                catatanEdit = null
            }
        )

    } else {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF111111))
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                // JUDUL BERANDA
                Text(
                    text = "Catatan Saya",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // KOLOM PENCARIAN
                OutlinedTextField(
                    value = kunci,
                    onValueChange = { kunci = it },
                    placeholder = {
                        Text("Cari berdasarkan judul")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF65469A),
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color(0xFF65469A)
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // DAFTAR CATATAN
                if (daftarCatatan.isEmpty()) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (kunci.isBlank()) {
                                "Belum ada catatan"
                            } else {
                                "Catatan tidak ditemukan"
                            },
                            color = Color.LightGray,
                            fontSize = 16.sp
                        )
                    }

                } else {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            bottom = 90.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        items(
                            items = daftarCatatan,
                            key = { it.id }
                        ) { catatan ->

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF292929)
                                )
                            ) {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {

                                        Text(
                                            text = catatan.judul,
                                            color = Color.White,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = catatan.isi,
                                            color = Color(0xFFBDBDBD),
                                            fontSize = 17.sp
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF715B65)
                                        ) {
                                            Text(
                                                text = catatan.kategori,
                                                color = Color.White,
                                                fontSize = 15.sp,
                                                modifier = Modifier.padding(
                                                    horizontal = 15.dp,
                                                    vertical = 10.dp
                                                )
                                            )
                                        }
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {

                                        // TOMBOL EDIT
                                        IconButton(
                                            onClick = {
                                                catatanEdit = catatan
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = Color.White,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }

                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        // TOMBOL HAPUS
                                        IconButton(
                                            onClick = {
                                                catatanUntukDihapus = catatan
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus",
                                                tint = Color.White,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SNACKBAR UNTUK UNDO
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }

    // DIALOG KONFIRMASI HAPUS
    catatanUntukDihapus?.let { target ->

        AlertDialog(
            onDismissRequest = {
                catatanUntukDihapus = null
            },

            title = {
                Text("Hapus Catatan?")
            },

            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus catatan \"${target.judul}\"?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        val catatan = catatanUntukDihapus

                        if (catatan != null) {
                            catatanUntukDihapus = null

                            scope.launch {

                                // Hapus catatan sampai selesai
                                viewModel.hapusCatatanSekarang(catatan)

                                // Tampilkan Snackbar
                                val hasil = snackbarHostState.showSnackbar(
                                    message = "Catatan berhasil dihapus",
                                    actionLabel = "Urungkan",
                                    withDismissAction = true,
                                    duration = SnackbarDuration.Long
                                )

                                // Pulihkan jika Urungkan ditekan
                                if (hasil == SnackbarResult.ActionPerformed) {
                                    viewModel.pulihkanCatatanSekarang(catatan)
                                }
                            }
                        }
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

    val warnaUngu = Color(0xFF65469A)
    val warnaLatar = Color(0xFF121212)

    val pilihanKategori = listOf(
        "Kuliah",
        "Pribadi",
        "Pekerjaan"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(warnaLatar)
            .padding(
                horizontal = 20.dp,
                vertical = 24.dp
            ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // KOLOM JUDUL
        OutlinedTextField(
            value = judul,
            onValueChange = { judul = it },
            placeholder = {
                Text("Judul")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.LightGray,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = warnaUngu
            )
        )

        // KOLOM ISI CATATAN
        OutlinedTextField(
            value = isi,
            onValueChange = { isi = it },
            placeholder = {
                Text("Isi catatan")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.LightGray,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = warnaUngu
            )
        )

        // JUDUL KATEGORI
        Text(
            text = "Kategori",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // PILIHAN KATEGORI
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            pilihanKategori.forEach { pilihan ->

                FilterChip(
                    selected = kategori == pilihan,
                    onClick = {
                        kategori = pilihan
                    },
                    label = {
                        Text(
                            text = pilihan,
                            color = Color.White
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = warnaUngu,
                        containerColor = warnaLatar,
                        selectedLabelColor = Color.White,
                        labelColor = Color.White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = kategori == pilihan,
                        borderColor = Color.Gray,
                        selectedBorderColor = warnaUngu
                    )
                )
            }
        }

        // TOMBOL SIMPAN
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
                    kategori = "Kuliah"
                }
            },
            enabled = judul.isNotBlank() && isi.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RoundedCornerShape(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = warnaUngu,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF302B2D),
                disabledContentColor = Color.Gray
            )
        ) {

            Text(
                text = "Simpan",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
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

    val warnaUngu = Color(0xFF65469A)
    val warnaLatar = Color(0xFF121212)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(warnaLatar)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Edit Catatan",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Ubah informasi catatan kamu",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        OutlinedTextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul Catatan") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = warnaUngu,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = warnaUngu,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = warnaUngu
            )
        )

        OutlinedTextField(
            value = isi,
            onValueChange = { isi = it },
            label = { Text("Isi Catatan") },
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = warnaUngu,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = warnaUngu,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = warnaUngu
            )
        )

        Text(
            text = "Kategori",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        pilihanKategori.forEach { pilihan ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = kategori == pilihan,
                    onClick = { kategori = pilihan },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = warnaUngu,
                        unselectedColor = Color.Gray
                    )
                )

                Text(
                    text = pilihan,
                    color = Color.White,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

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
            enabled = judul.isNotBlank() && isi.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = warnaUngu
            )
        ) {
            Text(
                text = "Simpan Perubahan",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onBatal,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(30.dp)
        ) {
            Text(
                text = "Batal",
                color = Color.White,
                fontSize = 17.sp
            )
        }
    }
}

