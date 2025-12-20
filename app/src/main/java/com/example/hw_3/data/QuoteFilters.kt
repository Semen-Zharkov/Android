package com.example.hw_3.data

// Модель для настроек фильтрации цитат
data class QuoteFilters(
    val authorFilter: String = "",
    val quoteTextFilter: String = "",
    val showOnlyLongQuotes: Boolean = false
) {
    fun isEmpty(): Boolean {
        return authorFilter.isBlank() && quoteTextFilter.isBlank() && !showOnlyLongQuotes
    }
}
