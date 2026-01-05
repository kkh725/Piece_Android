package com.puzzle.billing.data

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.queryProductDetails
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.domain.PaymentRepository
import com.puzzle.billing.model.NormalProduct
import com.puzzle.billing.model.PieceProduct
import com.puzzle.billing.model.PromotionProduct
import com.puzzle.billing.model.PurchaseResult
import com.puzzle.domain.model.payment.CashProduct
import com.puzzle.domain.model.payment.Product
import com.puzzle.domain.model.payment.PurchaseProduct
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class BillingHelperImpl @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val analyticsHelper: AnalyticsHelper,
    @ApplicationContext context: Context,
) : BillingHelper {
    private val _purchaseResult = Channel<PurchaseResult>(Channel.BUFFERED)

    override val purchaseResult: Flow<PurchaseResult> = _purchaseResult.receiveAsFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->

        scope.launch {
            when (result.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    if (purchases.isNullOrEmpty()) {
                        _purchaseResult.send(PurchaseResult.Failure(Exception("결제 내역을 찾을 수 없습니다.")))
                        return@launch
                    }

                    purchases.forEach { purchase ->
                        when(purchase.purchaseState) {
                            Purchase.PurchaseState.PURCHASED -> {
                                handleSinglePurchase(purchase)
                            }
                            Purchase.PurchaseState.PENDING -> {
                                _purchaseResult.send(PurchaseResult.Pending)
                            }
                            Purchase.PurchaseState.UNSPECIFIED_STATE -> {
                                _purchaseResult.send(PurchaseResult.Failure(Exception("알 수 없는 결제 상태입니다.")))
                            }
                        }
                    }
                }

                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    _purchaseResult.send(PurchaseResult.Cancelled)
                }

                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                    _purchaseResult.send(PurchaseResult.Failure(Exception("이미 보유 중인 상품입니다.")))
                }

                BillingClient.BillingResponseCode.NETWORK_ERROR -> {
                    _purchaseResult.send(PurchaseResult.Failure(Exception("네트워크 연결이 불안정합니다.")))
                }

                BillingClient.BillingResponseCode.DEVELOPER_ERROR -> {
                    _purchaseResult.send(PurchaseResult.Failure(Exception("결제 처리 중 오류가 발생했습니다. 진행 중인 결제가 있는지 확인하거나 잠시 후 다시 시도해 주세요.")))
                }

                else -> {
                    _purchaseResult.send(PurchaseResult.Failure(Exception("결제 중 알 수 없는 오류가 발생했습니다.")))
                }
            }
        }
    }

    private suspend fun fetchPurchaseReward(purchase: Purchase): Int {
        val productId = purchase.products.firstOrNull() ?: throw Exception("상품 ID 없습니다.")

        val verifyResult = withContext(Dispatchers.IO) {
            paymentRepository.verifyPurchaseProduct(
                PurchaseProduct(
                    uuid = productId,
                    credential = purchase.purchaseToken
                )
            )
        }

        if (verifyResult.rewardPuzzleCount > 0) {
            analyticsHelper.trackRevenueEvent(
                productId = productId,
                price = verifyResult.rewardPuzzleCount.toDouble(),
            )
        }

        return verifyResult.rewardPuzzleCount
    }

    private suspend fun handleSinglePurchase(purchase: Purchase) {
        try {
            val reward = fetchPurchaseReward(purchase)
            _purchaseResult.send(PurchaseResult.Success(reward))
        } catch (e: Exception) {
            _purchaseResult.send(PurchaseResult.Failure(e))
        }
    }

    private val pendingPurchasesParams = PendingPurchasesParams.newBuilder()
        .enableOneTimeProducts()
        .build()

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(pendingPurchasesParams)
        .enableAutoServiceReconnection()
        .build()

    override suspend fun getAvailableProducts(): CashProduct = paymentRepository.getAvailableProduct()

    override suspend fun processAvailableProducts(cashProducts: CashProduct): List<PieceProduct> {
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
        }
    }

    override suspend fun purchaseProduct(activity: Activity, purchaseProduct: PieceProduct, userId: String) {
        val offerToken = purchaseProduct.detail.oneTimePurchaseOfferDetails?.offerToken
            ?: run {
                _purchaseResult.send(PurchaseResult.Failure(IllegalStateException("Product has no offer token")))
                return
            }

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(purchaseProduct.detail)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .setObfuscatedAccountId(userId)
            .build()

        val billingResult = billingClient.launchBillingFlow(activity, billingFlowParams)

        if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _purchaseResult.send(PurchaseResult.Failure(Exception("Billing launch failed: ${billingResult.debugMessage}")))
        }
    }

    private suspend fun queryPurchases(): List<Purchase> = suspendCancellableCoroutine { continuation ->
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                continuation.resume(purchases)
            } else {
                continuation.resumeWithException(Exception("Billing queryPurchases failed: ${result.debugMessage}"))
            }
        }
    }

    override suspend fun checkUnprocessedPurchases() {
        connectGooglePlayIfNeeded()

        val purchases = queryPurchases().filter {
            it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged
        }

        if (purchases.isEmpty()) return

        val totalReward = supervisorScope {
            purchases.map { purchase ->
                async {
                    runCatching { fetchPurchaseReward(purchase) }.getOrDefault(0)
                }
            }.awaitAll().sum()
        }

        if (totalReward > 0) {
            _purchaseResult.send(PurchaseResult.Success(totalReward))
        }
    }

    private suspend fun connectGooglePlayIfNeeded() = suspendCancellableCoroutine { continuation ->
        if (billingClient.isReady) {
            continuation.resume(Result.success(Unit))
            return@suspendCancellableCoroutine
        }

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    continuation.resume(Unit)
                } else {
                    continuation.resumeWithException(Exception("Billing setup failed: ${result.debugMessage}"))
                }
            }

            override fun onBillingServiceDisconnected() {}
        })
    }

    private fun convertToPieceProduct(
        productDetail: ProductDetails,
        serverProduct: Product
    ): PieceProduct? {
        val offer = productDetail.oneTimePurchaseOfferDetails ?: return null

        return when (serverProduct) {
            is Product.BasicCashProduct -> {
                NormalProduct(
                    id = serverProduct.uuid,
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
                PromotionProduct(
                    id = serverProduct.uuid,
                    detail = productDetail,
                    price = offer.formattedPrice,
                    imageUrl = serverProduct.imageUrl
                )
            }
        }
    }
}