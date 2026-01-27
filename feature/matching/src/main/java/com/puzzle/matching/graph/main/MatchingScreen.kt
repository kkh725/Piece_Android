package com.puzzle.matching.graph.main

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.event.PieceEvent.ShowSnackBar
import com.puzzle.common.ui.SnackBarState
import com.puzzle.common.ui.blur
import com.puzzle.common.ui.clickable
import com.puzzle.common.ui.repeatOnStarted
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceMainTopBar
import com.puzzle.designsystem.component.PiecePuzzleTopBar
import com.puzzle.designsystem.component.PieceSpinnerOverlay
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus.BEFORE_OPEN
import com.puzzle.domain.model.match.MatchStatus.GREEN_LIGHT
import com.puzzle.domain.model.match.MatchStatus.MATCHED
import com.puzzle.matching.graph.detail.common.constant.PurchaseType
import com.puzzle.matching.graph.detail.common.contract.effect.getMessage
import com.puzzle.matching.graph.detail.common.contract.effect.handle
import com.puzzle.matching.graph.detail.dialog.InsufficientPuzzleDialog
import com.puzzle.matching.graph.detail.dialog.PurchaseDialog
import com.puzzle.matching.graph.main.component.card.sampleMatchInfo
import com.puzzle.matching.graph.main.constant.MatchingDialogType
import com.puzzle.matching.graph.main.constant.MatchingDialogType.*
import com.puzzle.matching.graph.main.contract.MatchingIntent
import com.puzzle.matching.graph.main.contract.MatchingState
import com.puzzle.matching.graph.main.contract.MatchingState.MatchingStatus
import com.puzzle.matching.graph.main.dialog.MatchingPoolEmptyDialog
import com.puzzle.matching.graph.main.page.MatchingCardsLoadingScreen
import com.puzzle.matching.graph.main.page.MatchingPendingScreen
import com.puzzle.matching.graph.main.page.MatchingUserScreen
import com.puzzle.matching.graph.main.page.MatchingWaitingScreen
import kotlinx.collections.immutable.persistentHashMapOf
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch

