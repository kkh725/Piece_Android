package com.puzzle.domain.model.timer

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TimerImpl @Inject constructor() : Timer {
    override fun startTimer(durationInSec: Long): Flow<Long> = flow {
        var remainingTime = durationInSec

        while (remainingTime > 0) {
            emit(remainingTime)
            delay(TICK_INTERVAL)
            remainingTime--
        }

        emit(TIMEOUT_FLAG) // 타이머 만료를 나타내는 플래그를 방출
    }

    companion object {
        const val DEFAULT_DURATION_IN_SEC = 300L
        const val TIMEOUT_FLAG = -1L
        private const val TICK_INTERVAL = 1000L
    }
}
