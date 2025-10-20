package com.puzzle.domain.model.payment

import java.math.BigDecimal

data class CashProduct(
    val products: List<Product>,
)

sealed interface Product {
    val uuid: String

    data class BasicCashProduct(
        override val uuid: String,
        val name: String,
        val rewardPuzzleCount: Long,
        val originalAmount: BigDecimal,
        val discountRate: Double,
        val discountedAmount: BigDecimal,
    ) : Product

    data class PromotionProduct(
        override val uuid: String,
        val imageUrl: String,
    ) : Product
}
