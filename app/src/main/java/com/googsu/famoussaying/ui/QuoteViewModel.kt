package com.googsu.famoussaying.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.googsu.famoussaying.api.QuoteApiClient
import com.googsu.famoussaying.data.Quote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuoteViewModel : ViewModel() {
    private val _currentQuote = MutableStateFlow<Quote?>(null)
    val currentQuote: StateFlow<Quote?> = _currentQuote.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _favoriteQuotes = MutableStateFlow<List<Quote>>(emptyList())
    val favoriteQuotes: StateFlow<List<Quote>> = _favoriteQuotes.asStateFlow()

    init {
        loadRandomQuote()
    }

    fun loadRandomQuote() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                val response = QuoteApiClient.quoteApi.getRandomQuote()
                _currentQuote.value = Quote(
                    text = response.text.orEmpty().ifBlank { "명언이 없습니다." },
                    author = response.author.orEmpty().ifBlank { "작자 미상" }
                )
            } catch (e: Exception) {
                _error.value = "명언을 불러오는데 실패했습니다."
                _currentQuote.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(quote: Quote) {
        val currentFavorites = _favoriteQuotes.value.toMutableList()
        if (currentFavorites.any { it.hasSameContent(quote) }) {
            currentFavorites.removeAll { it.hasSameContent(quote) }
        } else {
            currentFavorites.add(quote)
        }
        _favoriteQuotes.value = currentFavorites
    }

    fun setFavoriteQuotes(quotes: List<Quote>) {
        _favoriteQuotes.value = quotes
    }

}

private fun Quote.normalizedText(): String = text.orEmpty().ifBlank { "명언이 없습니다." }

private fun Quote.normalizedAuthor(): String = author.orEmpty().ifBlank { "작자 미상" }

private fun Quote.hasSameContent(other: Quote): Boolean =
    normalizedText() == other.normalizedText() && normalizedAuthor() == other.normalizedAuthor()
