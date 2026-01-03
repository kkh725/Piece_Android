package com.puzzle.matching.graph.main

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchStatus.WAITING
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserRole
import com.puzzle.matching.graph.main.constant.MatchingDialogType
import com.puzzle.matching.graph.main.constant.MatchingPoolEmptyType
import com.puzzle.matching.graph.main.contract.MatchingState
import kotlinx.collections.immutable.persistentListOf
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
                    onMatchingCardClick = {},
                    onStoreClick = {},
                    onAcceptClick = {},
                    onDisMissClick = {},
                    onNewMatchingCardClick = {},
                    onCheckMyProfileClick = {},
                    onEditProfileClick = {},
                    onNotificationClick = {},
                    onPullToRefresh = {},
                )
            }
        }
    }

    private fun mockMatchInfo(
        matchId: Int = 1,
        matchedUserId: Int = 1,
        matchStatus: MatchStatus = WAITING,
        description: String = "Test description",
        nickname: String = "Test Nickname",
        birthYear: String = "2000",
        location: String = "Seoul",
        job: String = "Developer",
        isBlocked: Boolean = false,
        matchedValueCount: Int = 0,
        matchedDateTime : String = "2025-11-09T13:50:53.633789",
        matchedValueList: List<String> = emptyList(),
    ) = MatchInfo(
        matchId = matchId,
        matchedUserId = matchedUserId,
        matchStatus = matchStatus,
        description = description,
        nickname = nickname,
        birthYear = birthYear,
        location = location,
        job = job,
        isBlocked = isBlocked,
        matchedValueCount = matchedValueCount,
        matchedValueList = matchedValueList,
        matchedDateTime = matchedDateTime,
        matchType = MatchType.BASIC,
        contactViewed = false,
        imageViewed = false,
        isExpanded = false
    )

    @Test
    fun 데이터가_로딩중일_때에는_로딩화면이_표시된다() {
        // given
        val state = MatchingState(isLoading = true)

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("MatchingCardsLoadingScreen")
            .assertIsDisplayed()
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
        composeTestRule.onNodeWithContentDescription("PendingScreen")
            .assertIsDisplayed()
    }

    @Test
    fun 프로필심사를_마쳤지만_매칭이_없는경우_대기화면이_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfoList = persistentListOf()
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("WaitingScreen")
            .assertIsDisplayed()
    }

    @Test
    fun 상대방을_차단하였을_경우_대기화면이_표시된다() {
        // given
        val matchInfo = mockMatchInfo(isBlocked = true)
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfoList = persistentListOf(matchInfo)
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("WaitingScreen")
            .assertIsDisplayed()
    }

    @Test
    fun 매칭정보가_있을_경우_매칭화면이_표시된다() {
        // given
        val matchInfo = mockMatchInfo(
            isBlocked = false,
            matchedValueCount = 3,
            matchedValueList = listOf("Value1", "Value2", "Value3"),
        )
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfoList = persistentListOf(matchInfo)
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("MatchingUserScreen")
            .assertIsDisplayed()
    }

    @Test
    fun 프로필_이미지가_부적격할_경우_프로필_이미지_수정_가이드_텍스트가_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.PENDING,
            rejectReason = RejectReason(reasonImage = true, reasonValues = false)
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithText("얼굴이 잘 보이는 사진으로 변경해주세요")
            .assertIsDisplayed()
    }

    @Test
    fun 가치관Talk이_부적격할_경우_가치관Talk_수정_가이드_텍스트가_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.PENDING,
            rejectReason = RejectReason(reasonImage = false, reasonValues = true)
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithText("가치관 talk을 좀 더 정성스럽게 써주세요")
            .assertIsDisplayed()
    }

    @Test
    fun 가치관Talk과_프로필_이미지가_부적격할_경우_두_개의_가이드_텍스트가_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.PENDING,
            rejectReason = RejectReason(reasonImage = true, reasonValues = true)
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithText("가치관 talk을 좀 더 정성스럽게 써주세요")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("얼굴이 잘 보이는 사진으로 변경해주세요")
            .assertIsDisplayed()
    }

    @Test
    fun 기본매칭_풀_소진_시_다이얼로그_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfoList = persistentListOf(),
            isShowDialog = true,
            dialogType = MatchingDialogType.MatchingPoolEmpty(MatchingPoolEmptyType.Basic),
            isBasicMatchingPoolEmptyDialogShownToday = false
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithText("피스가 더 잘 맞는 인연을 찾고 있어요.")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("확인했어요")
            .assertIsDisplayed()


    }

    @Test
    fun 즉시매칭_유저_부족_시_다이얼로그_표시된다() {
        // given
        val state = MatchingState(
            isLoading = false,
            userRole = UserRole.USER,
            matchInfoList = persistentListOf(),
            isShowDialog = true,
            dialogType = MatchingDialogType.MatchingPoolEmpty(MatchingPoolEmptyType.New),
        )

        // when
        setMatchingScreenContent(state)

        // then
        composeTestRule.onNodeWithText("피스가 더 잘 맞는 인연을 찾고 있어요.\n사용하신 퍼즐은 돌려드렸어요.")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("다음에 다시 시도할게요")
            .assertIsDisplayed()

    }
}
