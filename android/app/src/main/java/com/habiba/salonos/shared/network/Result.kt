package com.habiba.salonos.shared.network

/**
 * A generic sealed interface to represent the result of an operation.
 * Used across the architecture to wrap data, errors, and loading states.
 */
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Throwable, val message: String? = null) : Result<Nothing>
    data object Loading : Result<Nothing>
}
