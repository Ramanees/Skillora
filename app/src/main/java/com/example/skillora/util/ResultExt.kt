// File: ResultExt.kt
package com.example.skillora

import retrofit2.Response

// Wrapper to represent API call results
sealed class ApiResult<out T> {
    // Success case
    data class Success<T>(val data: T) : ApiResult<T>()
    // ❗ Add the Error class here
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

/**
 * A safe wrapper to call retrofit suspend functions.
 */
suspend fun <T> safeApiCall(block: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = block()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(body)
            } else {
                ApiResult.Error("Empty response body", response.code())
            }
        } else {
            ApiResult.Error("HTTP ${response.code()}: ${response.message()}", response.code())
        }
    } catch (e: Exception) {
        ApiResult.Error(e.localizedMessage ?: "Unknown error")
    }
}
