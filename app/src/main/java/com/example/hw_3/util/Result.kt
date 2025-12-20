package com.example.hw_3.util

/**
 * Обертка для результата операции, которая может быть успешной или содержать ошибку
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable, val message: String? = null) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

