package com.puzzle.billing.model

import com.puzzle.network.model.payment.VerifyPurchaseProductRequest

// api
data class PurchaseProduct(
    val uuid: String,
    val credential: String,
    val store: Store = Store.PLAY_STORE,
) {
    fun toDto() = VerifyPurchaseProductRequest(
        productUUID = uuid,
        purchaseCredential = credential,
        store = store.name,
    )
}

enum class Store {
    PLAY_STORE, APP_STORE
}
