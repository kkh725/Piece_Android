package com.puzzle.network.model.payment

import kotlinx.serialization.Serializable

@Serializable
data class VerifyPurchaseProductResponse(
    val purchaseId: String?,
    val rewardPuzzleCount: Int?,
    val message: String?,
)