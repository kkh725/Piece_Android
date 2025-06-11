package com.puzzle.profile.graph.basicprofile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.espresso.NoActivityResumedException
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.profile.graph.basicprofile.contract.BasicProfileState
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

class BasicProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setScreen(state: BasicProfileState) {
        composeTestRule.setContent {
            PieceTheme {
                BasicProfileScreen(
                    state = state,
                    onSaveClick = {},
                    onBackClick = {},
                    onNickNameChanged = {},
                    onProfileImageChanged = {},
                    onDuplicationCheckClick = {},
                    onDescribeMySelfChanged = {},
                    onBirthdayChanged = {},
                    onLocationDropDownClicked = {},
                    onHeightChanged = {},
                    onWeightChanged = {},
                    onJobDropDownClicked = {},
                    onSmokingStatusChanged = {},
                    onSnsActivityChanged = {},
                    onContactChange = { _, _ -> },
                    onSnsPlatformChange = {},
                    onDeleteClick = {},
                    onAddContactClick = {},
                )
            }
        }
    }

    @Test
    fun 수정_상태가_아닐_경우_뒤로가기를_누르면_경고_다이얼로그가_보이지_않는다() {
        // given
        val defaultState = BasicProfileState(
            profileScreenState = BasicProfileState.ScreenState.SAVED,
        )
        setScreen(defaultState)

        // then (테스트 환경이라 NavigationStack이 없어서 App이 종료됨)
        assertThrows(NoActivityResumedException::class.java) {
            // when
            Espresso.pressBack()
        }
    }

    @Test
    fun 수정_상태가_아닐_경우_상단바_뒤로가기를_누르면_경고_다이얼로그가_보이지_않는다() {
        // given
        val defaultState = BasicProfileState(
            profileScreenState = BasicProfileState.ScreenState.SAVED,
        )
        setScreen(defaultState)

        // when
        composeTestRule.onNodeWithContentDescription("뒤로가기 버튼")
            .performClick()

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsNotDisplayed()
    }

    @Test
    fun 수정_상태가_아닐_경우_상단바_뒤로가기를_누르면_경고_다이얼로그가_보인다() {
        // given
        val editingState = BasicProfileState(
            profileScreenState = BasicProfileState.ScreenState.EDITING,
        )
        setScreen(editingState)

        // when
        Espresso.pressBack()

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsDisplayed()
    }

    @Test
    fun 수정_상태일_경우_상단바_뒤로가기를_누르면_경고_다이얼로그가_보인다() {
        // given
        val editingState = BasicProfileState(
            profileScreenState = BasicProfileState.ScreenState.EDITING,
        )
        setScreen(editingState)

        // when
        composeTestRule.onNodeWithContentDescription("뒤로가기 버튼")
            .performClick()

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsDisplayed()
    }
}
