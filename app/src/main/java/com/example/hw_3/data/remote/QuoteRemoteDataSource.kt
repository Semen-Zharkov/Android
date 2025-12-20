package com.example.hw_3.data.remote

import com.example.hw_3.data.remote.dto.QuoteDto
import com.example.hw_3.util.Result
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException
/**
 * Удаленный источник данных для цитат
 */
class QuoteRemoteDataSource(
    private val apiService: QuoteApiService
) {
    /**
     * Загрузить цитаты из сети
     * @param count количество цитат
     * @return Result с данными или ошибкой
     */
    suspend fun getQuotes(count: Int): Result<List<QuoteDto>> {
        return try {
            val allQuotes = mutableListOf<QuoteDto>()
            
            // Пытаемся загрузить данные с повторными попытками при ошибке 403
            val maxAttempts = 3
            var attempt = 0
            var lastError: HttpException? = null
            
            while (attempt < maxAttempts && allQuotes.size < count) {
                attempt++
                
                // Экспоненциальная задержка между попытками
                if (attempt > 1) {
                    val delayMs = (1000L * attempt * attempt).coerceAtMost(10000) // Максимум 10 секунд
                    delay(delayMs)
                }
                
                try {
                    val response = apiService.getQuote()
                    
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.isNotEmpty()) {
                            val newQuote = body.first()
                            // Добавляем только уникальные цитаты
                            if (!allQuotes.any { it.quote == newQuote.quote && it.author == newQuote.author }) {
                                allQuotes.add(newQuote)
                            }
                            // Если получили успешный ответ, сбрасываем счетчик попыток для следующего запроса
                            attempt = 0
                            // Задержка перед следующим запросом
                            if (allQuotes.size < count) {
                                delay(2000)
                            }
                        }
                    } else {
                        // Если получили 403 или 429, сохраняем ошибку и пробуем еще раз
                        if (response.code() == 403 || response.code() == 429) {
                            lastError = HttpException(response)
                            // Если это последняя попытка, возвращаем ошибку
                            if (attempt >= maxAttempts) {
                                if (allQuotes.isNotEmpty()) {
                                    return Result.Success(allQuotes)
                                }
                                return Result.Error(
                                    exception = lastError,
                                    message = when (response.code()) {
                                        403 -> "Доступ запрещен. API временно заблокирован. Попробуйте позже."
                                        429 -> "Слишком много запросов. Попробуйте позже."
                                        else -> "Ошибка загрузки данных: ${response.code()}"
                                    }
                                )
                            }
                            // Продолжаем попытки
                            continue
                        } else {
                            // Для других ошибок прекращаем
                            if (allQuotes.isNotEmpty()) {
                                break
                            }
                            return Result.Error(
                                exception = HttpException(response),
                                message = "Ошибка загрузки данных: ${response.code()}"
                            )
                        }
                    }
                } catch (e: HttpException) {
                    // Если это HTTP ошибка 403 или 429, пробуем еще раз
                    if (e.code() == 403 || e.code() == 429) {
                        lastError = e
                        if (attempt >= maxAttempts) {
                            if (allQuotes.isNotEmpty()) {
                                return Result.Success(allQuotes)
                            }
                            return Result.Error(
                                exception = e,
                                message = when (e.code()) {
                                    403 -> "Доступ запрещен. API временно заблокирован. Попробуйте позже."
                                    429 -> "Слишком много запросов. Попробуйте позже."
                                    else -> "Ошибка загрузки данных: ${e.code()}"
                                }
                            )
                        }
                        continue
                    }
                    throw e
                }
            }
            
            if (allQuotes.isNotEmpty()) {
                Result.Success(allQuotes)
            } else {
                // Если не удалось загрузить данные, возвращаем ошибку
                Result.Error(
                    exception = IOException("No quotes received"),
                    message = "Не удалось загрузить цитаты. Проверьте подключение к интернету."
                )
            }
        } catch (e: IOException) {
            // При ошибке сети (нет интернета) возвращаем ошибку
            Result.Error(
                exception = e,
                message = "Ошибка сети. Проверьте подключение к интернету."
            )
        } catch (e: HttpException) {
            // При HTTP ошибке возвращаем ошибку
            Result.Error(
                exception = e,
                message = when (e.code()) {
                    403 -> "Доступ запрещен. API временно заблокирован. Подождите 1-2 минуты и попробуйте снова."
                    429 -> "Слишком много запросов. Подождите немного и попробуйте снова."
                    404 -> "Ресурс не найден"
                    500 -> "Ошибка сервера"
                    else -> "HTTP ошибка: ${e.code()}"
                }
            )
        } catch (e: Exception) {
            // При любой другой ошибке возвращаем ошибку
            Result.Error(
                exception = e,
                message = "Неизвестная ошибка: ${e.message ?: "Попробуйте позже"}"
            )
        }
    }
}

