package com.puzzle.billing.model

import com.android.billingclient.api.ProductDetails

// for ui
sealed interface PieceProduct {
    val id: String
    val detail: ProductDetails
    val price: String
}

data class NormalProduct(
    override val id: String,
    override val detail: ProductDetails,
    override val price: String,
    val name: String,
    val description: String,
    val priceAmountMicros: Long,
    val currencyCode: String,
    val isOnSale: Boolean,
    val originPrice: String,
    val salePercent: Int
) : PieceProduct

data class PromotionProduct(
    override val id: String,
    override val detail: ProductDetails,
    override val price: String,
    val imageUrl : String
) : PieceProduct
