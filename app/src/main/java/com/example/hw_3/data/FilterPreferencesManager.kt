package com.example.hw_3.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_preferences")

class FilterPreferencesManager(private val context: Context) {
    companion object {
        private val AUTHOR_FILTER_KEY = stringPreferencesKey("author_filter")
        private val QUOTE_TEXT_FILTER_KEY = stringPreferencesKey("quote_text_filter")
        private val SHOW_ONLY_LONG_QUOTES_KEY = booleanPreferencesKey("show_only_long_quotes")
    }

    val filters: Flow<QuoteFilters> = context.dataStore.data.map { preferences ->
        QuoteFilters(
            authorFilter = preferences[AUTHOR_FILTER_KEY] ?: "",
            quoteTextFilter = preferences[QUOTE_TEXT_FILTER_KEY] ?: "",
            showOnlyLongQuotes = preferences[SHOW_ONLY_LONG_QUOTES_KEY] ?: false
        )
    }

    suspend fun saveFilters(filters: QuoteFilters) {
        context.dataStore.edit { preferences ->
            preferences[AUTHOR_FILTER_KEY] = filters.authorFilter
            preferences[QUOTE_TEXT_FILTER_KEY] = filters.quoteTextFilter
            preferences[SHOW_ONLY_LONG_QUOTES_KEY] = filters.showOnlyLongQuotes
        }
    }

    suspend fun clearFilters() {
        context.dataStore.edit { preferences ->
            preferences.remove(AUTHOR_FILTER_KEY)
            preferences.remove(QUOTE_TEXT_FILTER_KEY)
            preferences.remove(SHOW_ONLY_LONG_QUOTES_KEY)
        }
    }
}
