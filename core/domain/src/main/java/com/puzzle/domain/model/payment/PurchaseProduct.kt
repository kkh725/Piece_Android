package com.puzzle.domain.model.payment

data class PurchaseProduct(
    val uuid: String,
    val credential: String,
    val store: Store = Store.PLAY_STORE,
)

enum class Store {
    PLAY_STORE, APP_STORE
}
