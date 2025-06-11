package com.puzzle.profile.graph.valuepick

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.espresso.NoActivityResumedException
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.profile.graph.basicprofile.contract.BasicProfileState
import com.puzzle.profile.graph.valuepick.contract.ValuePickState
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

class ValuePickScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setScreen(state: ValuePickState) {
        composeTestRule.setContent {
            PieceTheme {
                ValuePickScreen(
                    state = state,
                    onSaveClick = {},
                    onBackClick = {},
                    onEditClick = {},
                )
            }
        }
    }

    @Test
    fun 수정_상태가_아닐_경우_뒤로가기를_누르면_경고_다이얼로그가_보이지_않는다() {
        // given
        val defaultState = ValuePickState(screenState = ValuePickState.ScreenState.NORMAL)
        setScreen(defaultState)

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsNotDisplayed()
    }

    @Test
    fun 수정_상태가_아닐_경우_상단바_뒤로가기를_누르면_경고_다이얼로그가_보이지_않는다() {
        // given
        val defaultState = ValuePickState(screenState = ValuePickState.ScreenState.NORMAL)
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
        val defaultState = ValuePickState(screenState = ValuePickState.ScreenState.EDITING)
        setScreen(defaultState)

        // when
        Espresso.pressBack()

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsDisplayed()
    }

    @Test
    fun 수정_상태일_경우_상단바_뒤로가기를_누르면_경고_다이얼로그가_보인다() {
        // given
        val defaultState = ValuePickState(screenState = ValuePickState.ScreenState.EDITING)
        setScreen(defaultState)

        // when
        composeTestRule.onNodeWithContentDescription("뒤로가기 버튼")
            .performClick()

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsDisplayed()
    }
}
