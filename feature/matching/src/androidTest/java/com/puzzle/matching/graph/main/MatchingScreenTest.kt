package com.puzzle.matching.graph.main

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchStatus.WAITING
import com.puzzle.domain.model.user.UserRole
import com.puzzle.matching.graph.main.contract.MatchingState
import org.junit.Rule
import org.junit.Test

class MatchingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setMatchingScreenContent(state: MatchingState) {
        composeTestRule.setContent {
            PieceTheme {
                MatchingScreen(
                    state = state,
                    onButtonClick = {},
                    onMatchingDetailClick = {},
                    onCheckMyProfileClick = {},
                    onEditProfileClick = {},
                    onNotificationClick = {}
                )
            }
        }
    }

    private fun generateMatchInfo(
        matchId: Int = 1,
        matchedUserId: Int = 1,
        matchStatus: MatchStatus = WAITING,
        description: String = "Test description",
        nickname: String = "Test Nickname",
        birthYear: String = "2000",
        location: String = "Seoul",
        job: String = "Developer",
        blocked: Boolean = false,
        matchedValueCount: Int = 0,
        matchedValueList: List<String> = emptyList(),
        remainMatchingUpdateTimeInSec: Long = 0L
    ) = MatchInfo(
        matchId = matchId,
        matchedUserId = matchedUserId,
        matchStatus = matchStatus,
        description = description,
        nickname = nickname,
        birthYear = birthYear,
        location = location,
        job = job,
        blocked = blocked,
        matchedValueCount = matchedValueCount,
        matchedValueList = matchedValueList,
        remainMatchingUpdateTimeInSec = remainMatchingUpdateTimeInSec
    )

    @Test
    fun 데이터가_로딩중일때_로딩화면이_표시된다() {
        // given
        val state = MatchingState(isLoading = true)

        // when
        setMatchingScreenContent(state)

        // then: 로딩 화면(testTag "LoadingScreen")이 표시되어야 함
        composeTestRule.onNodeWithTag("LoadingScreen")
            .assertExists()
    }

    @Test
    fun 프로필을_심사받고있는_유저는_대기화면이_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.PENDING
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithTag("PendingScreen")
            .assertExists()
    }

    @Test
    fun 프로필_심사를_마쳤지만_매칭이_아직_되지_않았을_경우_대기화면이_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfo = null
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithTag("WaitingScreen")
            .assertExists()
    }

    @Test
    fun 상대방을_차단_하였을_경우_대기화면이_표시된다() {
        // given
        val matchInfo = generateMatchInfo(blocked = true)
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfo = matchInfo
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithTag("WaitingScreen")
            .assertExists()
    }

    @Test
    fun 매칭_정보가_있을경우_매칭화면이_표시된다() {
        // given
        val matchInfo = generateMatchInfo(
            blocked = false,
            matchedValueCount = 3,
            matchedValueList = listOf("Value1", "Value2", "Value3"),
            remainMatchingUpdateTimeInSec = 3600L
        )
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfo = matchInfo
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithTag("UserScreen")
            .assertExists()
    }
}
