package com.puzzle.store.contract

import com.puzzle.billing.model.NormalProduct
import com.puzzle.common.base.UiState
import com.puzzle.billing.model.PromotionProduct
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class StoreState(
    val isLoading: Boolean = true,
    val isPurchase: Boolean = false,
    val userId: Int = -1,
    val puzzleCount : Int = 20,
    val purchasedPuzzleCount : Int = 0,
    val promotionProductList: ImmutableList<PromotionProduct> = persistentListOf(),
    val normalProductList: ImmutableList<NormalProduct> = persistentListOf()
) : UiState {
    val isShowPurchaseDialog: Boolean
        get() = purchasedPuzzleCount > 0
}
