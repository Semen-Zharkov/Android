package com.example.hw_3.database

import android.content.Context
import androidx.room.Room
import com.example.hw_3.data.AppDatabase

object QuoteDatabase {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                AppDatabase.DATABASE_NAME
            )
            .allowMainThreadQueries() // Разрешаем выполнение запросов в главном потоке для простоты
            .fallbackToDestructiveMigration() // Упрощает миграции
            .build()
            INSTANCE = instance
            instance
        }
    }
}
