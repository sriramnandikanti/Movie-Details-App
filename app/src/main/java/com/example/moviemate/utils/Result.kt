package com.example.moviemate.utils

sealed class Result<out T> {
    data class Success<T>(val data: T): Result<T>()
    data class Error(val message: String, val code: Int? = null, val throwable: Throwable? = null): Result<Nothing>()
    data object NetworkError: Result<Nothing>()
    data object Empty: Result<Nothing>()
}
