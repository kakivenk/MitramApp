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

class ThoughtViewModel : ViewModel() {
    private val _thoughtOfTheDay = MutableLiveData<String>()
    val thoughtOfTheDay: LiveData<String> = _thoughtOfTheDay

    private var cachedQuote: Quote? = null
    private var cachedDate: String? = null

    private val apiService = RetrofitClient.retrofitInstance.create(ApiService::class.java)

    fun fetchThoughtOfTheDay() {
        viewModelScope.launch {
            try {
                val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                if (cachedDate == currentDate && cachedQuote != null) {
                    _thoughtOfTheDay.postValue("\"${cachedQuote!!.content}\" - ${cachedQuote!!.author}")
                } else {
                    val quotes: List<Quote> = apiService.getQuote()
                    if (quotes.isNotEmpty()) {
                        val quote = quotes.first()
                        _thoughtOfTheDay.postValue("\"${quote.content}\" - ${quote.author}")
                        cachedQuote = quote
                        cachedDate = currentDate
                    } else {
                        // Use a reliable fallback if the API returns an empty list.
                        val fallbackQuote = Quote(content = "The purpose of our lives is to be happy.", author = "Dalai Lama")
                        _thoughtOfTheDay.postValue("\"${fallbackQuote.content}\" - ${fallbackQuote.author}")
                    }
                }
            } catch (e: Exception) {
                // Use a reliable fallback if there's a network error.
                val fallbackQuote = Quote(content = "Believe you can and you're halfway there.", author = "Theodore Roosevelt")
                _thoughtOfTheDay.postValue("\"${fallbackQuote.content}\" - ${fallbackQuote.author}")
            }
        }
    }
}
