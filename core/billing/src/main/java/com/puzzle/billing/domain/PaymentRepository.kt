package com.puzzle.billing.domain

import com.puzzle.billing.model.CashProduct
import com.puzzle.billing.model.PurchaseProduct

interface PaymentRepository {
    suspend fun getAvailableProduct(): CashProduct
    suspend fun verifyPurchaseProduct(purchaseProduct: PurchaseProduct): Int
}