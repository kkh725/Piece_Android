package com.puzzle.billing.domain

import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.PurchaseProduct
import com.puzzle.domain.model.payment.VerifyPurchaseProduct

interface PaymentRepository {
    suspend fun getAvailableProduct(): CashProduct
    suspend fun verifyPurchaseProduct(purchaseProduct: PurchaseProduct): VerifyPurchaseProduct
}