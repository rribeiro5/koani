package io.github.rribeiro5.koani.util

import kotlin.coroutines.cancellation.CancellationException

internal fun <T> resultOf(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }

internal suspend fun <T> suspendResultOf(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
