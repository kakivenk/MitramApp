// ApiService.kt
package com.example.mitram

import retrofit2.http.GET

interface ApiService {
    // FIX 2: Change endpoint to "random" mode (https://zenquotes.io/api/random)
    @GET("random")
    suspend fun getQuote(): List<Quote>
}