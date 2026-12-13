
package com.example.coba

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    // Login menggunakan POST
    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): LoginResponse

    // Mengambil profil pengguna menggunakan token
    @GET("auth/me")
    suspend fun saya(
        @Header("Authorization") token: String
    ): Pengguna
}
