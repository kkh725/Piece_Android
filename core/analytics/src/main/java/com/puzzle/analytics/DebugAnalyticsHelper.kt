package com.puzzle.analytics

import android.util.Log
import javax.inject.Inject

class DebugAnalyticsHelper @Inject constructor(
    private var userId: String = "",
) : AnalyticsHelper() {
    val stackedAnalytics = mutableListOf<Triple<Long, String, AnalyticsEvent>>()

    override fun logEvent(event: AnalyticsEvent) {
        val timestamp = System.currentTimeMillis()
        Log.d("DebugAnalyticsHelper", "[$timestamp] userId=$userId, event=$event")
        stackedAnalytics.add(Triple(timestamp, userId, event))
    }

    override fun setUserId(userId: String?) {
        this.userId = userId ?: ""
        Log.d("DebugAnalyticsHelper", "setUserId 호출 : ${this.userId}")
    }
}
