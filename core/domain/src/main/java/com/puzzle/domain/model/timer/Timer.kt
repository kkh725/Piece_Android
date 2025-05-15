package com.puzzle.domain.model.timer

import kotlinx.coroutines.flow.Flow

interface Timer {
    fun startTimer(durationInSec: Long = DEFAULT_DURATION_IN_SEC): Flow<Long>

    companion object {
        const val DEFAULT_DURATION_IN_SEC = 300L
        const val TIMEOUT_FLAG = -1L
        const val TICK_INTERVAL = 1000L
    }
}
