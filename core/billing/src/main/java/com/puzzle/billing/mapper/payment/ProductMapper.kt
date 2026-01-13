package com.puzzle.billing.mapper.payment

import com.puzzle.billing.model.CashProduct
import com.puzzle.billing.model.Product
import com.puzzle.network.model.UNKNOWN_INT
import com.puzzle.network.model.payment.BasicCashProductResponse
import com.puzzle.network.model.payment.GetAvailableProductResponse
import com.puzzle.network.model.payment.PromotionProductResponse
import com.puzzle.network.model.payment.VerifyPurchaseProductResponse
import java.math.BigDecimal

internal fun GetAvailableProductResponse.toDomain(): CashProduct =
    CashProduct(
        products = this.promotionCashProducts.map(PromotionProductResponse::toDomain) +
                this.basicCashProducts.map(BasicCashProductResponse::toDomain),
    )

internal fun BasicCashProductResponse.toDomain(): Product.BasicCashProduct =
    Product.BasicCashProduct(
        uuid = this.uuid,
        name = this.name,
        rewardPuzzleCount = this.rewardPuzzleCount,
        originalAmount = BigDecimal(this.originalAmount),
        discountRate = this.discountRate,
        discountedAmount = BigDecimal(this.discountedAmount),
    )

internal fun PromotionProductResponse.toDomain(): Product.PromotionProduct =
    Product.PromotionProduct(
        uuid = this.uuid,
        imageUrl = this.cardImageUrl,
    )

internal fun VerifyPurchaseProductResponse.toDomain(): Int = this.rewardPuzzleCount ?: UNKNOWN_INT