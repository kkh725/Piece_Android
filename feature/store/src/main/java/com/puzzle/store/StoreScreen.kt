@file:OptIn(ExperimentalLayoutApi::class, ExperimentalLayoutApi::class)

package com.puzzle.store

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.ui.blur
import com.puzzle.common.ui.repeatOnStarted
import com.puzzle.store.contract.StoreIntent
import com.puzzle.store.contract.StoreSideEffect
import com.puzzle.store.contract.StoreState
import com.puzzle.store.ui.AdaptiveLayout
import com.puzzle.store.ui.dialog.PurchaseSuccessDialog
import com.puzzle.store.ui.page.CompactStoreScreen
import com.puzzle.store.ui.page.ExpandedStoreScreen

@Composable
internal fun StoreRoute(viewModel: StoreViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    BackHandler(enabled = state.isPurchase) {}

    LaunchedEffect(viewModel) {
        lifecycleOwner.repeatOnStarted {
            viewModel.sideEffects.collect { sideEffect ->
                when (sideEffect) {
                    is StoreSideEffect.PurchaseProduct -> viewModel.billingHelper.purchaseProduct(
                        activity = activity,
                        purchaseProduct = sideEffect.product,
                        userId = sideEffect.userId
                    )
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        StoreScreen(
            state = state,
            onIntent = viewModel::onIntent
        )

        if (state.isPurchase) {
            SpinnerOverlay()
        }

        if (state.isShowPurchaseDialog) {
            PurchaseSuccessDialog(
                purchasedPuzzleCount = state.purchasedPuzzleCount,
                onDismiss = { viewModel.onIntent(StoreIntent.DismissPurchaseDialog) },
                onHomeClick = { viewModel.onIntent(StoreIntent.OnBackClick) }
            )
        }
    }
}

@Composable
private fun StoreScreen(
    state: StoreState,
    onIntent: (StoreIntent) -> Unit
) {
    AdaptiveLayout(
        compactContent = {
            CompactStoreScreen(
                state = state,
                onBackClick = { onIntent(StoreIntent.OnBackClick) },
                onInquiryClick = { onIntent(StoreIntent.OnInquiryClick) },
                onPurchaseClick = { onIntent(StoreIntent.OnPurchaseClick(it)) },
                modifier = Modifier.blur(state.isShowPurchaseDialog)
            )
        },
        expandedContent = {
            ExpandedStoreScreen(
                state = state,
                onBackClick = { onIntent(StoreIntent.OnBackClick) },
                onInquiryClick = { onIntent(StoreIntent.OnInquiryClick) },
                onPurchaseClick = { onIntent(StoreIntent.OnPurchaseClick(it)) },
                modifier = Modifier.blur(state.isShowPurchaseDialog)
            )
        }
    )

    TrackScreenViewEvent(
        key = Unit,
        screenName = "store_main"
    )
}

@Composable
private fun SpinnerOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
        )
    }
}