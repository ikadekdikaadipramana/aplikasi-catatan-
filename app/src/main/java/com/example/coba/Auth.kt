
package com.example.coba

// Body permintaan POST /auth/login
data class LoginRequest(
    val username: String,
    val password: String,
    val expiresInMins: Int = 60
)

// Balasan POST /auth/login
data class LoginResponse(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val image: String,
    val accessToken: String,
    val refreshToken: String
)

// Balasan GET /auth/me
data class Pengguna(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val image: String
)
