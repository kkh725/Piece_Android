package com.puzzle.domain.model

import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.model.timer.Timer.Companion.TIMEOUT_FLAG
import com.puzzle.domain.model.timer.TimerImpl
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TimerTest {

    private lateinit var timer: Timer

    @BeforeEach
    fun setUp() {
        timer = TimerImpl()
    }

    @Test
    fun `타이머는 1초마다 남은 시간을 방출한다`() = runTest {
        // when
        val flow = timer.startTimer(5)

        // then
        val expected = listOf(5, 4, 3, 2, 1, TIMEOUT_FLAG)
        val actual = flow.toList()
        Assertions.assertEquals(expected, actual)
    }

    @Test
    fun `시간이 완료되면 타이머가 완료되었음을 나타내는 플래그를 방출한다`() = runTest {
        // when
        val flow = timer.startTimer(1)

        // then
        val expected = listOf(1, TIMEOUT_FLAG)
        val actual = flow.toList()
        Assertions.assertEquals(expected, actual)
    }
}
