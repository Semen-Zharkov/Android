package com.example.hw_3.di

import com.example.hw_3.data.remote.QuoteApiService
import com.example.hw_3.data.remote.QuoteRemoteDataSource
import com.example.hw_3.data.remote.RetrofitClient
import com.example.hw_3.data.repository.QuoteRepositoryImpl
import com.example.hw_3.domain.repository.QuoteRepository
import com.example.hw_3.domain.usecase.GetQuotesUseCase

/**
 * Простой модуль для предоставления зависимостей
 */
object AppModule {
    // Retrofit клиент
    private val retrofitClient: RetrofitClient by lazy {
        RetrofitClient()
    }

    // API сервис
    val quoteApiService: QuoteApiService by lazy {
        retrofitClient.quoteApiService
    }

    // Remote Data Source
    private val quoteRemoteDataSource: QuoteRemoteDataSource by lazy {
        QuoteRemoteDataSource(quoteApiService)
    }

    // Repository
    val quoteRepository: QuoteRepository by lazy {
        QuoteRepositoryImpl(quoteRemoteDataSource)
    }

    // UseCase
    val getQuotesUseCase: GetQuotesUseCase by lazy {
        GetQuotesUseCase(quoteRepository)
    }
}

