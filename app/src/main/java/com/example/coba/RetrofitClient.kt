
package com.example.coba

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://dummyjson.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // API untuk mengambil daftar produk
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    // API untuk login dan mengambil profil pengguna
    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }
}
