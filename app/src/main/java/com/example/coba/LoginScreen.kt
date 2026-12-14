
package com.example.coba

import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PinkBackground = Color(0xFFFFF8FF)
private val PurplePrimary = Color(0xFF684BA5)

@Composable
fun LoginScreen(viewModel: AuthViewModel) {

    val state by viewModel.state.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    when (val current = state) {

        is AuthUiState.Memeriksa -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PinkBackground),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PurplePrimary)
            }
        }

        is AuthUiState.BelumLogin -> {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PinkBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 40.dp)
            ) {

                Spacer(modifier = Modifier.height(35.dp))

                Image(
                    painter = painterResource(id = R.drawable.foto_profil),
                    contentDescription = "Foto Profil",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterHorizontally),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(38.dp))

                // Judul aplikasi
                Text(
                    text = "Projek pertama",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF17131A),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Silakan masuk untuk membuka menu aplikasi.",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 16.sp,
                    color = Color(0xFF625C65),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(55.dp))

                // Judul login
                Text(
                    text = "Masuk",
                    fontSize = 29.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Akun uji: emilys / emilyspass",
                    fontSize = 16.sp,
                    color = Color(0xFF625C65)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Username
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = {
                        Text("Username", fontSize = 18.sp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = Color.Gray,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = {
                        Text("Password", fontSize = 18.sp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp),
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Text(
                                text = if (passwordVisible) "Sembunyi" else "Lihat",
                                color = PurplePrimary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = Color.Gray,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )

                // Pesan kesalahan
                current.pesanGalat?.let {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Tombol masuk
                Button(
                    onClick = {
                        viewModel.login(username, password)
                    },
                    enabled = !current.sedangMemproses,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(35.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    )
                ) {
                    if (current.sedangMemproses) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Masuk",
                            fontSize = 19.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        is AuthUiState.SudahLogin -> {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PinkBackground)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Login Berhasil!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurplePrimary
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text("Nama: ${current.pengguna.firstName} ${current.pengguna.lastName}")
                Text("Username: ${current.pengguna.username}")
                Text("Email: ${current.pengguna.email}")

                Spacer(modifier = Modifier.height(25.dp))

                Button(
                    onClick = { viewModel.logout() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    )
                ) {
                    Text("Keluar")
                }
            }
        }

        is AuthUiState.GagalMemuat -> {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PinkBackground)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(current.pesan)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.periksaSesi() }
                ) {
                    Text("Coba Lagi")
                }
            }
        }
    }
}
