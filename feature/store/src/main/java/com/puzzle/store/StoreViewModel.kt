package com.puzzle.store

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.puzzle.billing.BillingHelper
import com.puzzle.billing.model.NormalProduct
import com.puzzle.billing.model.PromotionProduct
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.PaymentRepository
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.SettingGraph
import com.puzzle.store.contract.StoreIntent
import com.puzzle.store.contract.StoreSideEffect
import com.puzzle.store.contract.StoreState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    internal val billingHelper: BillingHelper,
) : BaseViewModel<StoreState, StoreIntent>(StoreState()) {

    private val _sideEffects = Channel<StoreSideEffect>(BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        viewModelScope.launch {
            launch { getAvailableProducts() }
            launch { collectPurchaseProducts() }
        }
    }

    override suspend fun processIntent(intent: StoreIntent) {
        when (intent) {
            StoreIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)
            StoreIntent.OnInquiryClick -> navigationHelper.navigate(
                To(
                    SettingGraph.WebViewRoute(
                        title = "문의하기",
                        url = BuildConfig.PIECE_CHANNEL_TALK_URL,
                    )
                )
            )

            is StoreIntent.OnPurchaseClick ->
                _sideEffects.send(StoreSideEffect.PurchaseProduct(intent.purchaseProduct))
        }
    }

    private suspend fun collectPurchaseProducts() {
        Log.d("TAG", "getAvailableProducts: dd2")

        billingHelper.purchaseProduct.collectLatest { product ->
            if (product != null) {
                suspendRunCatching {
                    Log.d("TAG", "getAvailableProducts: dd3")
                    paymentRepository.purchaseProduct(product)
                }.onSuccess {
                    Log.d(this@StoreViewModel.javaClass.name, "purchaseProduct api success")
                }.onFailure {
                    Log.e(this@StoreViewModel.javaClass.name, "purchaseProduct api fail")
                    errorHelper.sendError(it)
                }
            }
        }
    }

    private suspend fun getAvailableProducts() {
        suspendRunCatching {
            val availableProducts = paymentRepository.getAvailableProduct()
            billingHelper.getAvailableProducts(availableProducts)

        }.onSuccess { products ->
            val promotionProductList = products.filterIsInstance<PromotionProduct>().toImmutableList()
            val normalProductList = products.filterIsInstance<NormalProduct>().toImmutableList()

            setState {
                copy(
                    promotionProductList = promotionProductList,
                    normalProductList = normalProductList
                )
            }
        }.onFailure {
            errorHelper.sendError(it)
        }
    }
}

