@file:OptIn(ExperimentalLayoutApi::class)

package com.puzzle.store

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PiecePuzzleTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.store.contract.StoreIntent
import com.puzzle.store.contract.StoreState
import com.puzzle.store.ui.card.PromotionStoreCard
import com.puzzle.store.ui.card.StoreCard
import com.puzzle.store.ui.text.DescriptionText

@Composable
internal fun StoreRoute(viewModel: StoreViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    StoreScreen(
        state = state,
        onBackClick = { viewModel.onIntent(StoreIntent.OnBackClick) },
        onInquiryClick = { viewModel.onIntent(StoreIntent.OnInquiryClick) },
    )
}

@Composable
private fun StoreScreen(
    state: StoreState,
    onBackClick: () -> Unit,
    onInquiryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PieceTheme.colors.light3)
            .padding(horizontal = 20.dp),
    ) {
        PiecePuzzleTopBar(
            count = 22,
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
                        .clickable { onBackClick() }
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 20.dp)
        ) {
            StoreCard()

            StoreDescription(onInquiryClick = onInquiryClick)
        }
    }
}

@Composable
private fun StoreCard() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        PromotionStoreCard(onClick = {})

        StoreCard(
            onClick = {},
            isOnSale = false,
        )

        StoreCard(
            onClick = {},
            isOnSale = true,
        )

        StoreCard(
            onClick = {},
            isOnSale = true,
        )

        StoreCard(
            onClick = {},
            isOnSale = true,
        )
    }
}

@Composable
private fun StoreDescription(onInquiryClick: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 12.dp, bottom = 60.dp),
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
private fun PreviewStoreScreen() {
    PieceTheme {
        StoreScreen(
            state = StoreState(),
            onBackClick = {},
            onInquiryClick = {},
        )
    }
}
