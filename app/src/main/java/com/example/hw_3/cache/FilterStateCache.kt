package com.example.hw_3.cache

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.hw_3.data.QuoteFilters

/**
 * Класс-кэш для хранения информации о состоянии фильтров.
 * Используется для отображения бейджа о применении фильтров.
 * Данные хранятся только в памяти и не сохраняются долгосрочно.
 */
class FilterStateCache {
    var hasActiveFilters by mutableStateOf(false)
        private set

    /**
     * Обновляет состояние кэша на основе текущих фильтров
     */
    fun updateFilterState(filters: QuoteFilters) {
        hasActiveFilters = !filters.isEmpty()
    }

    /**
     * Сбрасывает состояние фильтров
     */
    fun resetFilterState() {
        hasActiveFilters = false
    }
}
