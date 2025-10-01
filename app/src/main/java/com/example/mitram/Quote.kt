// Quote.kt
package com.example.mitram

import com.google.gson.annotations.SerializedName

data class Quote(
    // FIX 3: Ensure fields are mapped to API response ('q' and 'a')
    @SerializedName("q")
    val content: String,
    @SerializedName("a")
    val author: String
)