package com.puzzle.store

import androidx.lifecycle.viewModelScope
import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.model.NormalProduct
import com.puzzle.billing.model.PromotionProduct
import com.puzzle.billing.model.PurchaseResult
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.SnackBarState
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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val navigationHelper: NavigationHelper,
    internal val eventHelper: EventHelper,
    private val errorHelper: ErrorHelper,
    internal val billingHelper: BillingHelper,
) : BaseViewModel<StoreState, StoreIntent>(StoreState()) {

    private val _sideEffects = Channel<StoreSideEffect>(BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val getUserPuzzleJob = launch { fetchUserPuzzle() }
            val getAvailableProductsJob = launch { getAvailableProducts() }
            val getUserInfoJob = launch { getUserInfo() }

            joinAll(getUserPuzzleJob, getAvailableProductsJob, getUserInfoJob)
            setState { copy(isLoading = false) }
        }

        viewModelScope.launch {
            collectPurchaseResult()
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

            is StoreIntent.OnPurchaseClick -> {

                setState { copy(isPurchase = true) }

                _sideEffects.send(
                    StoreSideEffect.PurchaseProduct(
                        intent.purchaseProduct,
                        currentState.userId.toString()
                    )
                )
            }
            StoreIntent.DismissPurchaseDialog -> setState { copy(purchasedPuzzleCount = 0) }
        }
    }

    private suspend fun collectPurchaseResult() {
        billingHelper.purchaseResult.collect { result ->
            setState { copy(isPurchase = false) }
            when (result) {
                is PurchaseResult.Success -> {
                    fetchUserPuzzle()
                    setState {
                        copy(purchasedPuzzleCount = result.rewardPuzzle)
                    }
                }
                is PurchaseResult.Failure -> {
                    errorHelper.sendError(result.throwable)
                }

                PurchaseResult.Pending -> {
                    eventHelper.sendEvent(
                        PieceEvent.ShowSnackBar(
                            SnackBarState.Info("결제가 진행 중입니다.\n완료 시 퍼즐이 자동으로 지급됩니다.")
                        )
                    )
                }

                PurchaseResult.Cancelled -> {}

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

    private suspend fun fetchUserPuzzle() {
        suspendRunCatching {
            userRepository.getUserPuzzle()
        }.onSuccess { userPuzzle ->
            setState { copy(puzzleCount = userPuzzle.count) }
        }.onFailure { errorHelper.sendError(it) }
    }

    private suspend fun getUserInfo() {
        suspendRunCatching {
            userRepository.getUserInfo()
        }.onSuccess { userInfo ->
            setState { copy(userId = userInfo.userId) }
        }.onFailure {
            errorHelper.sendError(it)
        }
    }

}