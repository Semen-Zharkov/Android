package com.example.hw_3.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hw_3.di.AppModule

/**
 * Фабрика для создания QuoteViewModel
 */
class QuoteViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuoteViewModel::class.java)) {
            return QuoteViewModel(AppModule.getQuotesUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

