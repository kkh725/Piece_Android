package com.puzzle.billing.network.source.payment

import com.puzzle.billing.model.PurchaseProduct
import com.puzzle.network.api.PieceApi
import com.puzzle.network.model.payment.GetAvailableProductResponse
import com.puzzle.network.model.unwrapData
import javax.inject.Inject

class PaymentDataSourceImpl @Inject constructor(
    private val pieceApi: PieceApi
) : PaymentDataSource {
    override suspend fun getAvailableProduct(): GetAvailableProductResponse =
        pieceApi.getAvailableProduct().unwrapData()

    override suspend fun verifyPurchaseProduct(purchaseProduct: PurchaseProduct) =
        pieceApi.verifyPurchaseProduct(purchaseProduct.toDto()).unwrapData()
}
