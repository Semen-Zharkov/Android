package com.example.hw_3.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteQuoteDao {
    @Query("SELECT * FROM favorite_quotes ORDER BY id DESC")
    fun getAllFavorites(): Flow<List<FavoriteQuote>>

    @Query("SELECT * FROM favorite_quotes WHERE quote = :quote AND author = :author LIMIT 1")
    suspend fun getFavorite(quote: String, author: String): FavoriteQuote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favoriteQuote: FavoriteQuote)

    @Delete
    suspend fun deleteFavorite(favoriteQuote: FavoriteQuote)

    @Query("DELETE FROM favorite_quotes WHERE quote = :quote AND author = :author")
    suspend fun deleteByQuoteAndAuthor(quote: String, author: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_quotes WHERE quote = :quote AND author = :author)")
    suspend fun isFavorite(quote: String, author: String): Boolean
}
