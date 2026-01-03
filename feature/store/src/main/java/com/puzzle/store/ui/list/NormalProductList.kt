package com.puzzle.store.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.billing.model.NormalProduct
import com.puzzle.billing.model.PieceProduct
import com.puzzle.common.ui.clickable
import com.puzzle.store.ui.components.StoreCard
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun NormalProductList(
    normalProductList: ImmutableList<NormalProduct>,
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
        items(normalProductList) { product ->
            StoreCard(
                name = product.name,
                price = product.price,
                isOnSale = product.isOnSale,
                originPrice = product.originPrice,
                salePercent = product.salePercent,
                modifier = Modifier.clickable {
                    onPurchaseClick(product)

                    analyticsHelper.trackClickEvent(
                        screenName = "store_main",
                        buttonName = "store_main_banner_${product.name}_${product.price}",
                    )
                }
            )
        }
    }
}