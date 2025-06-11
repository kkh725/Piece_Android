package com.puzzle.profile.graph.valuetalk

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.profile.graph.valuepick.contract.ValuePickState
import com.puzzle.profile.graph.valuetalk.ValueTalkScreen
import com.puzzle.profile.graph.valuetalk.contract.ValueTalkState
import org.junit.Rule
import org.junit.Test

class ValueTalkScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setScreen(state: ValueTalkState) {
        composeTestRule.setContent {
            PieceTheme {
                ValueTalkScreen(
                    state = state,
                    onSaveClick = {},
                    onBackClick = {},
                    onEditClick = {},
                    onAiSummarySaveClick = {},
                )
            }
        }
    }

    @Test
    fun 수정_상태가_아닐_경우_뒤로가기를_누르면_경고_다이얼로그가_보이지_않는다() {
        // given
        val defaultState = ValueTalkState(screenState = ValueTalkState.ScreenState.NORMAL)
        setScreen(defaultState)

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsNotDisplayed()
    }

    @Test
    fun 수정_상태가_아닐_경우_상단바_뒤로가기를_누르면_경고_다이얼로그가_보이지_않는다() {
        // given
        val defaultState = ValueTalkState(screenState = ValueTalkState.ScreenState.NORMAL)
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
        val defaultState = ValueTalkState(screenState = ValueTalkState.ScreenState.EDITING)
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
        val defaultState = ValueTalkState(screenState = ValueTalkState.ScreenState.EDITING)
        setScreen(defaultState)

        // when
        composeTestRule.onNodeWithContentDescription("뒤로가기 버튼")
            .performClick()

        // then
        composeTestRule.onNodeWithContentDescription("ConfirmExitDialog")
            .assertIsDisplayed()
    }
}
