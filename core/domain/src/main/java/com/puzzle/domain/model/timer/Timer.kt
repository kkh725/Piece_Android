package com.puzzle.domain.model.timer

import com.puzzle.domain.model.timer.TimerImpl.Companion.DEFAULT_DURATION_IN_SEC
import kotlinx.coroutines.flow.Flow

interface Timer {
    fun startTimer(durationInSec: Long = DEFAULT_DURATION_IN_SEC): Flow<Long>
}
