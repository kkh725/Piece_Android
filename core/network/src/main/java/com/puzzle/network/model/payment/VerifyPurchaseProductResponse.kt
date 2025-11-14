package com.puzzle.network.model.payment

import com.puzzle.domain.model.payment.VerifyPurchaseProduct
import com.puzzle.network.model.UNKNOWN_INT
import kotlinx.serialization.Serializable

@Serializable
data class VerifyPurchaseProductResponse(
    val purchaseId: String?,
    val rewardPuzzleCount: Int?,
    val message: String?,
){
    fun toDomain() = VerifyPurchaseProduct(
        rewardPuzzleCount = rewardPuzzleCount ?: UNKNOWN_INT
    )
}