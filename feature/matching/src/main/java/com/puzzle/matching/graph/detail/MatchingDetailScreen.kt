package com.puzzle.matching.graph.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.ui.LocalSystemBarState
import com.puzzle.common.ui.PiecePageTransitionAnimation
import com.puzzle.common.ui.SnackBarState
import com.puzzle.common.ui.blur
import com.puzzle.common.ui.clickable
import com.puzzle.common.ui.repeatOnStarted
import com.puzzle.common.ui.windowInsetsPadding
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceLoading
import com.puzzle.designsystem.component.PieceOutlinedButton
import com.puzzle.designsystem.component.PieceRoundingSolidButton
import com.puzzle.designsystem.component.PieceTimerWithCloseTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.matching.graph.detail.bottomsheet.MatchingDetailMoreBottomSheet
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.ACCEPT_MATCHING
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.INSUFFICIENT_PUZZLE
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PROFILE_IMAGE_DETAIL
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PROFILE_TIMER_COMPLETE
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PURCHASE_ACCEPT_MATCHING
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PURCHASE_CHECK_PICTURE
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.REFUSE_MATCHING
import com.puzzle.matching.graph.detail.common.constant.PurchaseType
import com.puzzle.matching.graph.detail.contract.MatchingDetailIntent
import com.puzzle.matching.graph.detail.contract.MatchingDetailSideEffect
import com.puzzle.matching.graph.detail.contract.MatchingDetailState
import com.puzzle.matching.graph.detail.contract.MatchingDetailState.MatchingDetailPage
import com.puzzle.matching.graph.detail.dialog.AcceptMatchingDialog
import com.puzzle.matching.graph.detail.dialog.InsufficientPuzzleDialog
import com.puzzle.matching.graph.detail.dialog.ProfileImageDialog
import com.puzzle.matching.graph.detail.dialog.PurchaseDialog
import com.puzzle.matching.graph.detail.dialog.RefuseMatchingDialog
import com.puzzle.matching.graph.detail.dialog.TimerCompleteDialog
import com.puzzle.matching.graph.detail.page.BasicInfoPage
import com.puzzle.matching.graph.detail.page.ValuePickPage
import com.puzzle.matching.graph.detail.page.ValueTalkPage

@Composable
internal fun MatchingDetailRoute(
    viewModel: MatchingDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel) {
        lifecycleOwner.repeatOnStarted {
            viewModel.sideEffects.collect { sideEffect ->
                when (sideEffect) {
                    is MatchingDetailSideEffect.ShowMatchingSnackBar -> {
                        val message = sideEffect.count?.let { count ->
                            context.getString(sideEffect.resId, count)
                        } ?: run {
                            context.getString(sideEffect.resId)
                        }

                        viewModel.eventHelper.sendEvent(
                            PieceEvent.ShowSnackBar(
                                SnackBarState.Matching(message)
                            )
                        )
                    }
                }
            }
        }
    }

    MatchingDetailScreen(
        state = state,
        onCloseClick = { viewModel.onIntent(MatchingDetailIntent.OnMatchingDetailCloseClick) },
        onPreviousPageClick = { viewModel.onIntent(MatchingDetailIntent.OnPreviousPageClick) },
        onNextPageClick = { viewModel.onIntent(MatchingDetailIntent.OnNextPageClick) },
        onMoreClick = {
            viewModel.onIntent(
                MatchingDetailIntent.OnMoreClick({
                    MatchingDetailMoreBottomSheet(
                        onReportClicked = {
                            viewModel.onIntent(MatchingDetailIntent.OnReportClick)
                        },
                        onBlockClicked = {
                            viewModel.onIntent(MatchingDetailIntent.OnBlockClick)
                        },
                    )
                }
                )
            )
        },
        onConfirmDialogClick = { viewModel.onIntent(MatchingDetailIntent.OnConfirmDialogClick(it)) },
        onDismissDialogClick = { viewModel.onIntent(MatchingDetailIntent.OnDismissDialogClick) },
        onShowDialog = { viewModel.onIntent(MatchingDetailIntent.OnShowDialog(it)) },
        onShowOpponentImageClick = { viewModel.onIntent(MatchingDetailIntent.OnShowOpponentImageClick) },
        onAcceptMatchingClick = { viewModel.onIntent(MatchingDetailIntent.OnAcceptMatchingClick) }
    )
}

