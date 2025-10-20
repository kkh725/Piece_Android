package com.puzzle.network.model.payment

import com.puzzle.domain.model.payment.PurchaseProduct
import kotlinx.serialization.Serializable

@Serializable
data class VerifyPurchaseProductRequest(
    val productUUID: String,
    val purchaseCredential: String,
    val store: String,
)

fun PurchaseProduct.toDto() = VerifyPurchaseProductRequest(
    productUUID = uuid,
    purchaseCredential = credential,
    store = store.name,
)
