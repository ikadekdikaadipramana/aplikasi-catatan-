
package com.example.coba

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.coba.ui.theme.CobaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CobaTheme(
                darkTheme = true,
                dynamicColor = false
            ) {
                val authViewModel: AuthViewModel = viewModel()
                val authState by authViewModel.state.collectAsState()

                if (authState is AuthUiState.SudahLogin) {

                    val catatanViewModel: CatatanViewModel = viewModel()
                    val productViewModel: ProductViewModel = viewModel()

                    var halaman by remember {
                        mutableStateOf("Beranda")
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = halaman == "Beranda",
                                    onClick = { halaman = "Beranda" },
                                    icon = { Text("⌂") },
                                    label = { Text("Beranda") }
                                )

                                NavigationBarItem(
                                    selected = halaman == "Tambah",
                                    onClick = { halaman = "Tambah" },
                                    icon = { Text("+") },
                                    label = { Text("Tambah") }
                                )

                                NavigationBarItem(
                                    selected = halaman == "Cari",
                                    onClick = { halaman = "Cari" },
                                    icon = { Text("⌕") },
                                    label = { Text("Cari") }
                                )

                                NavigationBarItem(
                                    selected = halaman == "Produk",
                                    onClick = { halaman = "Produk" },
                                    icon = { Text("🛍") },
                                    label = { Text("Produk") }
                                )

                                NavigationBarItem(
                                    selected = halaman == "Profil",
                                    onClick = { halaman = "Profil" },
                                    icon = { Text("👤") },
                                    label = { Text("Profil") }
                                )
                            }
                        }
                    ) { padding ->
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        ) {
                            when (halaman) {
                                "Beranda" -> LayarBeranda(catatanViewModel)
                                "Tambah" -> LayarTambah(catatanViewModel)
                                "Cari" -> LayarCari(catatanViewModel)
                                "Produk" -> LayarProduk(productViewModel)
                                "Profil" -> LayarProfil(authViewModel)
                            }
                        }
                    }

                } else {
                    LoginScreen(authViewModel)
                }
            }
        }
    }
}
