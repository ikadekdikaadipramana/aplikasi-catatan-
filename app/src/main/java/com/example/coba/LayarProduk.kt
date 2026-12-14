
package com.example.coba

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

private val Ungu = Color(0xFF6850A5)
private val Lavender = Color(0xFFFDF6FF)
private val KartuProduk = Color(0xFFE9E2EB)

@Composable
fun LayarProduk(viewModel: ProductViewModel) {

    val products by viewModel.products.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var pencarian by remember { mutableStateOf("") }
    var tabAktif by remember { mutableStateOf("Produk") }

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    val hasilPencarian = products.filter {
        it.title.contains(pencarian, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Lavender)
            .padding(16.dp)
    ) {

        // Tombol bagian atas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Button(
                onClick = { tabAktif = "Produk" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Ungu
                ),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("Produk", fontSize = 16.sp)
            }

            Button(
                onClick = { tabAktif = "Daftar Pos" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Ungu
                ),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("Daftar Pos", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        if (tabAktif == "Produk") {

            // Judul
            Text(
                text = "Katalog Produk",
                fontSize = 25.sp,
                fontWeight = FontWeight.Normal,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Kolom pencarian
            OutlinedTextField(
                value = pencarian,
                onValueChange = { pencarian = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Cari produk")
                },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Ungu,
                    unfocusedBorderColor = Color.Gray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Daftar produk
            when {

                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Ungu)
                    }
                }

                error != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Gagal mengambil produk: $error",
                            color = Color.Red
                        )

                        Button(
                            onClick = { viewModel.loadProducts() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Ungu
                            )
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                hasilPencarian.isEmpty() -> {
                    Text(
                        "Produk tidak ditemukan",
                        color = Color.Gray
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        items(hasilPencarian) { product ->

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = KartuProduk
                                )
                            ) {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    // Gambar produk
                                    AsyncImage(
                                        model = product.thumbnail,
                                        contentDescription = product.title,
                                        modifier = Modifier
                                            .width(105.dp)
                                            .height(145.dp),
                                        contentScale = ContentScale.Fit
                                    )

                                    Spacer(
                                        modifier = Modifier.width(14.dp)
                                    )

                                    // Informasi produk
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            text = product.title,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )

                                        Spacer(
                                            modifier = Modifier.height(10.dp)
                                        )

                                        Text(
                                            text = product.description,
                                            fontSize = 14.sp,
                                            color = Color.DarkGray,
                                            maxLines = 3
                                        )

                                        Spacer(
                                            modifier = Modifier.height(12.dp)
                                        )

                                        Text(
                                            text = "$ ${product.price}",
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        } else {

            Text(
                text = "Daftar Pos",
                fontSize = 25.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Fitur Daftar Pos akan dikembangkan selanjutnya.",
                color = Color.DarkGray
            )
        }
    }
}
