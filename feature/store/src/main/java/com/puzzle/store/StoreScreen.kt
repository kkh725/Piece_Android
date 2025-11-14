@file:OptIn(ExperimentalLayoutApi::class, ExperimentalLayoutApi::class)

package com.puzzle.store

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.common.ui.blur
import com.puzzle.common.ui.repeatOnStarted
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.store.contract.StoreIntent
import com.puzzle.store.contract.StoreSideEffect
import com.puzzle.store.ui.AdaptiveLayout
import com.puzzle.store.ui.dialog.PurchaseSuccessDialog
import com.puzzle.store.ui.page.CompactStoreLoadingScreen
import com.puzzle.store.ui.page.CompactStoreScreen
import com.puzzle.store.ui.page.ExpandedStoreLoadingScreen
import com.puzzle.store.ui.page.ExpandedStoreScreen
import kotlinx.coroutines.delay

@Composable
internal fun StoreRoute(viewModel: StoreViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showFullLoading by remember { mutableStateOf(false) }

    LaunchedEffect(state.isLoading) {
        if (state.isLoading) {
            showFullLoading = false
            delay(2000)
            showFullLoading = true
        } else {
            showFullLoading = false
        }
    }

    LaunchedEffect(viewModel) {
        lifecycleOwner.repeatOnStarted {
            viewModel.sideEffects.collect { sideEffect ->
                when (sideEffect) {
                    is StoreSideEffect.PurchaseProduct -> viewModel.billingHelper.purchaseProduct(
                        activity = activity,
                        purchaseProduct = sideEffect.product
                    )
                }
            }
        }
    }

    if (state.isShowPurchaseDialog) {
        PurchaseSuccessDialog(
            purchasedPuzzleCount = state.purchasedPuzzleCount,
            onDismiss = { viewModel.onIntent(StoreIntent.DismissPurchaseDialog) },
            onHomeClick = { viewModel.onIntent(StoreIntent.OnBackClick) }
        )
    }

    if (state.isLoading) {
        FullScreenLoading(showSpinner = !showFullLoading){
            AdaptiveLayout(
                compactContent = {
                    CompactStoreLoadingScreen { viewModel.onIntent(StoreIntent.OnBackClick) }
                },
                expandedContent = {
                    ExpandedStoreLoadingScreen { viewModel.onIntent(StoreIntent.OnBackClick) }
                }
            )
        }
    } else {
        AdaptiveLayout(
            compactContent = {
                CompactStoreScreen(
                    state = state,
                    onBackClick = { viewModel.onIntent(StoreIntent.OnBackClick) },
                    onInquiryClick = { viewModel.onIntent(StoreIntent.OnInquiryClick) },
                    onPurchaseClick = { purchaseProduct ->
                        viewModel.onIntent(StoreIntent.OnPurchaseClick(purchaseProduct))
                    },
                    modifier = Modifier.blur(state.isShowPurchaseDialog)
                )
            },
            expandedContent = {
                ExpandedStoreScreen(
                    state = state,
                    onBackClick = { viewModel.onIntent(StoreIntent.OnBackClick) },
                    onInquiryClick = { viewModel.onIntent(StoreIntent.OnInquiryClick) },
                    onPurchaseClick = { purchaseProduct ->
                        viewModel.onIntent(StoreIntent.OnPurchaseClick(purchaseProduct))
                    },
                    modifier = Modifier.blur(state.isShowPurchaseDialog)
                )
            }
        )
    }
}

@Composable
fun FullScreenLoading(
    showSpinner: Boolean,
    topPadding: Dp = 240.dp,
    content: @Composable () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PieceTheme.colors.light3),
        contentAlignment = Alignment.TopCenter
    ) {
        if (showSpinner) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = topPadding)
                    .size(32.dp)
            )
        } else {
            content()
        }
    }
}