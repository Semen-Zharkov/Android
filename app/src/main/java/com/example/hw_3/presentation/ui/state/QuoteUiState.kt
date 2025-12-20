package com.example.hw_3.presentation.ui.state

import com.example.hw_3.domain.model.Quote

/**
 * UI состояние для экрана с цитатами
 */
data class QuoteUiState(
    val quotes: List<Quote> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEmpty: Boolean = false
) {
    companion object {
        fun initial() = QuoteUiState()
        
        fun loading() = QuoteUiState(isLoading = true)
        
        fun success(quotes: List<Quote>) = QuoteUiState(
            quotes = quotes,
            isEmpty = quotes.isEmpty()
        )
        
        fun error(message: String) = QuoteUiState(
            error = message
        )
    }
}

