// RetrofitClient.kt
package com.example.mitram

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // FIX 1: Set BASE_URL to the required prefix, including the trailing slash
    private const val BASE_URL = "https://zenquotes.io/api/"

    val retrofitInstance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}