package com.puzzle.store.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
internal fun CompactStoreScreen(
    state: StoreState,
    onBackClick: () -> Unit,
    onInquiryClick: () -> Unit,
    onPurchaseClick: (PieceProduct) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isLoading) {
        CompactStoreLoadingScreen(onBackClick = onBackClick)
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

            PromotionProductList(
                promotionProductList = state.promotionProductList,
                onPurchaseClick = onPurchaseClick,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            NormalProductList(
                normalProductList = state.normalProductList,
                onPurchaseClick = onPurchaseClick
            )

            StoreDescription(
                onInquiryClick = onInquiryClick,
                modifier = Modifier.padding(top = 32.dp, bottom = 60.dp)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewCompactStoreScreen() {
    PieceTheme {
        CompactStoreScreen(
            state = StoreState(),
            onBackClick = {},
            onInquiryClick = {},
            onPurchaseClick = {},
        )
    }
}