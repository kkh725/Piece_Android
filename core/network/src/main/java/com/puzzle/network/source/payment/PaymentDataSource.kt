package com.puzzle.network.source.payment

import com.puzzle.domain.model.payment.PurchaseProduct
import com.puzzle.network.model.payment.GetAvailableProductResponse
import com.puzzle.network.model.payment.VerifyPurchaseProductResponse

interface PaymentDataSource {
    suspend fun getAvailableProduct(): GetAvailableProductResponse
    suspend fun verifyPurchaseProduct(purchaseProduct: PurchaseProduct): VerifyPurchaseProductResponse
}
