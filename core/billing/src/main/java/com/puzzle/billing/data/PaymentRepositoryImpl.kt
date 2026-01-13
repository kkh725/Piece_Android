package com.puzzle.billing.data

import com.puzzle.billing.domain.PaymentRepository
import com.puzzle.billing.mapper.payment.toDomain
import com.puzzle.billing.model.CashProduct
import com.puzzle.billing.model.PurchaseProduct
import com.puzzle.billing.network.source.payment.PaymentDataSource
import javax.inject.Inject

class PaymentRepositoryImpl @Inject constructor(
    private val paymentDataSource: PaymentDataSource,
) : PaymentRepository {
    override suspend fun getAvailableProduct(): CashProduct =
        paymentDataSource.getAvailableProduct().toDomain()

    override suspend fun verifyPurchaseProduct(purchaseProduct: PurchaseProduct) =
        paymentDataSource.verifyPurchaseProduct(purchaseProduct).toDomain()
}