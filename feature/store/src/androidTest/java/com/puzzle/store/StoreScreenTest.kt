package com.puzzle.store

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.store.contract.StoreState
import com.puzzle.store.ui.dialog.PurchaseSuccessDialog
import org.junit.Rule
import org.junit.Test

class StoreRouteTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Composable
    private fun StoreRoutePreview(state: StoreState) {
        if (state.isShowPurchaseDialog) {
            PurchaseSuccessDialog(
                purchasedPuzzleCount = state.purchasedPuzzleCount,
                onDismiss = {},
                onHomeClick = {}
            )
        }
    }

    private fun setStoreScreenContent(state: StoreState){
        composeTestRule.setContent {
            PieceTheme {
                StoreRoutePreview(state = state)
            }
        }
    }

    @Test
    fun 구매다이얼로그_보이는지_테스트() {
        // given
        val state = StoreState(purchasedPuzzleCount = 1)

        // when
        setStoreScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("PurchaseSuccessDialog")
            .assertIsDisplayed()
    }

    @Test
    fun 구매다이얼로그_안보이는지_테스트() {
        // given
        val state = StoreState(purchasedPuzzleCount = 0)

        // when
        setStoreScreenContent(state)

        // then
        composeTestRule.onNodeWithContentDescription("PurchaseSuccessDialog")
            .assertDoesNotExist()
    }
}
