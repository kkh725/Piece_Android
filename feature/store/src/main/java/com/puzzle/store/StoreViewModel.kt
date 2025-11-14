package com.puzzle.store

import androidx.lifecycle.viewModelScope
import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.model.NormalProduct
import com.puzzle.billing.model.PromotionProduct
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.UserRepository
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
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    internal val billingHelper: BillingHelper,
) : BaseViewModel<StoreState, StoreIntent>(StoreState()) {

    private val _sideEffects = Channel<StoreSideEffect>(BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val job1 = launch { getUserPuzzle() }
            val job2 = launch { getAvailableProducts() }

            joinAll(job1, job2)
            setState { copy(isLoading = false) }
        }

        viewModelScope.launch {
            collectPurchaseProducts()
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

            StoreIntent.DismissPurchaseDialog -> setState { copy(purchasedPuzzleCount = 0) }
        }
    }

    private suspend fun collectPurchaseProducts() {
        billingHelper.purchaseProduct.collectLatest { product ->
            if (product != null) {
                suspendRunCatching {
                    billingHelper.verifyPurchaseProduct(product)
                }.onSuccess { verifyPurchaseProduct ->
                    getUserPuzzle()
                    setState { copy(purchasedPuzzleCount = verifyPurchaseProduct.rewardPuzzleCount) }
                }.onFailure {
                    errorHelper.sendError(it)
                }
            }
        }
    }

    private suspend fun getAvailableProducts() {
        suspendRunCatching {
            val availableProducts = billingHelper.getAvailableProducts()
            billingHelper.processAvailableProducts(availableProducts)
        }.onSuccess { products ->
            val promotionProductList =
                products.filterIsInstance<PromotionProduct>().toImmutableList()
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

    private suspend fun getUserPuzzle() {
        suspendRunCatching {
            userRepository.getUserPuzzle()
        }.onSuccess { userPuzzle ->
            setState { copy(puzzleCount = userPuzzle.count) }
        }.onFailure { errorHelper.sendError(it) }
    }

    override fun onCleared() {
        super.onCleared()
        billingHelper.release()
    }
}

