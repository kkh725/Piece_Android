package com.puzzle.store.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.billing.model.PieceProduct
import com.puzzle.billing.model.PromotionProduct
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.component.PieceImage
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun PromotionProductList(
    promotionProductList: ImmutableList<PromotionProduct>,
    onPurchaseClick: (PieceProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    val analyticsHelper = LocalAnalyticsHelper.current
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(promotionProductList) { product ->
            PieceImage(
                model = product.imageUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onPurchaseClick(product)

                        analyticsHelper.trackClickEvent(
                            screenName = "store_main",
                            buttonName = "store_main_banner",
                        )
                    }
            )
        }
    }
}