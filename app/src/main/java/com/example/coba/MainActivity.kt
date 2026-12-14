
package com.example.coba

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.coba.ui.theme.CobaTheme

private val BackgroundDark = Color(0xFF121212)
private val PurpleAccent = Color(0xFF65469A)
private val NavigationDark = Color(0xFF0B0B0B)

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

                when (authState) {

                    is AuthUiState.SudahLogin -> {

                        val catatanViewModel: CatatanViewModel =
                            viewModel()

                        val productViewModel: ProductViewModel =
                            viewModel()

                        var halaman by rememberSaveable {
                            mutableStateOf("Beranda")
                        }

                        Scaffold(

                            modifier = Modifier.fillMaxSize(),

                            containerColor = BackgroundDark,

                            bottomBar = {

                                NavigationBar(
                                    containerColor = NavigationDark,
                                    contentColor = Color.White
                                ) {

                                    // HANYA 4 MENU NAVIGASI

                                    val menu = listOf(
                                        Triple("Beranda", "⌂", "Beranda"),
                                        Triple("Produk", "🛒", "Produk"),
                                        Triple("Tambah", "+", "Tambah"),
                                        Triple("Profil", "♙", "Profil")
                                    )

                                    menu.forEach { item ->

                                        NavigationBarItem(

                                            selected = halaman == item.first,

                                            onClick = {
                                                halaman = item.first
                                            },

                                            icon = {
                                                Text(
                                                    text = item.second,
                                                    style = MaterialTheme.typography.titleLarge
                                                )
                                            },

                                            label = {
                                                Text(item.third)
                                            },

                                            colors =
                                                NavigationBarItemDefaults.colors(

                                                    selectedIconColor =
                                                        Color.White,

                                                    selectedTextColor =
                                                        Color.White,

                                                    unselectedIconColor =
                                                        Color.LightGray,

                                                    unselectedTextColor =
                                                        Color.LightGray,

                                                    indicatorColor =
                                                        PurpleAccent.copy(
                                                            alpha = 0.4f
                                                        )
                                                )
                                        )
                                    }
                                }
                            }

                        ) { padding ->

                            Surface(

                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(padding),

                                color = BackgroundDark

                            ) {

                                when (halaman) {

                                    "Beranda" -> {

                                        LayarBeranda(
                                            catatanViewModel
                                        )
                                    }

                                    "Produk" -> {

                                        LayarProduk(
                                            productViewModel
                                        )
                                    }

                                    "Tambah" -> {

                                        LayarTambah(
                                            catatanViewModel
                                        )
                                    }

                                    "Profil" -> {

                                        LayarProfil(
                                            authViewModel
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is AuthUiState.Memeriksa -> {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {

                            CircularProgressIndicator(
                                color = PurpleAccent
                            )
                        }
                    }

                    is AuthUiState.BelumLogin,
                    is AuthUiState.GagalMemuat -> {

                        LoginScreen(authViewModel)
                    }
                }
            }
        }
    }
}
