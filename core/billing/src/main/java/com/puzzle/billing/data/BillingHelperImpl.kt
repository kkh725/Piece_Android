package com.puzzle.billing.data

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.queryProductDetails
import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.domain.PaymentRepository
import com.puzzle.billing.model.NormalProduct
import com.puzzle.billing.model.PieceProduct
import com.puzzle.billing.model.PromotionProduct
import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.Product
import com.puzzle.domain.model.payment.PurchaseProduct
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class BillingHelperImpl @Inject constructor(
    private val paymentRepository: PaymentRepository,
    @ApplicationContext context: Context,
) : BillingHelper {
    private val _purchaseProduct = MutableStateFlow<PurchaseProduct?>(null)
    override val purchaseProduct: StateFlow<PurchaseProduct?> = _purchaseProduct.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        Log.d("purchasesUpdateListener", "$result $purchases")

        if (result.responseCode == BillingClient.BillingResponseCode.OK && !purchases.isNullOrEmpty()) {
            purchases.forEach { purchase ->
                val token = purchase.purchaseToken
                val uuid = purchase.products.firstOrNull() ?: return@forEach
                _purchaseProduct.value = PurchaseProduct(uuid = uuid, credential = token)
            }
        }
    }

    private val pendingPurchasesParams = PendingPurchasesParams.newBuilder()
        .enableOneTimeProducts()
        .build()

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(pendingPurchasesParams)
        .enableAutoServiceReconnection()
        .build().also{
            Log.d("BillingClient", "BillingClient created")
        }

    override suspend fun getAvailableProducts(): CashProduct = paymentRepository.getAvailableProduct()

    override suspend fun processAvailableProducts(cashProducts: CashProduct): ImmutableList<PieceProduct> {
        connectGooglePlayIfNeeded()

        val productList = cashProducts.products.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.uuid)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = withContext(Dispatchers.IO) { billingClient.queryProductDetails(params) }
        val products = result.productDetailsList ?: emptyList()

        // 3. 서버 상품과 Google Play 상품 매칭 후 변환
        return products.mapNotNull { product ->
            val serverProduct = cashProducts.products.find { it.uuid == product.productId }
            serverProduct?.let {
                convertToPieceProduct(
                    productDetail = product,
                    serverProduct = it
                )
            }
        }.toImmutableList()
    }

    override fun purchaseProduct(activity: Activity, purchaseProduct: PieceProduct) {
        val offerToken = purchaseProduct.detail.oneTimePurchaseOfferDetails?.offerToken
            ?: throw IllegalStateException("Product has no offer token")

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(purchaseProduct.detail)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        val billingResult = billingClient.launchBillingFlow(activity, billingFlowParams)

        if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.e("Billing", "Purchase failed: ${billingResult.debugMessage}")
        }
    }

    override suspend fun verifyPurchaseProduct(purchaseProduct: PurchaseProduct) =
        paymentRepository.verifyPurchaseProduct(purchaseProduct)

    private suspend fun connectGooglePlayIfNeeded() = suspendCancellableCoroutine { continuation ->
        if (billingClient.isReady) {
            continuation.resume(Result.success(Unit))
            return@suspendCancellableCoroutine
        }

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) continuation.resume(
                    Unit
                )
                else continuation.resumeWithException(Exception("Billing setup failed: ${result.debugMessage}"))
            }

            override fun onBillingServiceDisconnected() {}
        })
    }

    private fun convertToPieceProduct(
        productDetail: ProductDetails,
        serverProduct: Product
    ): PieceProduct? {
        val offer = productDetail.oneTimePurchaseOfferDetails ?: return null
        productDetail.oneTimePurchaseOfferDetails?.formattedPrice

        when (serverProduct) {
            is Product.BasicCashProduct -> {
                return NormalProduct(
                    detail = productDetail,
                    name = productDetail.name,
                    description = productDetail.description,
                    price = offer.formattedPrice,
                    currencyCode = offer.priceCurrencyCode,
                    priceAmountMicros = offer.priceAmountMicros,
                    isOnSale = serverProduct.discountRate > 0,
                    originPrice = serverProduct.originalAmount.toString(),
                    salePercent = serverProduct.discountRate.toInt()
                )
            }

            is Product.PromotionProduct -> {
                return PromotionProduct(
                    detail = productDetail,
                    price = offer.formattedPrice,
                    imageUrl = serverProduct.imageUrl
                )
            }
        }
    }

    override fun release() {
        if (billingClient.isReady) {
            Log.d("BillingClient", "BillingClient connection closing...")
            billingClient.endConnection()
        } else {
            Log.d("BillingClient", "BillingClient release called, but it wasn't ready")
        }
    }

}