package com.example.hw_3.domain.usecase

import com.example.hw_3.domain.model.Quote
import com.example.hw_3.domain.repository.QuoteRepository
import com.example.hw_3.util.Result
/**
 * UseCase для получения цитат
 */
class GetQuotesUseCase(
    private val repository: QuoteRepository
) {
    /**
     * Выполнить загрузку цитат
     * @param count количество цитат для загрузки
     * @param author опциональный фильтр по автору
     * @return Result с списком цитат или ошибкой
     */
    suspend operator fun invoke(count: Int = 1, author: String? = null): Result<List<Quote>> {
        return repository.getQuotes(count, author)
    }
}

