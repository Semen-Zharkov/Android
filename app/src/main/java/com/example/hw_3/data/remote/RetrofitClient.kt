package com.example.hw_3.data.remote

import com.example.hw_3.api.OkHttpClientProvider
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Клиент Retrofit для работы с API
 */
class RetrofitClient {
    // Используем оригинальный API Breaking Bad
    private val BASE_URL = "https://api.breakingbadquotes.xyz/v1/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(OkHttpClientProvider.client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val quoteApiService: QuoteApiService by lazy {
        retrofit.create(QuoteApiService::class.java)
    }
}

