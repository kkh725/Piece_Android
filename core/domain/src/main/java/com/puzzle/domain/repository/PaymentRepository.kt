package com.puzzle.domain.repository

import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.PurchaseProduct

interface PaymentRepository {
    suspend fun getAvailableProduct(): CashProduct
    suspend fun purchaseProduct(purchaseProduct: PurchaseProduct)
}