@Composable
internal fun MatchingRoute(
    viewModel: MatchingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var backPressedTime by remember { mutableLongStateOf(0L) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LifecycleStartEffect(viewModel) {
        viewModel.fetchMatchInfo()
        viewModel.fetchFreeMatch()
        viewModel.fetchNotificationsCount()

        onStopOrDispose { viewModel.stopTimerList() }
    }

    LaunchedEffect(viewModel) {
        lifecycleOwner.repeatOnStarted {
            launch {
                viewModel.sideEffect.collect { effect ->
                    val message = effect.getMessage(context)

                    effect.handle(
                        onInfo = { viewModel.eventHelper.sendEvent(ShowSnackBar(SnackBarState.Info(message))) },
                        onTextOnly = { viewModel.eventHelper.sendEvent(ShowSnackBar(SnackBarState.TextOnly(message))) },
                        onMatching = { _, _ -> viewModel.eventHelper.sendEvent(ShowSnackBar(SnackBarState.Matching(message))) }
                    )
                }
            }
            launch {
                lifecycleOwner.repeatOnStarted { viewModel.collectPurchaseResult() }
            }
        }
    }

    BackHandler {
        if (System.currentTimeMillis() - backPressedTime <= 2000L) {
            (context as Activity).finish()
        } else {
            viewModel.eventHelper.sendEvent(
                ShowSnackBar(
                    SnackBarState.TextOnly(context.getString(R.string.back_description))
                )
            )
        }
        backPressedTime = System.currentTimeMillis()
    }

    MatchingScreen(
        state = state,
        onMatchingCardClick = { viewModel.onIntent(MatchingIntent.OnMatchingCardClick(it)) },
        onNewMatchingCardClick = { viewModel.onIntent(MatchingIntent.OnNewMatchingCardClick) },
        onAcceptClick = { viewModel.onIntent(MatchingIntent.OnConfirmDialogClick(it)) },
        onDisMissClick = { viewModel.onIntent(MatchingIntent.OnDisMissClick) },
        onStoreClick = { viewModel.onIntent(MatchingIntent.OnStoreClick) },
        onCheckMyProfileClick = { viewModel.onIntent(MatchingIntent.OnCheckMyProfileClick) },
        onEditProfileClick = { viewModel.onIntent(MatchingIntent.OnEditProfileClick) },
        onNotificationClick = { viewModel.onIntent(MatchingIntent.OnNotificationClick) },
        onPullToRefresh = { viewModel.onIntent(MatchingIntent.OnPullToRefresh) },
    )
}

@Composable
internal fun MatchingScreen(
    state: MatchingState,
    onMatchingCardClick: (MatchInfo) -> Unit,
    onNewMatchingCardClick: () -> Unit,
    onAcceptClick: (MatchingDialogType) -> Unit,
    onDisMissClick: () -> Unit,
    onStoreClick: () -> Unit,
    onCheckMyProfileClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onPullToRefresh: () -> Unit,
) {
    val analyticsHelper = LocalAnalyticsHelper.current

    val screenName = when (state.matchingStatus) {
        MatchingStatus.LOADING -> "match_main_loading"
        MatchingStatus.PENDING -> "match_main_reviewing"
        MatchingStatus.WAITING -> "match_main_no_match"
        MatchingStatus.USER -> "match_main_home"
    }

    val onNewMatchingCardClick = {
        onNewMatchingCardClick()

        val buttonName = if (state.canFreeMatch) "new_matching_free" else "new_matching_purchase"

        analyticsHelper.trackClickEvent(
            screenName = screenName,
            buttonName = buttonName,
        )
    }

    val alarmRes = if (state.hasUnreadNotifications) R.drawable.ic_alarm_unread
    else R.drawable.ic_alarm

    if (state.isShowDialog) {
        when (state.dialogType) {
            is NewMatching -> PurchaseDialog(
                purchaseType = PurchaseType.PURCHASE_NEW_MATCH,
                onDismissRequest = onDisMissClick,
                onAcceptClick = { onAcceptClick(NewMatching) }
            )

            is Contact -> PurchaseDialog(
                nickname = state.dialogType.match.nickname,
                purchaseType = PurchaseType.PURCHASE_CONTACT,
                onDismissRequest = onDisMissClick,
                onAcceptClick = { onAcceptClick(Contact(state.dialogType.match)) }
            )

            InSufficient -> InsufficientPuzzleDialog(
                entryRouteForLog = screenName,
                onDismissRequest = onDisMissClick,
                onAcceptClick = { onAcceptClick(InSufficient) }
            )

            is MatchingPoolEmpty -> MatchingPoolEmptyDialog(
                matchingPoolEmptyType = state.dialogType.matchingPoolEmptyType,
                onNextTryClick = {
                    onAcceptClick(state.dialogType)
                    analyticsHelper.trackClickEvent(
                        screenName = "matching_pool_empty_dialog",
                        buttonName = "next_try",
                    )
                }
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PieceTheme.colors.black)
                .blur(isBlur = state.isShowDialog)
                .padding(horizontal = 20.dp)
        ) {
            // TopBar
            when (state.matchingStatus) {
                MatchingStatus.LOADING, MatchingStatus.PENDING -> {
                    PieceMainTopBar(
                        title = stringResource(R.string.matching_title),
                        textStyle = PieceTheme.typography.branding,
                        titleColor = PieceTheme.colors.white,
                        rightComponent = {
                            Image(
                                painter = painterResource(alarmRes),
                                contentDescription = "알람",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { onNotificationClick() },
                            )
                        },
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }

                MatchingStatus.USER, MatchingStatus.WAITING -> {
                    PiecePuzzleTopBar(
                        count = state.puzzleCount,
                        chipColor = PieceTheme.colors.white.copy(alpha = 0.1f),
                        contentColor = PieceTheme.colors.white,
                        rightComponent = {
                            Image(
                                painter = painterResource(alarmRes),
                                contentDescription = "알람",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { onNotificationClick() },
                            )
                        },
                        onStoreClick = onStoreClick,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }
            }

            // Body
            when (state.matchingStatus) {
                MatchingStatus.LOADING -> MatchingCardsLoadingScreen()

                MatchingStatus.PENDING -> MatchingPendingScreen(
                    isRefreshing = state.isRefreshing,
                    isImageRejected = state.rejectReason.reasonImage,
                    isDescriptionRejected = state.rejectReason.reasonValues,
                    onCheckMyProfileClick = onCheckMyProfileClick,
                    onEditProfileClick = onEditProfileClick,
                    onPullToRefresh = onPullToRefresh
                )

                MatchingStatus.WAITING -> MatchingWaitingScreen(
                    isRefreshing = state.isRefreshing,
                    onCheckMyProfileClick = onCheckMyProfileClick,
                    onNewMatchingCardClick = onNewMatchingCardClick,
                    canFreeMatch = state.canFreeMatch,
                    onPullToRefresh = onPullToRefresh
                )

                MatchingStatus.USER -> MatchingUserScreen(
                    isRefreshing = state.isRefreshing,
                    canFreeMatch = state.canFreeMatch,
                    matchInfoList = state.matchInfoList,
                    remainTimeHashMap = state.formattedRemainingTimeMap,
                    onMatchingCardClick = onMatchingCardClick,
                    onNewMatchingCardClick = onNewMatchingCardClick,
                    onPullToRefresh = onPullToRefresh
                )
            }
        }

        if (state.isInProgress) PieceSpinnerOverlay()
    }

    TrackScreenViewEvent(
        key = state.matchingStatus,
        screenName = screenName
    )
}

@Preview
@Composable
private fun PreviewMatchingPendingScreen() {
    PieceTheme {
        MatchingPendingScreen(
            isRefreshing = false,
            isImageRejected = false,
            isDescriptionRejected = false,
            onCheckMyProfileClick = {},
            onEditProfileClick = {},
            onPullToRefresh = { }
        )
    }
}

@Preview
@Composable
private fun PreviewMatchingWaitingScreen() {
    PieceTheme {
        MatchingWaitingScreen(
            canFreeMatch = false,
            isRefreshing = false,
            onCheckMyProfileClick = {},
            onNewMatchingCardClick = {},
            onPullToRefresh = { }
        )
    }
}

@Preview
@Composable
private fun PreviewMatchingWaitingLoadingScreen() {
    PieceTheme { MatchingCardsLoadingScreen() }
}

@Preview
@Composable
private fun PreviewMatchingUserScreen() {
    PieceTheme {
        MatchingUserScreen(
            matchInfoList = persistentListOf(
                sampleMatchInfo(0, MATCHED, isExpanded = true),
                sampleMatchInfo(1, BEFORE_OPEN, isExpanded = false),
                sampleMatchInfo(2, GREEN_LIGHT, isExpanded = false),
            ),
            remainTimeHashMap = persistentHashMapOf(3 to "00:00:01", 1 to "00:10:02"),
            onMatchingCardClick = {},
            onNewMatchingCardClick = {},
            canFreeMatch = false,
            isRefreshing = false,
            onPullToRefresh = {}
        )
    }
}
