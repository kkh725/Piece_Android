package com.puzzle.testing.domain.model.timer

import com.puzzle.domain.model.timer.Timer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SpyTimer : Timer {

    var startTimerCallCount: Int = 0
        private set

    override fun startTimer(durationInSec: Long): Flow<Long> {
        startTimerCallCount++

        return flow { emit(0L) }
    }
}
