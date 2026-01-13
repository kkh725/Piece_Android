package com.puzzle.network.model.payment

import kotlinx.serialization.Serializable

@Serializable
data class GetAvailableProductResponse(
    val basicCashProducts: List<BasicCashProductResponse> = emptyList(),
    val promotionCashProducts: List<PromotionProductResponse> = emptyList(),
)

@Serializable
data class BasicCashProductResponse(
    val uuid: String,
    val name: String,
    val rewardPuzzleCount: Long,
    val originalAmount: Long,
    val currencyCode: String,
    val discountRate: Double,
    val discountedAmount: Long,
)

@Serializable
data class PromotionProductResponse(
    val uuid: String,
    val cardImageUrl: String,
)
