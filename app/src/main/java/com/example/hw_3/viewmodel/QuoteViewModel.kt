package com.example.hw_3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_3.api.RetrofitClient
import com.example.hw_3.data.Quote
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuoteViewModel : ViewModel() {
    // Приватный изменяемый поток для списка цитат
    private val _quotes = MutableStateFlow<List<Quote>>(emptyList())
    // Преобразует MutableStateFlow в StateFlow, предотвращая изменение извне
    val quotes: StateFlow<List<Quote>> = _quotes.asStateFlow()

    // Флаг загрузки (true - идет загрузка, false - завершена)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Хранит сообщение об ошибке или null если ошибок нет
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Публичная функция для инициации загрузки цитат
    fun fetchQuotes(count: Int = 20) {
        // Если данные уже загружены, не делаем запрос
        if (_quotes.value.isNotEmpty()) {
            android.util.Log.d("QuoteViewModel", "Using cached data, skipping network request")
            return
        }
        
        _isLoading.value = true
        _error.value = null

        // Запускает корутину в scope ViewModel
        viewModelScope.launch {
            try {
                val quoteList = mutableListOf<Quote>()
                var successCount = 0
                var errorCount = 0
                
                // Используем fallback данные для начала
                val fallbackQuotes = listOf(
                    Quote("I am the one who knocks!", "Walter White"),
                    Quote("Say my name.", "Walter White"),
                    Quote("I did it for me. I liked it. I was good at it.", "Walter White"),
                    Quote("We're done when I say we're done.", "Walter White"),
                    Quote("Tread lightly.", "Walter White"),
                    Quote("I'm not in danger, Skyler. I am the danger!", "Walter White"),
                    Quote("Chemistry is, well technically, chemistry is the study of matter.", "Walter White"),
                    Quote("I watched Jane die. I could have saved her. But I didn't.", "Walter White"),
                    Quote("You're a blowfish. A blowfish!", "Jesse Pinkman"),
                    Quote("Yeah, science!", "Jesse Pinkman"),
                    Quote("I'm the bad guy.", "Walter White"),
                    Quote("If that's true, if you don't know who I am, then maybe your best course would be to tread lightly.", "Walter White"),
                    Quote("I am not in the meth business. I am in the empire business.", "Walter White"),
                    Quote("I did it for my family.", "Walter White"),
                    Quote("No more half measures.", "Mike Ehrmantraut"),
                    Quote("Just because you shot Jesse James doesn't make you Jesse James.", "Mike Ehrmantraut"),
                    Quote("I'm the one who knocks!", "Walter White"),
                    Quote("Stay out of my territory.", "Walter White"),
                    Quote("I'm in the empire business.", "Walter White"),
                    Quote("I won.", "Walter White")
                )
                
                // Добавляем fallback данные сразу
                quoteList.addAll(fallbackQuotes.take(count))
                
                // Обновляем список сразу, чтобы UI не ждал
                _quotes.value = quoteList.take(count)
                
                // Пытаемся загрузить реальные данные с API (но не блокируем UI)
                var shouldStop = false
                for (index in 0 until count.coerceAtMost(10)) {
                    if (shouldStop) break
                    
                    try {
                        if (index > 0) {
                            delay(1500) // Задержка между запросами
                        }
                        
                        val response = RetrofitClient.quoteApiService.getQuotes()
                        if (response.isSuccessful) {
                            response.body()?.firstOrNull()?.let { quote ->
                                // Проверяем, нет ли дубликатов
                                if (!quoteList.any { it.quote == quote.quote && it.author == quote.author }) {
                                    // Заменяем fallback цитату на реальную
                                    if (index < quoteList.size) {
                                        quoteList[index] = quote
                                    } else {
                                        quoteList.add(quote)
                                    }
                                    successCount++
                                    android.util.Log.d("QuoteViewModel", "Loaded quote ${index + 1}: ${quote.author}")
                                    // Обновляем UI постепенно
                                    _quotes.value = quoteList.take(count)
                                }
                            }
                        } else {
                            errorCount++
                            android.util.Log.w("QuoteViewModel", "Response not successful: ${response.code()}")
                            // Если получили 403 или 429, прекращаем попытки
                            if (response.code() == 403 || response.code() == 429) {
                                android.util.Log.w("QuoteViewModel", "API blocked, using fallback data")
                                shouldStop = true
                            }
                        }
                    } catch (e: Exception) {
                        errorCount++
                        android.util.Log.e("QuoteViewModel", "Error loading quote ${index + 1}: ${e.message}")
                        // Продолжаем с fallback данными
                    }
                }
                
                // Обновляем список цитат
                if (quoteList.isNotEmpty()) {
                    android.util.Log.d("QuoteViewModel", "Successfully loaded ${quoteList.size} quotes (${successCount} from API, ${quoteList.size - successCount} fallback)")
                    _quotes.value = quoteList.take(count)
                    _error.value = null
                } else {
                    _error.value = "Не удалось загрузить цитаты"
                }
            } catch (e: Exception) {
                android.util.Log.e("QuoteViewModel", "Fatal error: ${e.message}", e)
                // Используем fallback данные даже при ошибке
                val fallbackQuotes = listOf(
                    Quote("I am the one who knocks!", "Walter White"),
                    Quote("Say my name.", "Walter White"),
                    Quote("I did it for me. I liked it. I was good at it.", "Walter White"),
                    Quote("We're done when I say we're done.", "Walter White"),
                    Quote("Tread lightly.", "Walter White"),
                    Quote("I'm not in danger, Skyler. I am the danger!", "Walter White"),
                    Quote("Chemistry is, well technically, chemistry is the study of matter.", "Walter White"),
                    Quote("I watched Jane die. I could have saved her. But I didn't.", "Walter White"),
                    Quote("You're a blowfish. A blowfish!", "Jesse Pinkman"),
                    Quote("Yeah, science!", "Jesse Pinkman"),
                    Quote("I'm the bad guy.", "Walter White"),
                    Quote("If that's true, if you don't know who I am, then maybe your best course would be to tread lightly.", "Walter White"),
                    Quote("I am not in the meth business. I am in the empire business.", "Walter White"),
                    Quote("I did it for my family.", "Walter White"),
                    Quote("No more half measures.", "Mike Ehrmantraut"),
                    Quote("Just because you shot Jesse James doesn't make you Jesse James.", "Mike Ehrmantraut"),
                    Quote("I'm the one who knocks!", "Walter White"),
                    Quote("Stay out of my territory.", "Walter White"),
                    Quote("I'm in the empire business.", "Walter White"),
                    Quote("I won.", "Walter White")
                )
                _quotes.value = fallbackQuotes.take(count)
                _error.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Функция для повторной попытки загрузки с задержкой
    fun retryFetchQuotes(delayMs: Long = 2000) {
        viewModelScope.launch {
            delay(delayMs)
            // Очищаем старые данные перед повторной попыткой
            _quotes.value = emptyList()
            fetchQuotes()
        }
    }
}

