package com.puzzle.matching.graph.main

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.ui.SnackBarState
import com.puzzle.common.ui.blur
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceMainTopBar
import com.puzzle.designsystem.component.PiecePuzzleTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus.WAITING
import com.puzzle.matching.graph.detail.dialog.AcceptMatchingDialog
import com.puzzle.matching.graph.main.contract.MatchingIntent
import com.puzzle.matching.graph.main.contract.MatchingState
import com.puzzle.matching.graph.main.contract.MatchingState.MatchingStatus
import com.puzzle.matching.graph.main.page.MatchingLoadingScreen
import com.puzzle.matching.graph.main.page.MatchingPendingScreen
import com.puzzle.matching.graph.main.page.MatchingUserScreen
import com.puzzle.matching.graph.main.page.MatchingWaitingScreen

@Composable
internal fun MatchingRoute(
    viewModel: MatchingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var backPressedTime by remember { mutableLongStateOf(0L) }
    val context = LocalContext.current

    LifecycleStartEffect(viewModel) {
        viewModel.initMatchInfo()

        onStopOrDispose { viewModel.stopTimer() }
    }

    BackHandler {
        if (System.currentTimeMillis() - backPressedTime <= 2000L) {
            (context as Activity).finish()
        } else {
            viewModel.eventHelper.sendEvent(
                PieceEvent.ShowSnackBar(
                    SnackBarState.TextOnly(context.getString(R.string.back_description))
                )
            )
        }
        backPressedTime = System.currentTimeMillis()
    }

    MatchingScreen(
        state = state,
        onButtonClick = { viewModel.onIntent(MatchingIntent.OnButtonClick) },
        onStoreClick = { viewModel.onIntent(MatchingIntent.OnStoreClick) },
        onMatchingDetailClick = { viewModel.onIntent(MatchingIntent.OnMatchingDetailClick) },
        onCheckMyProfileClick = { viewModel.onIntent(MatchingIntent.OnCheckMyProfileClick) },
        onEditProfileClick = { viewModel.onIntent(MatchingIntent.OnEditProfileClick) },
        onNotificationClick = { viewModel.onIntent(MatchingIntent.OnNotificationClick) },
        onNoticeClick = { viewModel.onIntent(MatchingIntent.OnNoticeClick) },
    )
}

@Composable
internal fun MatchingScreen(
    state: MatchingState,
    onButtonClick: () -> Unit,
    onStoreClick: () -> Unit,
    onMatchingDetailClick: () -> Unit,
    onCheckMyProfileClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onNoticeClick: () -> Unit,
) {
    var isShowDialog by remember { mutableStateOf(false) }

    if (isShowDialog) {
        AcceptMatchingDialog(
            nickname = state.matchInfo?.nickname,
            onDismissRequest = { isShowDialog = false },
            onAcceptClick = {
                isShowDialog = false
                onButtonClick()
            },
        )
    }

    Column (
        modifier = Modifier
            .fillMaxSize()
            .background(PieceTheme.colors.black)
            .blur(isBlur = isShowDialog)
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
                            painter = painterResource(R.drawable.ic_alarm_black),
                            contentDescription = "알람",
                            colorFilter = ColorFilter.tint(PieceTheme.colors.white),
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
                    count = 22,
                    chipColor = PieceTheme.colors.white.copy(alpha = 0.1f),
                    contentColor = PieceTheme.colors.white,
                    rightComponent = {
                        Image(
                            painter = painterResource(R.drawable.ic_alarm_black),
                            contentDescription = "알람",
                            colorFilter = ColorFilter.tint(PieceTheme.colors.white),
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { onNotificationClick() },
                        )
                    },
                    onStoreClick = { onStoreClick() },
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        }

        // Body
        when (state.matchingStatus) {
            MatchingStatus.LOADING -> MatchingLoadingScreen()
            MatchingStatus.PENDING -> MatchingPendingScreen(
                isImageRejected = state.rejectReason.reasonImage,
                isDescriptionRejected = state.rejectReason.reasonValues,
                onCheckMyProfileClick = onCheckMyProfileClick,
                onEditProfileClick = onEditProfileClick,
            )

            MatchingStatus.WAITING -> MatchingWaitingScreen(
                onCheckMyProfileClick = onCheckMyProfileClick,
                remainTime = state.formattedRemainWaitingTime,
            )

            MatchingStatus.USER -> MatchingUserScreen(
                matchInfo = state.matchInfo!!,
                remainTime = state.formattedRemainWaitingTime,
                onButtonClick = onButtonClick,
                onMatchingDetailClick = onMatchingDetailClick,
                showDialog = { isShowDialog = true },
            )
        }
    }

    TrackScreenViewEvent(
        key = state.matchingStatus,
        screenName = when (state.matchingStatus) {
            MatchingStatus.LOADING -> "match_main_loading"
            MatchingStatus.PENDING -> "match_main_no_match"
            MatchingStatus.WAITING -> "match_main_reviewing"
            MatchingStatus.USER -> "match_main_home"
        }
    )
}

@Preview
@Composable
private fun PreviewMatchingPendingScreen() {
    PieceTheme {
        MatchingPendingScreen(
            isImageRejected = false,
            isDescriptionRejected = false,
            onCheckMyProfileClick = {},
            onEditProfileClick = {},
        )
    }
}

@Preview
@Composable
private fun PreviewMatchingWaitingScreen() {
    PieceTheme {
        MatchingWaitingScreen(
            onCheckMyProfileClick = {},
            remainTime = " 00:00:00 ",
        )
    }
}

@Preview
@Composable
private fun PreviewMatchingLoadingScreen() {
    PieceTheme { MatchingLoadingScreen() }
}

@Preview
@Composable
private fun PreviewMatchingUserScreen() {
    PieceTheme {
        MatchingUserScreen(
            matchInfo = MatchInfo(
                matchId = 1,
                matchedUserId = 1,
                matchStatus = WAITING,
                description = "음악과 요리를 좋아하는",
                nickname = "수줍은 수달",
                birthYear = "02",
                location = "광주광역시",
                job = "학생",
                blocked = false,
                matchedValueCount = 7,
                matchedValueList = listOf(
                    "바깥 데이트 스킨십도 가능",
                    "함께 술을 즐기고 싶어요",
                    "커밍아웃은 가까운 친구에게만 했어요",
                ),
            ),
            onButtonClick = {},
            onMatchingDetailClick = {},
            showDialog = {},
            remainTime = " 00:00:00 ",
        )
    }
}
