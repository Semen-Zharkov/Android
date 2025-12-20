package com.example.hw_3.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteQuote::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteQuoteDao(): FavoriteQuoteDao

    companion object {
        const val DATABASE_NAME = "quotes_database"
    }
}
