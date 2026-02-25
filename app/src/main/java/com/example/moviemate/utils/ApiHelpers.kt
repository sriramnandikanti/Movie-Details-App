package com.example.moviemate.utils

import retrofit2.HttpException
import java.io.IOException

suspend inline fun <T> safeApiCall(block: () -> Result<T>): Result<T> = try {
    block()
} catch (e: IOException) {
    Result.NetworkError
} catch (e: HttpException) {
    Result.Error(message = e.message(), code = e.code(), throwable = e)
} catch (e: Throwable) {
    Result.Error(message = e.message ?: "Unknown error", throwable = e)
}