@Composable
internal fun MatchingDetailScreen(
    state: MatchingDetailState,
    onCloseClick: () -> Unit,
    onPreviousPageClick: () -> Unit,
    onNextPageClick: () -> Unit,
    onMoreClick: () -> Unit,
    onShowOpponentImageClick: () -> Unit,
    onConfirmDialogClick: (MatchingDetailDialogType) -> Unit,
    onDismissDialogClick: () -> Unit,
    onShowDialog: (MatchingDetailDialogType) -> Unit,
    onAcceptMatchingClick: () -> Unit
) {

    val analyticsHelper = LocalAnalyticsHelper.current

    if (state.isShowDialog) {
        when (state.dialogType) {
            ACCEPT_MATCHING -> AcceptMatchingDialog(
                nickname = state.profile?.nickname.orEmpty(),
                onDismissRequest = onDismissDialogClick,
                onAcceptClick = {
                    onConfirmDialogClick(ACCEPT_MATCHING)
                    analyticsHelper.trackClickEvent(
                        screenName = "accept_matching_dialog",
                        buttonName = "accept_matching",
                    )
                }
            )

            REFUSE_MATCHING -> RefuseMatchingDialog(
                nickname = state.profile?.nickname.orEmpty(),
                onDismissRequest = onDismissDialogClick,
                onRefuseClick = {
                    onConfirmDialogClick(REFUSE_MATCHING)
                    analyticsHelper.trackClickEvent(
                        screenName = "refuse_matching_dialog",
                        buttonName = "refuse_matching",
                    )
                }
            )

            PROFILE_IMAGE_DETAIL -> ProfileImageDialog(
                imageUri = state.imageUrl,
                matchStatus = state.profile?.matchStatus,
                entryRoute = when (state.currentPage) {
                    MatchingDetailPage.BasicInfoPage -> "basic_profile"
                    MatchingDetailPage.ValuePickPage -> "value_pick"
                    MatchingDetailPage.ValueTalkPage -> "value_talk"
                },
                onDismissRequest = onDismissDialogClick,
                onApproveClick = {
                    onConfirmDialogClick(PROFILE_IMAGE_DETAIL)
                    analyticsHelper.trackClickEvent(
                        screenName = "profile_image_dialog",
                        buttonName = "accept_matching",
                    )
                }
            )

            PURCHASE_ACCEPT_MATCHING -> PurchaseDialog(
                nickname = state.profile?.nickname.orEmpty(),
                purchaseType = PurchaseType.PURCHASE_ACCEPT_MATCHING,
                onDismissRequest = onDismissDialogClick,
                onAcceptClick = {
                    onConfirmDialogClick(PURCHASE_ACCEPT_MATCHING)
                    analyticsHelper.trackClickEvent(
                        screenName = "purchase_dialog",
                        buttonName = "accept_matching",
                    )
                }
            )

            PURCHASE_CHECK_PICTURE -> PurchaseDialog(
                nickname = state.profile?.nickname.orEmpty(),
                purchaseType = PurchaseType.PURCHASE_CHECK_PICTURE,
                onDismissRequest = onDismissDialogClick,
                onAcceptClick = {
                    onConfirmDialogClick(PURCHASE_CHECK_PICTURE)
                    analyticsHelper.trackClickEvent(
                        screenName = "purchase_dialog",
                        buttonName = "check_picture",
                    )
                }
            )

            INSUFFICIENT_PUZZLE -> InsufficientPuzzleDialog(
                onDismissRequest = onDismissDialogClick,
                onAcceptClick = {
                    onConfirmDialogClick(INSUFFICIENT_PUZZLE)
                    analyticsHelper.trackClickEvent(
                        screenName = "insufficient_puzzle_dialog",
                        buttonName = "purchase_puzzle",
                    )
                }
            )

            PROFILE_TIMER_COMPLETE -> TimerCompleteDialog(
                onHomeClick = {
                    onDismissDialogClick()
                    onConfirmDialogClick(PROFILE_TIMER_COMPLETE)
                }
            )
        }
    }

    BackgroundImage()
    SetStatusBarColor(state.currentPage)

    Box(
        modifier = Modifier
            .windowInsetsPadding()
            .fillMaxSize()
            .then(
                if (state.currentPage != MatchingDetailPage.BasicInfoPage) {
                    Modifier.background(PieceTheme.colors.light3)
                } else {
                    Modifier
                }
            )
            .blur(isBlur = state.isShowDialog),
    ) {
        val topBarHeight = 60.dp
        val bottomBarHeight = 74.dp

        MatchingDetailContent(
            state = state,
            onMoreClick = onMoreClick,
            onRefuseClick = { onShowDialog(REFUSE_MATCHING) },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topBarHeight, bottom = bottomBarHeight),
        )

        PieceTimerWithCloseTopBar(
            title = state.currentPage.title,
            remainTime = state.displayRemainTime,
            onCloseClick = onCloseClick,
            closeButtonEnabled = !(state.isShowDialog && state.dialogType == PROFILE_IMAGE_DETAIL),
            contentColor = PieceTheme.colors.black,
            modifier = Modifier
                .fillMaxWidth()
                .height(topBarHeight)
                .align(Alignment.TopCenter)
                .then(
                    if (state.currentPage != MatchingDetailPage.BasicInfoPage) {
                        Modifier.background(PieceTheme.colors.white)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 20.dp),
        )

        if (!state.isShowDialog || state.dialogType != PROFILE_IMAGE_DETAIL) {
            MatchingDetailBottomBar(
                currentPage = state.currentPage,
                matchStatus = state.profile?.matchStatus,
                onNextPageClick = onNextPageClick,
                onPreviousPageClick = onPreviousPageClick,
                onShowPicturesClick = onShowOpponentImageClick,
                onAcceptClick = onAcceptMatchingClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomBarHeight)
                    .padding(top = 12.dp, bottom = 10.dp)
                    .padding(horizontal = 20.dp)
                    .align(Alignment.BottomCenter),
            )
        }
    }

    TrackScreenViewEvent(
        key = state.currentPage,
        screenName = when (state.currentPage) {
            MatchingDetailPage.BasicInfoPage -> "match_detail_basic_profile"
            MatchingDetailPage.ValuePickPage -> "match_detail_value_pick"
            MatchingDetailPage.ValueTalkPage -> "match_detail_value_talk"
        }
    )
}

