package com.puzzle.network.model.payment

import kotlinx.serialization.Serializable

@Serializable
data class VerifyPurchaseProductRequest(
    val productUUID: String,
    val purchaseCredential: String,
    val store: String,
)
