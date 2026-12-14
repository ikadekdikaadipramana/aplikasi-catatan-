
package com.example.coba

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ProfileBackground = Color(0xFF121212)
private val ProfileCard = Color(0xFF262626)
private val ProfilePurple = Color(0xFF65469A)

@Composable
fun LayarProfil(viewModel: AuthViewModel) {

    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBackground)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 20.dp,
                vertical = 24.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Judul halaman
        Text(
            text = "Profil Saya",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(28.dp))

        when (val current = state) {

            is AuthUiState.SudahLogin -> {

                // Foto profil
                Image(
                    painter = painterResource(
                        id = R.drawable.fotoprofil
                    ),
                    contentDescription = "Foto Profil",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Nama pengguna
                Text(
                    text = "${current.pengguna.firstName} ${current.pengguna.lastName}",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "@${current.pengguna.username}",
                    color = Color.LightGray,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Kartu informasi akun
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ProfileCard
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = "Informasi Akun",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        ProfileInfo(
                            label = "Nama Depan",
                            value = current.pengguna.firstName
                        )

                        ProfileInfo(
                            label = "Nama Belakang",
                            value = current.pengguna.lastName
                        )

                        ProfileInfo(
                            label = "Username",
                            value = current.pengguna.username
                        )

                        ProfileInfo(
                            label = "Email",
                            value = current.pengguna.email
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Tombol Logout
                Button(
                    onClick = {
                        viewModel.logout()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfilePurple
                    )
                ) {
                    Text(
                        text = "Keluar dari Akun",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            is AuthUiState.Memeriksa -> {

                CircularProgressIndicator(
                    color = ProfilePurple
                )
            }

            is AuthUiState.BelumLogin -> {

                Text(
                    text = "Silakan masuk terlebih dahulu",
                    color = Color.White
                )
            }

            is AuthUiState.GagalMemuat -> {

                Text(
                    text = current.pesan,
                    color = Color.Red
                )
            }
        }
    }
}

@Composable
fun ProfileInfo(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp)
    ) {

        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
