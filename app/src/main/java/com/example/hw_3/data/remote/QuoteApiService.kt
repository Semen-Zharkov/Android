package com.example.hw_3.data.remote

import com.example.hw_3.data.remote.dto.QuoteDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API сервис для работы с цитатами Breaking Bad
 */
interface QuoteApiService {
    /**
     * Получить одну цитату
     * API возвращает массив с одной цитатой
     * @return Response со списком цитат (обычно одна цитата)
     */
    @GET("quotes")
    suspend fun getQuote(): Response<List<QuoteDto>>
}

