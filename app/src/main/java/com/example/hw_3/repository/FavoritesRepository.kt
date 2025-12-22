package com.example.hw_3.repository

import com.example.hw_3.data.FavoriteQuote
import com.example.hw_3.data.FavoriteQuoteDao
import kotlinx.coroutines.flow.Flow

class FavoritesRepository(private val favoriteQuoteDao: FavoriteQuoteDao) {
    fun getAllFavorites(): Flow<List<FavoriteQuote>> = favoriteQuoteDao.getAllFavorites()

    suspend fun isFavorite(quote: String, author: String): Boolean {
        return favoriteQuoteDao.isFavorite(quote, author)
    }

    suspend fun addToFavorites(quote: String, author: String) {
        favoriteQuoteDao.insertFavorite(FavoriteQuote(quote = quote, author = author))
    }

    suspend fun removeFromFavorites(quote: String, author: String) {
        favoriteQuoteDao.deleteByQuoteAndAuthor(quote, author)
    }

    suspend fun toggleFavorite(quote: String, author: String): Boolean {
        val isFavorite = isFavorite(quote, author)
        if (isFavorite) {
            removeFromFavorites(quote, author)
        } else {
            addToFavorites(quote, author)
        }
        return !isFavorite
    }
}
