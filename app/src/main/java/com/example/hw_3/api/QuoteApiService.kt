package com.example.hw_3.api

import com.example.hw_3.data.Quote
import retrofit2.Response
import retrofit2.http.GET

interface QuoteApiService {
    @GET("quotes")
    suspend fun getQuotes(): Response<List<Quote>>
}

