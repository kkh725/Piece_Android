package com.puzzle.store

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PiecePuzzleTopBar
import com.puzzle.store.contract.StoreIntent
import com.puzzle.store.contract.StoreState

@Composable
internal fun StoreRoute(viewModel: StoreViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    StoreScreen(
        state = state,
        onBackClick = { viewModel.onIntent(StoreIntent.OnBackClick) },
    )
}

@Composable
private fun StoreScreen(
    state: StoreState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
    ) {
        PiecePuzzleTopBar(
            count = 22,
            leftComponent = {
                Image(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = "뒤로 가기 버튼",
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onBackClick() }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        )

        Column(modifier = Modifier.fillMaxWidth()) {

        }
    }
}
