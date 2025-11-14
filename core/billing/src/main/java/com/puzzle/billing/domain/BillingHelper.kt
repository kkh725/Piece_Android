package com.puzzle.billing.domain

import android.app.Activity
import com.puzzle.billing.model.PieceProduct
import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.PurchaseProduct
import com.puzzle.domain.model.payment.VerifyPurchaseProduct
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

interface BillingHelper {
    val purchaseProduct: StateFlow<PurchaseProduct?>
    suspend fun getAvailableProducts(): CashProduct
    suspend fun processAvailableProducts(cashProducts: CashProduct): ImmutableList<PieceProduct>
    fun purchaseProduct(activity: Activity, purchaseProduct: PieceProduct)
    suspend fun verifyPurchaseProduct(purchaseProduct: PurchaseProduct): VerifyPurchaseProduct
    fun release()
}