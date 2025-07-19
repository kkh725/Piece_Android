package com.puzzle.setting.graph.withdraw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.ui.PiecePageTransitionAnimation
import com.puzzle.common.ui.addFocusCleaner
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.setting.graph.withdraw.bottomsheet.PartnerFoundWayBottomSheet
import com.puzzle.setting.graph.withdraw.contract.WithdrawIntent
import com.puzzle.setting.graph.withdraw.contract.WithdrawPage
import com.puzzle.setting.graph.withdraw.contract.WithdrawReason
import com.puzzle.setting.graph.withdraw.contract.WithdrawState
import com.puzzle.setting.graph.withdraw.page.ConfirmPage
import com.puzzle.setting.graph.withdraw.page.ReasonPage

@Composable
internal fun WithdrawRoute(
    viewModel: WithdrawViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    WithdrawScreen(
        state = state,
        onReasonsClick = { viewModel.onIntent(WithdrawIntent.OnReasonsClick(it)) },
        onFoundPartnerClick = {
            viewModel.onIntent(WithdrawIntent.OnPartnerFoundingClick({
                PartnerFoundWayBottomSheet(
                    onButtonClicked = { viewModel.onIntent(WithdrawIntent.OnFoundPartnerMethodClick(it)) }
                )
            }))
        },
        updateReason = { viewModel.onIntent(WithdrawIntent.UpdateReason(it)) },
        onWithdrawClick = { viewModel.onIntent(WithdrawIntent.OnWithdrawClick) },
        onNextClick = { viewModel.onIntent(WithdrawIntent.OnNextClick) },
        onBackClick = { viewModel.onIntent(WithdrawIntent.onBackClick) },
    )
}

@Composable
private fun WithdrawScreen(
    state: WithdrawState,
    onReasonsClick: (WithdrawReason) -> Unit,
    onFoundPartnerClick: () -> Unit,
    updateReason: (String) -> Unit,
    onWithdrawClick: () -> Unit,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    PiecePageTransitionAnimation(
        targetState = state.currentPage,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PieceTheme.colors.white)
                .addFocusCleaner(focusManager)
                .imePadding(),
        ) {
            PieceSubBackTopBar(
                title = stringResource(R.string.withdraw_page),
                onBackClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            )

            HorizontalDivider(
                color = PieceTheme.colors.light2,
                thickness = 1.dp,
            )

            when (it) {
                WithdrawPage.REASON -> ReasonPage(
                    selectedReason = state.selectedReason,
                    reason = state.reason,
                    onReasonsClick = onReasonsClick,
                    onFoundPartnerClick = onFoundPartnerClick,
                    updateReason = updateReason,
                    onNextClick = onNextClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                )

                WithdrawPage.CONFIRM -> ConfirmPage(
                    onWithdrawClick = onWithdrawClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                )
            }
        }
    }

    TrackScreenViewEvent(
        key = state.currentPage,
        screenName = when (state.currentPage) {
            WithdrawPage.REASON -> "withdrawal_reason"
            WithdrawPage.CONFIRM -> "withdrawal_confirm"
        }
    )
}

@Preview
@Composable
private fun PreviewSettingScreen() {
    PieceTheme {
        WithdrawScreen(
            state = WithdrawState(
                isLoading = false,
                selectedReason = null,
            ),
            onReasonsClick = {},
            onWithdrawClick = {},
            onFoundPartnerClick = {},
            onNextClick = {},
            onBackClick = {},
            updateReason = {},
        )
    }
}
