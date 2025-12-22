package com.example.hw_3.di

import android.content.Context
import com.example.hw_3.cache.FilterStateCache
import com.example.hw_3.database.QuoteDatabase
import com.example.hw_3.repository.FavoritesRepository
import com.example.hw_3.repository.ProfileRepository
import com.example.hw_3.viewmodel.FavoritesViewModel
import com.example.hw_3.viewmodel.QuoteViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    // База данных - используем lazy для отложенной инициализации
    single<com.example.hw_3.data.AppDatabase>(createdAtStart = false) { 
        QuoteDatabase.getDatabase(androidContext()) 
    }
    single(createdAtStart = false) { 
        get<com.example.hw_3.data.AppDatabase>().favoriteQuoteDao() 
    }
    
    // Repository - отложенная инициализация
    single(createdAtStart = false) { FavoritesRepository(get()) }
    
    // Profile Repository
    single { ProfileRepository(androidContext()) }
    
    // Кэш для состояния фильтров (singleton для общего доступа)
    single { FilterStateCache() }
}
