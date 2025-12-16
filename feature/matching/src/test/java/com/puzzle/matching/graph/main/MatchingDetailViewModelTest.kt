package com.puzzle.matching.graph.main

import androidx.lifecycle.SavedStateHandle
import com.puzzle.common.event.EventHelper
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.matching.graph.detail.MatchingDetailViewModel
import com.puzzle.navigation.NavigationHelper
import com.puzzle.testing.domain.model.timer.SpyTimer
import com.puzzle.testing.domain.repository.FakeErrorRepository
import com.puzzle.testing.domain.repository.SpyMatchingRepository
import com.puzzle.testing.domain.repository.SpyMatchingRepository.Companion.DUMMY_OPPONENT_PROFILE
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchingDetailViewModelTest {


    private lateinit var viewModel: MatchingDetailViewModel
    private lateinit var matchingRepository: SpyMatchingRepository
    private lateinit var errorHelper: ErrorHelper
    private lateinit var timer: SpyTimer
    private val testDispatcher = UnconfinedTestDispatcher()

    private val matchId = 100

    @BeforeEach
    fun setUp() {
        matchingRepository = SpyMatchingRepository()
        timer = SpyTimer()
        errorHelper = ErrorHelper(FakeErrorRepository())

        val savedStateHandle = SavedStateHandle(
            mapOf("matchId" to matchId)
        )

        matchingRepository.setOpponentProfile(DUMMY_OPPONENT_PROFILE)

        viewModel = MatchingDetailViewModel(
            matchingRepository = matchingRepository,
            navigationHelper = NavigationHelper(),
            eventHelper = EventHelper(),
            errorHelper = errorHelper,
            timer = timer,
            savedStateHandle = savedStateHandle
        )

        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun 상대_프로필_데이터를_받아오면_매칭_타이머가_실행된다() = runTest(testDispatcher) {
        // given / when: in setup()
        testDispatcher.scheduler.advanceUntilIdle()

        // then
        val state = viewModel.state.value

        Assertions.assertFalse(state.isLoading)
        Assertions.assertEquals(DUMMY_OPPONENT_PROFILE, state.profile)
        Assertions.assertTrue(timer.startTimerCallCount == 1)
    }
}