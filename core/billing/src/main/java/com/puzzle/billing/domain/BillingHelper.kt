package com.puzzle.billing.domain

import android.app.Activity
import com.puzzle.billing.model.PieceProduct
import com.puzzle.billing.model.PurchaseResult
import com.puzzle.domain.model.payment.CashProduct
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface BillingHelper {
    val purchaseResult: Flow<PurchaseResult>
    suspend fun getAvailableProducts(): CashProduct
    suspend fun processAvailableProducts(cashProducts: CashProduct): ImmutableList<PieceProduct>
    suspend fun purchaseProduct(activity: Activity, purchaseProduct: PieceProduct, userId: String)
    suspend fun checkUnprocessedPurchases()
}