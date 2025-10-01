// ThoughtViewModel.kt
package com.example.mitram

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.mitram.RetrofitClient
import android.util.Log

class ThoughtViewModel : ViewModel() {
    private val _thoughtOfTheDay = MutableLiveData<String>()
    val thoughtOfTheDay: LiveData<String> = _thoughtOfTheDay

    private var cachedQuote: Quote? = null
    private var cachedDate: String? = null

    private val apiService = RetrofitClient.retrofitInstance.create(ApiService::class.java)

    fun fetchThoughtOfTheDay() {
        _thoughtOfTheDay.value = "Loading a moment of inspiration..."

        viewModelScope.launch {
            try {
                val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                if (cachedDate == currentDate && cachedQuote != null) {
                    _thoughtOfTheDay.postValue("\"${cachedQuote!!.content}\" - ${cachedQuote!!.author}")
                } else {
                    // FIX 4: Revert to expecting List<Quote> because zenquotes.io/api/qotd returns an array
                    val quotes: List<Quote> = apiService.getQuote()

                    if (quotes.isNotEmpty()) {
                        val quote = quotes.first() // Extract the single quote from the list

                        _thoughtOfTheDay.postValue("\"${quote.content}\" - ${quote.author}")
                        cachedQuote = quote
                        cachedDate = currentDate
                    } else {
                        val fallbackQuote = Quote(content = "The purpose of our lives is to be happy.", author = "Dalai Lama")
                        _thoughtOfTheDay.postValue("\"${fallbackQuote.content}\" - ${fallbackQuote.author}")
                    }
                }
            } catch (e: Exception) {
                Log.e("ThoughtViewModel", "Error fetching quote: ${e.message}", e)

                val fallbackQuote = Quote(content = "Believe you can and you're halfway there.", author = "Theodore Roosevelt")
                _thoughtOfTheDay.postValue("\"${fallbackQuote.content}\" - ${fallbackQuote.author}")
            }
        }
    }
}