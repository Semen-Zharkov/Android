package com.example.hw_3.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_3.domain.usecase.GetQuotesUseCase
import com.example.hw_3.presentation.ui.state.QuoteUiState
import com.example.hw_3.util.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
/**
 * ViewModel для управления состоянием цитат
 */
class QuoteViewModel(
    private val getQuotesUseCase: GetQuotesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<QuoteUiState>(QuoteUiState.initial())
    val uiState: StateFlow<QuoteUiState> = _uiState.asStateFlow()
    
    // Флаг для предотвращения одновременных запросов
    private var isLoadingInProgress = false

    /**
     * Загрузить цитаты
     * @param count количество цитат для загрузки
     * @param author опциональный фильтр по автору
     */
    fun fetchQuotes(count: Int = 1, author: String? = null) {
        // Предотвращаем одновременные запросы
        if (isLoadingInProgress) {
            return
        }
        
        viewModelScope.launch {
            isLoadingInProgress = true
            try {
                // Обновляем состояние загрузки на главном потоке
                _uiState.value = QuoteUiState.loading()

                // Выполняем сетевой запрос на IO потоке
                val result = withContext(Dispatchers.IO) {
                    getQuotesUseCase(count, author)
                }

                // Обновляем UI состояние на главном потоке
                when (result) {
                    is Result.Success -> {
                        _uiState.value = QuoteUiState.success(result.data)
                    }
                    is Result.Error -> {
                        _uiState.value = QuoteUiState.error(
                            result.message ?: result.exception.message ?: "Неизвестная ошибка"
                        )
                    }
                    is Result.Loading -> {
                        _uiState.value = QuoteUiState.loading()
                    }
                }
            } finally {
                isLoadingInProgress = false
            }
        }
    }

    /**
     * Повторить загрузку
     */
    fun retry(count: Int = 1, author: String? = null) {
        fetchQuotes(count, author)
    }

    /**
     * Очистить ошибку
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

