package com.example.mitram

import retrofit2.http.GET

data class QuoteResponse(
    val results: List<Quote>
)

interface ApiService {
    @GET("quotes/random?limit=1")
    suspend fun getQuote(): List<Quote>
}
