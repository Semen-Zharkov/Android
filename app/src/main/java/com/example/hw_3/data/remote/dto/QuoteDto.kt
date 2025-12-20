package com.example.hw_3.data.remote.dto

import com.example.hw_3.domain.model.Quote
import com.google.gson.annotations.SerializedName

/**
 * DTO модель цитаты для API
 */
data class QuoteDto(
    @SerializedName("quote") val quote: String,
    @SerializedName("author") val author: String
) {
    /**
     * Преобразование DTO в domain модель
     */
    fun toDomain(): Quote {
        return Quote(
            quote = quote,
            author = author
        )
    }
}

