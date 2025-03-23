package com.puzzle.matching.graph.detail

import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchStatus.MATCHED
import com.puzzle.domain.model.match.MatchStatus.RESPONDED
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
                    onDeclineClick = {},
                    onCloseClick = {},
                    onAcceptClick = {},
                    onMoreClick = {},
                    onPreviousPageClick = {},
                    onNextPageClick = {},
                )
            }
        }
    }

    @Test
    fun 이미_매칭을_수락한_상태라면_매칭_거절하기가_보이지_않는다() {
        // given
        val state = MatchingDetailState(
            matchStatus = RESPONDED,
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithText("매칭 거절하기")
            .assertIsNotDisplayed()
    }

    @Test
    fun 이미_매칭을_수락한_상태라면_매칭_수락하기_버튼이_활성화_되지_않는다() {
        // given
        val state = MatchingDetailState(
            matchStatus = RESPONDED,
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithText("매칭 수락하기")
            .assertIsNotEnabled()
    }

    @Test
    fun 이미_매칭이_성사된_상태라면_매칭_거절하기가_보이지_않는다() {
        // given
        val state = MatchingDetailState(
            matchStatus = MATCHED,
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("매칭 상대 프로필 이미지 확인하기")
            .performClick()

        composeTestRule.onAllNodesWithText("매칭 수락하기")
            .assertAll(isNotEnabled())
    }

    @Test
    fun 이미_매칭이_성사된_상태라면_매칭_수락하기_버튼이_활성화_되지_않는다() {
        // given
        val state = MatchingDetailState(
            matchStatus = MATCHED,
            currentPage = MatchingDetailPage.ValueTalkPage,
        )

        // when
        setMatchingDetailScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("매칭 상대 프로필 이미지 확인하기")
            .performClick()

        composeTestRule.onAllNodesWithText("매칭 수락하기")
            .assertAll(isNotEnabled())
    }
}
