package com.puzzle.matching.graph.main

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleStartEffect
import com.airbnb.mvrx.compose.collectAsState
import com.airbnb.mvrx.compose.mavericksViewModel
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.event.SnackBarType
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus.WAITING
import com.puzzle.matching.graph.detail.contract.MatchingDetailState.MatchingDetailPage
import com.puzzle.matching.graph.main.contract.MatchingIntent
import com.puzzle.matching.graph.main.contract.MatchingState
import com.puzzle.matching.graph.main.contract.MatchingState.MatchingStatus
import com.puzzle.matching.graph.main.page.MatchingLoadingScreen
import com.puzzle.matching.graph.main.page.MatchingPendingScreen
import com.puzzle.matching.graph.main.page.MatchingUserScreen
import com.puzzle.matching.graph.main.page.MatchingWaitingScreen

@Composable
internal fun MatchingRoute(
    viewModel: MatchingViewModel = mavericksViewModel(),
) {
    val state by viewModel.collectAsState()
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
                    msg = context.getString(com.puzzle.designsystem.R.string.back_description),
                    type = SnackBarType.TextOnly,
                )
            )
        }
        backPressedTime = System.currentTimeMillis()
    }

    MatchingScreen(
        state = state,
        onButtonClick = { viewModel.onIntent(MatchingIntent.OnButtonClick) },
        onMatchingDetailClick = { viewModel.onIntent(MatchingIntent.OnMatchingDetailClick) },
        onCheckMyProfileClick = { viewModel.onIntent(MatchingIntent.OnCheckMyProfileClick) },
        onEditProfileClick = { viewModel.onIntent(MatchingIntent.OnEditProfileClick) },
        onNotificationClick = { viewModel.onIntent(MatchingIntent.OnNotificationClick) },
    )
}

@Composable
internal fun MatchingScreen(
    state: MatchingState,
    onButtonClick: () -> Unit,
    onMatchingDetailClick: () -> Unit,
    onCheckMyProfileClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
) {
    when (state.matchingStatus) {
        MatchingStatus.LOADING -> MatchingLoadingScreen(isNotificationEnabled = state.isNotificationEnabled)
        MatchingStatus.PENDING -> MatchingPendingScreen(
            isNotificationEnabled = state.isNotificationEnabled,
            isImageRejected = state.rejectReason.reasonImage,
            isDescriptionRejected = state.rejectReason.reasonValues,
            onCheckMyProfileClick = onCheckMyProfileClick,
            onNotificationClick = onNotificationClick,
            onEditProfileClick = onEditProfileClick,
        )

        MatchingStatus.WAITING -> MatchingWaitingScreen(
            isNotificationEnabled = state.isNotificationEnabled,
            onNotificationClick = onNotificationClick,
            onCheckMyProfileClick = onCheckMyProfileClick,
            remainTime = state.formattedRemainWaitingTime,
        )

        MatchingStatus.USER -> MatchingUserScreen(
            isNotificationEnabled = state.isNotificationEnabled,
            matchInfo = state.matchInfo!!,
            remainTime = state.formattedRemainWaitingTime,
            onButtonClick = onButtonClick,
            onNotificationClick = onNotificationClick,
            onMatchingDetailClick = onMatchingDetailClick,
        )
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
            isNotificationEnabled = true,
            isImageRejected = false,
            isDescriptionRejected = false,
            onCheckMyProfileClick = {},
            onEditProfileClick = {},
            onNotificationClick = {},
        )
    }
}

@Preview
@Composable
private fun PreviewMatchingWaitingScreen() {
    PieceTheme {
        MatchingWaitingScreen(
            isNotificationEnabled = true,
            onCheckMyProfileClick = {},
            onNotificationClick = {},
            remainTime = " 00:00:00 ",
        )
    }
}

@Preview
@Composable
private fun PreviewMatchingLoadingScreen() {
    PieceTheme {
        MatchingLoadingScreen(isNotificationEnabled = true)
    }
}

@Preview
@Composable
private fun PreviewMatchingUserScreen() {
    PieceTheme {
        MatchingUserScreen(
            isNotificationEnabled = true,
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
            onNotificationClick = {},
            remainTime = " 00:00:00 ",
        )
    }
}
