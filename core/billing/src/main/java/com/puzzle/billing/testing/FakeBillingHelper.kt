package com.puzzle.billing.testing

import android.app.Activity
import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.model.PieceProduct
import com.puzzle.billing.model.PurchaseResult
import com.puzzle.domain.model.payment.CashProduct
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class FakeBillingHelper : BillingHelper {

    private val _purchaseResult = Channel<PurchaseResult>(Channel.BUFFERED)

    override val purchaseResult: Flow<PurchaseResult> = _purchaseResult.receiveAsFlow()

    override suspend fun getAvailableProducts() = CashProduct(emptyList())

    override suspend fun processAvailableProducts(cashProducts: CashProduct): ImmutableList<PieceProduct> =
        persistentListOf()

    override suspend fun purchaseProduct(
        activity: Activity,
        purchaseProduct: PieceProduct,
        userId: String
    ) { }

    override suspend fun checkUnprocessedPurchases() {}
}