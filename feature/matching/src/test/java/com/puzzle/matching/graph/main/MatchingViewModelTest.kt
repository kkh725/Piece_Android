package com.puzzle.matching.graph.main

import com.puzzle.billing.testing.FakeBillingHelper
import com.puzzle.common.event.EventHelper
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.user.ProfileStatus
import com.puzzle.domain.model.user.UserRole
import com.puzzle.navigation.NavigationHelper
import com.puzzle.testing.domain.model.match.MockMatchInfo
import com.puzzle.testing.domain.model.timer.SpyTimer
import com.puzzle.testing.domain.model.user.MockUserInfo
import com.puzzle.testing.domain.repository.FakeErrorRepository
import com.puzzle.testing.domain.repository.FakeNotificationRepository
import com.puzzle.testing.domain.repository.FakeUserRepository
import com.puzzle.testing.domain.repository.SpyMatchingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.EnumSource

@OptIn(ExperimentalCoroutinesApi::class)
class MatchingViewModelTest {

    private lateinit var viewModel: MatchingViewModel
    private lateinit var matchingRepository: SpyMatchingRepository
    private lateinit var userRepository: FakeUserRepository
    private lateinit var notificationRepository: FakeNotificationRepository
    private lateinit var timer: SpyTimer
    private lateinit var errorHelper: ErrorHelper
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeEach
    fun setUp() {
        matchingRepository = SpyMatchingRepository()
        userRepository = FakeUserRepository()
        notificationRepository = FakeNotificationRepository()
        timer = SpyTimer()
        errorHelper = ErrorHelper(FakeErrorRepository())
        viewModel = MatchingViewModel(
            matchingRepository = matchingRepository,
            userRepository = userRepository,
            notificationRepository = notificationRepository,
            timer = timer,
            errorHelper = errorHelper,
            eventHelper = EventHelper(),
            navigationHelper = NavigationHelper(),
            dispatcher = testDispatcher,
            billingHelper = FakeBillingHelper(),
        )
    }

    @ParameterizedTest
    @CsvSource(
        "BANNED,APPROVED",
        "USER,REJECTED"
    )
    fun `UserRole이 BANNED이거나 ProfileStatus가 REJECTED인 경우 타이머는 실행되지 않는다`(
        roleString: String,
        profileStatusString: String
    ) = runTest(testDispatcher) {
        // given
        val userInfo = MockUserInfo.default(
            userRole = UserRole.valueOf(roleString),
            profileStatus = ProfileStatus.valueOf(profileStatusString)
        )
        userRepository.setUserInfo(userInfo)

        // MatchInfo가 있어도 위 조건(BANNED/REJECTED)이면 getMatchInfoList까지 도달 못함
        matchingRepository.setMatchInfoListResult(listOf(MockMatchInfo.default()))

        // when
        viewModel.fetchMatchInfo()

        // then
        assertEquals(0, timer.startTimerCallCount)
    }

    @ParameterizedTest
    @EnumSource(value = MatchStatus::class)
    fun `ProfileStatus가 APPROVED일 경우 상태에 따라 타이머 실행 여부가 결정된다`(matchStatus: MatchStatus) =
        runTest(testDispatcher) {
            // given
            val userInfo = MockUserInfo.default(
                profileStatus = ProfileStatus.APPROVED,
                userRole = UserRole.USER
            )
            userRepository.setUserInfo(userInfo)

            // 4개의 매칭 데이터를 넣음
            val matchData = listOf(
                MockMatchInfo.default(
                    matchId = 1,
                    matchStatus = matchStatus,
                    matchType = MatchType.BASIC
                ),
                MockMatchInfo.default(
                    matchId = 2,
                    matchStatus = matchStatus,
                    matchType = MatchType.AUTO
                ),
                MockMatchInfo.default(
                    matchId = 3,
                    matchStatus = matchStatus,
                    matchType = MatchType.TRIAL
                ),
                MockMatchInfo.default(
                    matchId = 4,
                    matchStatus = matchStatus,
                    matchType = MatchType.PREMIUM
                )
            )
            matchingRepository.setMatchInfoListResult(matchData)

            // when
            viewModel.fetchMatchInfo()
            advanceUntilIdle()

            // then
            val expectedCount = if (matchStatus == MatchStatus.REFUSED) 0 else 4

            assertEquals(
                expectedCount,
                timer.startTimerCallCount,
                "MatchStatus가 ${matchStatus}일 때는 타이머가 ${expectedCount}번 실행되어야 합니다."
            )
        }

//    @Test
//    fun `매칭 정보를 조회했을 때, 상대방이 회원탈퇴를 했거나 첫 가입이후 10시 이전이면 타이머가 실행된다`() =
//        runTest(testDispatcher) {
//            // given
//            val userInfo = MockUserInfo.default()
//            userRepository.setUserInfo(userInfo)
//            val notFoundError = HttpResponseException(
//                HttpResponseStatus.NotFound,
//                PieceErrorCode.NOTFOUND_USER
//            )
//            matchingRepository.setMatchInfoErrorFlag(true)
//
//            // when
//            viewModel.initMatchInfo()
//            advanceUntilIdle()
//
//            // then
//            assertEquals(1, timer.startTimerCallCount)
//        }
}
