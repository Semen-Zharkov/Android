package com.example.hw_3.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.hw_3.cache.FilterStateCache
import com.example.hw_3.data.FilterPreferencesManager
import com.example.hw_3.data.QuoteFilters
import com.example.hw_3.viewmodel.QuoteViewModel
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import androidx.compose.runtime.remember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    navController: NavHostController,
    viewModel: QuoteViewModel,
    onFiltersApplied: (QuoteFilters) -> Unit
) {
    val context = LocalContext.current
    val preferencesManager = remember { FilterPreferencesManager(context) }
    val coroutineScope = rememberCoroutineScope()
    
    // Получаем кэш состояния фильтров через DI
    val filterStateCache: FilterStateCache = remember { GlobalContext.get().get() }
    
    // Загружаем сохраненные фильтры
    val savedFilters by preferencesManager.filters.collectAsState(initial = QuoteFilters())
    
    // Получаем список доступных авторов из ViewModel
    val availableAuthors by viewModel.availableAuthors.collectAsState()
    
    var authorFilter by remember { mutableStateOf(savedFilters.authorFilter) }
    var quoteTextFilter by remember { mutableStateOf(savedFilters.quoteTextFilter) }
    var showOnlyLongQuotes by remember { mutableStateOf(savedFilters.showOnlyLongQuotes) }
    var authorDropdownExpanded by remember { mutableStateOf(false) }
    
    // Обновляем поля при изменении сохраненных фильтров
    LaunchedEffect(savedFilters) {
        authorFilter = savedFilters.authorFilter
        quoteTextFilter = savedFilters.quoteTextFilter
        showOnlyLongQuotes = savedFilters.showOnlyLongQuotes
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "⚙️ Настройки фильтрации",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Фильтр по автору - выпадающий список
        ExposedDropdownMenuBox(
            expanded = authorDropdownExpanded,
            onExpandedChange = { authorDropdownExpanded = !authorDropdownExpanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            OutlinedTextField(
                value = authorFilter,
                onValueChange = { },
                readOnly = true,
                label = { Text("Автор цитаты") },
                placeholder = { Text("Выберите автора...") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = authorDropdownExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = authorDropdownExpanded,
                onDismissRequest = { authorDropdownExpanded = false }
            ) {
                // Опция "Все авторы" для сброса фильтра
                DropdownMenuItem(
                    text = { Text("Все авторы") },
                    onClick = {
                        authorFilter = ""
                        authorDropdownExpanded = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Divider()
                // Список авторов
                availableAuthors.forEach { author ->
                    DropdownMenuItem(
                        text = { Text(author) },
                        onClick = {
                            authorFilter = author
                            authorDropdownExpanded = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Фильтр по тексту цитаты
        OutlinedTextField(
            value = quoteTextFilter,
            onValueChange = { quoteTextFilter = it },
            label = { Text("Текст цитаты") },
            placeholder = { Text("Введите часть текста...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )

        // Чекбокс для длинных цитат
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = showOnlyLongQuotes,
                onCheckedChange = { showOnlyLongQuotes = it }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Показывать только длинные цитаты (более 50 символов)",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Кнопки
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    // Очистка фильтров
                    authorFilter = ""
                    quoteTextFilter = ""
                    showOnlyLongQuotes = false
                    val emptyFilters = QuoteFilters()
                    filterStateCache.updateFilterState(emptyFilters)
                    coroutineScope.launch {
                        preferencesManager.clearFilters()
                    }
                    onFiltersApplied(emptyFilters)
                    navController.popBackStack()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Очистить")
            }

            Button(
                onClick = {
                    val filters = QuoteFilters(
                        authorFilter = authorFilter.trim(),
                        quoteTextFilter = quoteTextFilter.trim(),
                        showOnlyLongQuotes = showOnlyLongQuotes
                    )
                    filterStateCache.updateFilterState(filters)
                    coroutineScope.launch {
                        preferencesManager.saveFilters(filters)
                    }
                    onFiltersApplied(filters)
                    navController.popBackStack()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Готово")
            }
        }
    }
}
