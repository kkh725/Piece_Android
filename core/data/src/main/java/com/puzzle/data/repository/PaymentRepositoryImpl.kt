package com.puzzle.data.repository

import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.PurchaseProduct
import com.puzzle.domain.repository.PaymentRepository
import com.puzzle.network.source.payment.PaymentDataSource
import javax.inject.Inject

class PaymentRepositoryImpl @Inject constructor(
    private val paymentDataSource: PaymentDataSource,
) : PaymentRepository {
    override suspend fun getAvailableProduct(): CashProduct =
        paymentDataSource.getAvailableProduct().toDomain()

    override suspend fun purchaseProduct(purchaseProduct: PurchaseProduct) =
        paymentDataSource.purchaseProduct(purchaseProduct)
}
