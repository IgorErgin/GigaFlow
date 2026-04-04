package com.github.igorergin.gigaflow.core.common.result

import kotlin.coroutines.cancellation.CancellationException

sealed interface DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>
    data class Error(val exception: Throwable) : DataResult<Nothing>
    object Loading : DataResult<Nothing>
}

inline fun <T> safeCall(block: () -> T): DataResult<T> {
    return try {
        DataResult.Success(block())
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        DataResult.Error(e)
    }

}