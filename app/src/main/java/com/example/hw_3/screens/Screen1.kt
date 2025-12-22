package com.example.hw_3.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.hw_3.Routes
import com.example.hw_3.cache.FilterStateCache
import com.example.hw_3.data.FilterPreferencesManager
import com.example.hw_3.data.Quote
import com.example.hw_3.viewmodel.QuoteViewModel
import org.koin.core.context.GlobalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen1(
    navController: NavHostController,
    viewModel: QuoteViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    favoritesViewModel: com.example.hw_3.viewmodel.FavoritesViewModel? = null
) {
    val quotes by viewModel.quotes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val context = LocalContext.current
    val preferencesManager = remember { FilterPreferencesManager(context) }
    val savedFilters by preferencesManager.filters.collectAsState(initial = com.example.hw_3.data.QuoteFilters())
    
    // Получаем кэш состояния фильтров через DI
    val filterStateCache: FilterStateCache = remember { GlobalContext.get().get() }
    
    // Читаем состояние фильтров для реактивного обновления UI
    val hasActiveFilters = filterStateCache.hasActiveFilters
    
    var showAddToFavoritesDialog by remember { mutableStateOf(false) }
    var selectedQuote by remember { mutableStateOf<com.example.hw_3.data.Quote?>(null) }

    LaunchedEffect(Unit) {
        // Загружаем сохраненные фильтры при первом запуске
        viewModel.applyFilters(savedFilters)
        filterStateCache.updateFilterState(savedFilters)
        // Загружаем данные только если их нет
        if (quotes.isEmpty()) {
            viewModel.fetchQuotes(20) // Загружаем 20 цитат
        }
    }
    
    // Применяем фильтры при их изменении
    LaunchedEffect(savedFilters) {
        viewModel.applyFilters(savedFilters)
        filterStateCache.updateFilterState(savedFilters)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "💬 Цитаты Breaking Bad",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                // Бейдж, показывающий, что фильтры применены
                if (hasActiveFilters) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Badge {
                        Text(
                            text = "Фильтр",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            
            Box {
                IconButton(
                    onClick = {
                        navController.navigate(Routes.FilterScreen.route)
                    },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Фильтры"
                    )
                }
                
                // Бейдж на иконке фильтра
                if (hasActiveFilters) {
                    Badge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Загрузка цитат...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else if (error != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { 
                        if (error!!.contains("429") || error!!.contains("много запросов") || error!!.contains("секунд")) {
                            viewModel.retryFetchQuotes(30000)
                        } else {
                            viewModel.fetchQuotes()
                        }
                    }) {
                        Text("Попробовать снова")
                    }
                    if (error!!.contains("429") || error!!.contains("много запросов") || error!!.contains("секунд")) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⏱ Подождите 30 секунд перед следующей попыткой",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (quotes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Нет цитат",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.fetchQuotes() }) {
                        Text("Загрузить цитаты")
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(quotes) { index, quote ->
                    QuoteItem(
                        quote = quote,
                        index = index,
                        isFavorite = false,
                        onQuoteClick = {
                            navController.navigate(Routes.QuoteDetail.createRoute(index))
                        },
                        onFavoriteClick = null,
                        onLongPress = {
                            // Показываем диалог для добавления в избранное
                            showAddToFavoritesDialog = true
                            selectedQuote = quote
                        }
                    )
                }
            }
        }
        
        // Диалог добавления в избранное
        if (showAddToFavoritesDialog && selectedQuote != null && favoritesViewModel != null) {
            AddToFavoritesDialog(
                quote = selectedQuote!!,
                onDismiss = { 
                    showAddToFavoritesDialog = false
                    selectedQuote = null
                },
                onConfirm = {
                    favoritesViewModel.addToFavorites(selectedQuote!!.quote, selectedQuote!!.author)
                    showAddToFavoritesDialog = false
                    selectedQuote = null
                }
            )
        }
    }
}

@Composable
fun AddToFavoritesDialog(
    quote: Quote,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить в избранное?") },
        text = {
            Column {
                Text(
                    text = "\"${quote.quote}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "— ${quote.author}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteItem(
    quote: Quote, 
    index: Int, 
    isFavorite: Boolean = false,
    onQuoteClick: () -> Unit,
    onFavoriteClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onLongPress != null) {
                    Modifier
                        .pointerInput(quote) {
                            detectTapGestures(
                                onTap = { onQuoteClick() },
                                onLongPress = { onLongPress() }
                            )
                        }
                } else {
                    Modifier.clickable(onClick = onQuoteClick)
                }
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE0B2)) // Светло-оранжевый цвет
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "\"${quote.quote}\"",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "— ${quote.author}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onFavoriteClick != null) {
                        IconButton(
                            onClick = onFavoriteClick,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isFavorite) "Удалить из избранного" else "Добавить в избранное",
                                tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "#${index + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
