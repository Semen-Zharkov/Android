package com.example.hw_3.data.repository

import com.example.hw_3.data.remote.QuoteRemoteDataSource
import com.example.hw_3.data.remote.dto.QuoteDto
import com.example.hw_3.domain.model.Quote
import com.example.hw_3.domain.repository.QuoteRepository
import com.example.hw_3.util.Result
/**
 * Реализация репозитория для работы с цитатами
 */
class QuoteRepositoryImpl(
    private val remoteDataSource: QuoteRemoteDataSource
) : QuoteRepository {

    override suspend fun getQuotes(count: Int, author: String?): Result<List<Quote>> {
        // Загружаем данные из сети
        val result = remoteDataSource.getQuotes(count)
        
        return when (result) {
            is Result.Success -> {
                // Преобразуем DTO в domain модели на том же потоке (IO)
                // Это легкая операция, не требует отдельного потока
                val quotes = result.data.map { it.toDomain() }
                
                // Применяем фильтр по автору, если указан
                val filteredQuotes = if (author != null && author.isNotBlank()) {
                    quotes.filter { 
                        it.author.contains(author, ignoreCase = true) 
                    }
                } else {
                    quotes
                }
                
                Result.Success(filteredQuotes)
            }
            is Result.Error -> result
            is Result.Loading -> result
        }
    }
}

