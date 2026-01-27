package com.puzzle.common

import kotlin.coroutines.cancellation.CancellationException

suspend inline fun <T, R> T.suspendRunCatching(crossinline block: suspend T.() -> R): Result<R> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        Result.failure(t)
    }

inline fun <T> Result<T>.finally(action: () -> Unit): Result<T> =
    try {
        this
    } finally {
        action()
    }