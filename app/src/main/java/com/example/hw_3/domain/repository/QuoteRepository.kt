package com.example.hw_3.domain.repository

import com.example.hw_3.domain.model.Quote
import com.example.hw_3.util.Result

/**
 * Интерфейс репозитория для работы с цитатами
 */
interface QuoteRepository {
    /**
     * Получить список цитат
     * @param count количество цитат для загрузки
     * @param author опциональный фильтр по автору
     * @return Result с списком цитат или ошибкой
     */
    suspend fun getQuotes(count: Int = 1, author: String? = null): Result<List<Quote>>
}

