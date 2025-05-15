package com.puzzle.domain.model.timer

import com.puzzle.domain.model.timer.Timer.Companion.TICK_INTERVAL
import com.puzzle.domain.model.timer.Timer.Companion.TIMEOUT_FLAG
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
}
