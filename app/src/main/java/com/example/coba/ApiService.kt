
package com.example.coba

import retrofit2.http.GET

interface ApiService {

    @GET("products")
    suspend fun getProducts(): ProductResponse

}
