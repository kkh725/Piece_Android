package com.puzzle.store.contract

import android.app.Activity
import com.puzzle.billing.model.PieceProduct
import com.puzzle.common.base.UiIntent

sealed class StoreIntent : UiIntent {
    data object OnBackClick : StoreIntent()
    data object OnInquiryClick : StoreIntent()
    data class OnPurchaseClick(val purchaseProduct: PieceProduct) : StoreIntent()
}
