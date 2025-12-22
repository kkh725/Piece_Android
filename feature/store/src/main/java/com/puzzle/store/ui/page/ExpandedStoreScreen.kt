package com.puzzle.store.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.billing.model.PieceProduct
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.store.contract.StoreState
import com.puzzle.store.ui.components.StoreDescription
import com.puzzle.store.ui.components.StoreTopBar
import com.puzzle.store.ui.list.NormalProductList
import com.puzzle.store.ui.list.PromotionProductList

@Composable
internal fun ExpandedStoreScreen(
    state: StoreState,
    onBackClick: () -> Unit,
    onInquiryClick: () -> Unit,
    onPurchaseClick: (PieceProduct) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isLoading) {
        ExpandedStoreLoadingScreen(onBackClick = onBackClick)
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(PieceTheme.colors.light3)
                .padding(horizontal = 20.dp)
        ) {
            StoreTopBar(
                count = state.puzzleCount,
                onBackClick = onBackClick,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                PromotionProductList(
                    promotionProductList = state.promotionProductList,
                    onPurchaseClick = onPurchaseClick,
                    modifier = Modifier
                )

                Spacer(modifier = Modifier.width(40.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    NormalProductList(
                        normalProductList = state.normalProductList,
                        onPurchaseClick = onPurchaseClick,
                    )

                    StoreDescription(
                        onInquiryClick = onInquiryClick,
                        modifier = Modifier.padding(top = 32.dp, bottom = 60.dp)
                    )
                }
            }
        }
    }
}

@Preview(
    widthDp = 1092,  // 2184px / 2 (Compose는 dp 기준, 픽셀 밀도에 따라 조정)
    heightDp = 984,  // 1968px / 2
)
@Composable
private fun PreviewExpandedStoreScreen() {
    PieceTheme {
        ExpandedStoreScreen(
            state = StoreState(),
            onBackClick = {},
            onInquiryClick = {},
            onPurchaseClick = {},
        )
    }
}