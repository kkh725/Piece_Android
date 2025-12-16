package com.puzzle.matching.graph.detail

import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchStatus.MATCHED
import com.puzzle.domain.model.match.MatchStatus.RESPONDED
import com.puzzle.domain.model.match.MatchStatus.WAITING
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.match.MatchType.BASIC
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.model.profile.OpponentValuePick
import com.puzzle.domain.model.profile.OpponentValueTalk
import com.puzzle.domain.model.timer.Timer.Companion.TIMEOUT_FLAG
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType
import com.puzzle.matching.graph.detail.contract.MatchingDetailState
import com.puzzle.matching.graph.detail.contract.MatchingDetailState.MatchingDetailPage
import org.junit.Rule
import org.junit.Test

class MatchingDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setMatchingDetailScreenContent(state: MatchingDetailState) {
        composeTestRule.setContent {
            PieceTheme {
                MatchingDetailScreen(
                    state = state,
                    onCloseClick = {},
                    onPreviousPageClick = {},
                    onNextPageClick = {},
                    onMoreClick = {},
                    onConfirmDialogClick = {},
                    onDismissDialogClick = {},
                    onShowDialog = {},
                    onShowOpponentImageClick = {},
                )
            }
        }
    }

    private fun mockOpponentProfile(
        matchId: Int = 1,
        matchedUserId: Int = 1,
        matchStatus: MatchStatus = WAITING,
        matchType: MatchType = BASIC,
        matchedDateTime: String = "2025-12-07T13:50:53.633789",
        description: String = "Test description",
        nickname: String = "Test Nickname",
        age: Int = 20,
        birthYear: String = "1999",
        height: Int = 179,
        weight: Int = 72,
        location: String = "Test Location",
        job: String = "Test Job",
        smokingStatus: String = "Test SmokingStatue",
        valuePicks: List<OpponentValuePick> = emptyList(),
        valueTalks: List<OpponentValueTalk> = emptyList(),
        imageUrl: String = "Test ImageUrl",
        isImageViewed: Boolean = false
    ) = OpponentProfile(
        matchId = matchId,
        matchedUserId = matchedUserId,
        matchStatus = matchStatus,
        matchType = matchType,
        matchedDateTime = matchedDateTime,
        description = description,
        nickname = nickname,
        age = age,
        birthYear = birthYear,
        height = height,
        weight = weight,
        location = location,
        job = job,
        smokingStatus = smokingStatus,
        valuePicks = valuePicks,
        valueTalks = valueTalks,
        imageUrl = imageUrl,
        isImageViewed = isImageViewed
    )


    @Test
    fun 이미_매칭을_수락한_상태라면_인연_거절하기가_보이지_않는다() {
        // given
        val state = MatchingDetailState(
            profile = mockOpponentProfile(
                matchStatus = RESPONDED
            ),
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithText("인연 거절하기")
            .assertIsNotDisplayed()
    }

    @Test
    fun 이미_매칭을_수락한_상태라면_인연_수락하기_버튼이_활성화_되지_않는다() {
        // given
        val state = MatchingDetailState(
            profile = mockOpponentProfile(
                matchStatus = RESPONDED
            ),
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithText("인연 수락하기")
            .assertIsNotEnabled()
    }

    @Test
    fun 이미_매칭이_성사된_상태라면_인연_거절하기가_보이지_않는다() {
        // given
        val state = MatchingDetailState(
            profile = mockOpponentProfile(
                matchStatus = MATCHED
            ),
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("매칭 상대 프로필 이미지 확인하기")
            .performClick()

        composeTestRule.onAllNodesWithText("인연 수락하기")
            .assertAll(isNotEnabled())
    }

    @Test
    fun 이미_매칭이_성사된_상태라면_인연_수락하기_버튼이_활성화_되지_않는다() {
        // given
        val state = MatchingDetailState(
            profile = mockOpponentProfile(
                matchStatus = MATCHED
            ),
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("매칭 상대 프로필 이미지 확인하기")
            .performClick()

        composeTestRule.onAllNodesWithText("인연 수락하기")
            .assertAll(isNotEnabled())
    }

    @Test
    fun 매칭_남은시간이_끝나면_프로필_만료_모달_팝업이_표출된다() {
        // given
        val state = MatchingDetailState(
            remainWaitingTimeInSec = TIMEOUT_FLAG,
            isShowDialog = true,
            dialogType = MatchingDetailDialogType.PROFILE_TIMER_COMPLETE
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithText("인연의 제한 시간이 종료되었어요")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("만료된 프로필은 삭제되며, 홈으로 이동합니다.")
            .assertIsDisplayed()
    }
}
