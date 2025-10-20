@file:OptIn(ExperimentalLayoutApi::class, ExperimentalLayoutApi::class)

package com.puzzle.store

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.billing.model.NormalProduct
import com.puzzle.billing.model.PieceProduct
import com.puzzle.billing.model.PromotionProduct
import com.puzzle.store.ui.AdaptiveLayout
import com.puzzle.common.ui.clickable
import com.puzzle.common.ui.repeatOnStarted
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceImage
import com.puzzle.designsystem.component.PiecePuzzleTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.store.contract.StoreIntent
import com.puzzle.store.contract.StoreSideEffect
import com.puzzle.store.contract.StoreState
import com.puzzle.store.ui.card.StoreCard
import com.puzzle.store.ui.text.DescriptionText
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun StoreRoute(viewModel: StoreViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.state.collectAsStateWithLifecycle()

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

    AdaptiveLayout(
        compactContent = {
            CompactStoreScreen(
                state = state,
                onBackClick = { viewModel.onIntent(StoreIntent.OnBackClick) },
                onInquiryClick = { viewModel.onIntent(StoreIntent.OnInquiryClick) },
                onPurchaseClick = { purchaseProduct ->
                    viewModel.onIntent(StoreIntent.OnPurchaseClick(purchaseProduct))
                },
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
            )
        }
    )
}

@Composable
private fun CompactStoreScreen(
    state: StoreState,
    onBackClick: () -> Unit,
    onInquiryClick: () -> Unit,
    onPurchaseClick: (PieceProduct) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PieceTheme.colors.light3)
            .padding(horizontal = 20.dp)
    ) {
        StoreTopBar(
            count = state.puzzleCount,
            onBackClick = onBackClick,
            modifier = modifier.padding(bottom = 20.dp)
        )

        PromotionProductList(
            promotionProductList = state.promotionProductList,
            onPurchaseClick = onPurchaseClick,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        NormalProductList(
            normalProductList = state.normalProductList,
            onPurchaseClick = onPurchaseClick
        )

        StoreDescription(
            onInquiryClick = onInquiryClick,
            modifier = Modifier.padding(top = 32.dp, bottom = 60.dp)
        )
    }
}

@Composable
private fun ExpandedStoreScreen(
    state: StoreState,
    onBackClick: () -> Unit,
    onInquiryClick: () -> Unit,
    onPurchaseClick: (PieceProduct) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PieceTheme.colors.light3)
            .padding(horizontal = 20.dp)
    ) {
        StoreTopBar(
            count = state.puzzleCount,
            onBackClick = onBackClick,
            modifier = modifier.padding(bottom = 20.dp)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            PromotionProductList(
                promotionProductList = state.promotionProductList,
                onPurchaseClick = onPurchaseClick,
                modifier = Modifier
            )

            Spacer(modifier = Modifier.width(40.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                NormalProductList(
                    normalProductList = state.normalProductList,
                    onPurchaseClick = onPurchaseClick,
                )

                StoreDescription(
                    onInquiryClick = onInquiryClick,
                    modifier = Modifier.padding(top = 32.dp, bottom = 60.dp)
                )
            }
        }
    }
}

@Composable
private fun StoreTopBar(
    count: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PiecePuzzleTopBar(
        count = count,
        chipColor = PieceTheme.colors.white,
        contentColor = PieceTheme.colors.black,
        isShowPlus = false,
        leftComponent = {
            Image(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = "뒤로 가기 버튼",
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(32.dp)
                    .clickable(onClick = onBackClick)
            )
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun PromotionProductList(
    promotionProductList: ImmutableList<PromotionProduct>,
    onPurchaseClick: (PieceProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(promotionProductList) { product ->
            PieceImage(
                model = product.imageUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPurchaseClick(product) }
            )
        }
    }
}

@Composable
private fun NormalProductList(
    normalProductList: ImmutableList<NormalProduct>,
    onPurchaseClick: (PieceProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(normalProductList) { product ->
            StoreCard(
                name = product.name,
                price = product.price,
                isOnSale = product.isOnSale,
                originPrice = product.originPrice,
                salePercent = product.salePercent,
                modifier = Modifier.clickable { onPurchaseClick(product) }
            )
        }
    }
}

@Composable
private fun StoreDescription(
    onInquiryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        DescriptionText(
            descriptionContent = {
                Text(
                    text = "구매한 퍼즐은 새로운 매칭 조각 열기, 연락처 확인하기, 사진 보기, 매칭 수락하기 등에 사용할 수 있습니다.",
                    style = PieceTheme.typography.bodySR,
                    color = PieceTheme.colors.dark2,
                )
            },
        )

        DescriptionText(
            descriptionContent = {
                Text(
                    text = "사용하지 않은 퍼즐에 한해, 구매일로부터 7일 이내 청약 철회가 가능합니다.",
                    style = PieceTheme.typography.bodySR,
                    color = PieceTheme.colors.dark2,
                )
            },
        )

        DescriptionText(
            descriptionContent = {
                FlowRow(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "결제에 문제가 있으신 경우, ",
                        style = PieceTheme.typography.bodySR,
                        color = PieceTheme.colors.dark2
                    )

                    Text(
                        text = "고객센터",
                        style = PieceTheme.typography.bodySR,
                        textDecoration = TextDecoration.Underline,
                        color = PieceTheme.colors.dark2,
                        modifier = Modifier.clickable { onInquiryClick() },
                    )

                    Text(
                        text = "로 문의 주세요.",
                        style = PieceTheme.typography.bodySR,
                        color = PieceTheme.colors.dark2
                    )
                }
            }
        )
    }
}

@Preview
@Composable
private fun PreviewCompactStoreScreen() {
    PieceTheme {
        CompactStoreScreen(
            state = StoreState(),
            onBackClick = {},
            onInquiryClick = {},
            onPurchaseClick = {},
        )
    }
}

@Preview(
    widthDp = 1092,  // 2184px / 2 (Compose는 dp 기준, 픽셀 밀도에 따라 조정)
    heightDp = 984,  // 1968px / 2
)
@Composable
private fun PreviewExpandedStoreScreen() {
    PieceTheme {
        ExpandedStoreScreen(
            state = StoreState(),
            onBackClick = {},
            onInquiryClick = {},
            onPurchaseClick = {},
        )
    }
}