@Composable
private fun BackgroundImage() {
    Image(
        painter = painterResource(id = R.drawable.bg_matching_detail),
        contentDescription = "basic info 배경화면",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun SetStatusBarColor(page: MatchingDetailPage) {
    val systemBarController = LocalSystemBarState.current
    val statusBarColor = if (page == MatchingDetailPage.BasicInfoPage) Color.Transparent
    else PieceTheme.colors.white

    systemBarController.setStatusBarColor(statusBarColor)
}

@Composable
private fun MatchingDetailContent(
    state: MatchingDetailState,
    onMoreClick: () -> Unit,
    onRefuseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        state.profile?.let { profile ->
            PiecePageTransitionAnimation(
                targetState = state.currentPage,
                modifier = Modifier.fillMaxSize(),
            ) {
                when (it) {
                    MatchingDetailPage.BasicInfoPage -> BasicInfoPage(
                        nickName = profile.nickname,
                        selfDescription = profile.description,
                        birthYear = profile.birthYear,
                        age = profile.age,
                        height = profile.height,
                        weight = profile.weight,
                        location = profile.location,
                        job = profile.job,
                        smokingStatus = profile.smokingStatus,
                        onMoreClick = onMoreClick,
                    )

                    MatchingDetailPage.ValuePickPage -> ValuePickPage(
                        nickName = profile.nickname,
                        selfDescription = profile.description,
                        pickCards = profile.valuePicks,
                        onMoreClick = onMoreClick,
                    )

                    MatchingDetailPage.ValueTalkPage -> ValueTalkPage(
                        nickName = profile.nickname,
                        selfDescription = profile.description,
                        talkCards = profile.valueTalks,
                        matchStatus = profile.matchStatus,
                        onRefuseClick = onRefuseClick,
                        onMoreClick = onMoreClick,
                    )
                }
            }
        } ?: PieceLoading()
    }
}

@Composable
private fun MatchingDetailBottomBar(
    currentPage: MatchingDetailPage,
    matchStatus: MatchStatus?,
    onPreviousPageClick: () -> Unit,
    onNextPageClick: () -> Unit,
    onShowPicturesClick: () -> Unit,
    onAcceptClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val analyticsHelper = LocalAnalyticsHelper.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = currentPage == MatchingDetailPage.ValueTalkPage ||
                    currentPage == MatchingDetailPage.ValuePickPage
        ) { result ->
            if (result) {
                Image(
                    painter = painterResource(id = R.drawable.ic_profile_image),
                    contentDescription = "매칭 상대 프로필 이미지 확인하기",
                    modifier = Modifier
                        .size(52.dp)
                        .clickable {
                            onShowPicturesClick()
                            analyticsHelper.trackClickEvent(
                                screenName = if (currentPage == MatchingDetailPage.ValueTalkPage) "match_detail_value_talk"
                                else "match_detail_value_pick",
                                buttonName = "photo_view"
                            )
                        },
                )
            } else {
                PieceOutlinedButton(
                    label = stringResource(R.string.check_photo),
                    shape = RoundedCornerShape(28.dp),
                    onClick = {
                        onShowPicturesClick()
                        analyticsHelper.trackClickEvent(
                            screenName = "match_detail_basic_info",
                            buttonName = "photo_view"
                        )
                    },
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (currentPage == MatchingDetailPage.BasicInfoPage) {
            Image(
                painter = painterResource(id = R.drawable.ic_left_disable),
                contentDescription = "이전 페이지 버튼",
                modifier = Modifier.size(52.dp),
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_left_able),
                contentDescription = "이전 페이지 버튼",
                modifier = Modifier
                    .size(52.dp)
                    .clickable { onPreviousPageClick() },
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (currentPage == MatchingDetailPage.ValueTalkPage) {
            PieceRoundingSolidButton(
                label = stringResource(R.string.accept_matching),
                enabled = matchStatus != MatchStatus.MATCHED && matchStatus != MatchStatus.RESPONDED,
                onClick = onAcceptClick,
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_right_able),
                contentDescription = "다음 페이지 버튼",
                modifier = Modifier
                    .size(52.dp)
                    .clickable { onNextPageClick() },
            )
        }
    }
}

@Preview
@Composable
private fun MatchingDetailScreenPreview() {
    PieceTheme {
        MatchingDetailScreen(
            MatchingDetailState(
                profile = OpponentProfile(
                    matchId = 1,
                    matchedUserId = 1,
                    matchStatus = MatchStatus.WAITING,
                    matchType = MatchType.BASIC,
                    matchedDateTime = "",
                    description = "음악과 요리를 좋아하는",
                    nickname = "수줍은 수달",
                    birthYear = "00",
                    age = 25,
                    height = 254,
                    weight = 72,
                    job = "개발자",
                    location = "서울특별시",
                    smokingStatus = "비흡연",
                    valueTalks = emptyList(),
                    valuePicks = emptyList(),
                    isImageViewed = true
                )
            ),
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {}
        )
    }
}

@Preview
@Composable
private fun BottomNavigationOnBasicInfoStatePreview() {
    PieceTheme {
        MatchingDetailBottomBar(
            currentPage = MatchingDetailPage.BasicInfoPage,
            matchStatus = MatchStatus.WAITING,
            {},
            {},
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun BottomNavigationOnValueTalkStatePreview() {
    PieceTheme {
        MatchingDetailBottomBar(
            currentPage = MatchingDetailPage.ValueTalkPage,
            matchStatus = MatchStatus.WAITING,
            {},
            {},
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun BottomNavigationOnValuePickStatePreview() {
    PieceTheme {
        MatchingDetailBottomBar(
            currentPage = MatchingDetailPage.ValuePickPage,
            matchStatus = MatchStatus.WAITING,
            {},
            {},
            {},
            {},
        )
    }
}
