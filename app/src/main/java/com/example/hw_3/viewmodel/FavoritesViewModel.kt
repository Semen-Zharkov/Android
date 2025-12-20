package com.example.hw_3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_3.data.FavoriteQuote
import com.example.hw_3.data.Quote
import com.example.hw_3.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    val favorites: StateFlow<List<FavoriteQuote>> = favoritesRepository.getAllFavorites()
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isFavoriteMap = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val isFavoriteMap: StateFlow<Map<String, Boolean>> = _isFavoriteMap.asStateFlow()

    init {
        // Загружаем статус избранного для всех цитат
        viewModelScope.launch {
            favorites.value.forEach { favorite ->
                val key = "${favorite.quote}|${favorite.author}"
                _isFavoriteMap.value = _isFavoriteMap.value + (key to true)
            }
        }
    }

    suspend fun isFavorite(quote: String, author: String): Boolean {
        return favoritesRepository.isFavorite(quote, author)
    }

    fun toggleFavorite(quote: String, author: String) {
        viewModelScope.launch {
            val isNowFavorite = favoritesRepository.toggleFavorite(quote, author)
            val key = "${quote}|${author}"
            _isFavoriteMap.value = _isFavoriteMap.value + (key to isNowFavorite)
        }
    }

    fun addToFavorites(quote: String, author: String) {
        viewModelScope.launch {
            favoritesRepository.addToFavorites(quote, author)
            val key = "${quote}|${author}"
            _isFavoriteMap.value = _isFavoriteMap.value + (key to true)
        }
    }

    fun removeFromFavorites(quote: String, author: String) {
        viewModelScope.launch {
            favoritesRepository.removeFromFavorites(quote, author)
            val key = "${quote}|${author}"
            _isFavoriteMap.value = _isFavoriteMap.value + (key to false)
        }
    }

    // Конвертируем FavoriteQuote в Quote для отображения
    fun FavoriteQuote.toQuote(): Quote {
        return Quote(quote = this.quote, author = this.author)
    }
}
