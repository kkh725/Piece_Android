package com.puzzle.network.model.payment

import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.Product
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class GetAvailableProductResponse(
    val basicCashProducts: List<BasicCashProductResponse> = emptyList(),
    val promotionCashProducts: List<PromotionProductResponse> = emptyList(),
) {
    fun toDomain(): CashProduct = CashProduct(
        products = promotionCashProducts.map(PromotionProductResponse::toDomain) +
                basicCashProducts.map(BasicCashProductResponse::toDomain),
    )
}

@Serializable
data class BasicCashProductResponse(
    val uuid: String,
    val name: String,
    val rewardPuzzleCount: Long,
    val originalAmount: Long,
    val currencyCode: String,
    val discountRate: Double,
    val discountedAmount: Long,
) {
    fun toDomain() = Product.BasicCashProduct(
        uuid = uuid,
        name = name,
        rewardPuzzleCount = rewardPuzzleCount,
        originalAmount = BigDecimal(originalAmount),
        discountRate = discountRate,
        discountedAmount = BigDecimal(discountedAmount),
    )
}

@Serializable
data class PromotionProductResponse(
    val uuid: String,
    val cardImageUrl: String,
) {
    fun toDomain() = Product.PromotionProduct(
        uuid = uuid,
        imageUrl = cardImageUrl,
    )
}
