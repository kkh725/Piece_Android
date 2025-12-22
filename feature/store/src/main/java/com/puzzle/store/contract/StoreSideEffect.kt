package com.puzzle.store.contract

import com.puzzle.billing.model.PieceProduct

sealed class StoreSideEffect {
    data class PurchaseProduct(val product: PieceProduct, val userId: String) : StoreSideEffect()
}
