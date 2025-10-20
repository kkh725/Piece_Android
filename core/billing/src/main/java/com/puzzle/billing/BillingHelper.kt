package com.puzzle.billing

import android.app.Activity
import com.puzzle.billing.model.PieceProduct
import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.PurchaseProduct
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

interface BillingHelper {
    val purchaseProduct: StateFlow<PurchaseProduct?>
    suspend fun getAvailableProducts(cashProducts: CashProduct): ImmutableList<PieceProduct>
    fun purchaseProduct(activity: Activity, purchaseProduct: PieceProduct)
}
