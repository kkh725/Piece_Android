package com.puzzle.network.source.error

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject

class ErrorDataSourceImpl @Inject constructor(
    private val firebaseCrashlytics: FirebaseCrashlytics,
) : ErrorDataSource {
    override suspend fun logError(exception: Throwable) {
        Log.e("test", exception.stackTraceToString())
        firebaseCrashlytics.recordException(exception)
    }

    override suspend fun setUserId(userId: String) {
        firebaseCrashlytics.setUserId(userId)
    }

    override suspend fun clearUserId() {
        firebaseCrashlytics.setUserId("")
    }
}
