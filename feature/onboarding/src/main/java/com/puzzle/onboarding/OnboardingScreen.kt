package com.puzzle.onboarding

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.ui.SnackBarState
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceOutlinedButton
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.component.PieceSubCloseTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.onboarding.contract.OnboardingIntent
import com.puzzle.onboarding.model.OnboardingPageData
import com.puzzle.onboarding.model.onboardingPages
import com.puzzle.onboarding.ui.PageContent
import kotlinx.coroutines.launch

@Composable
internal fun OnboardingRoute(viewModel: OnboardingViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var backPressedTime by remember { mutableLongStateOf(0L) }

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

    OnboardingScreen(onStartButtonClick = { viewModel.onIntent(OnboardingIntent.OnStartClick) })
}

@Composable
private fun OnboardingScreen(onStartButtonClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    val pageCount = onboardingPages.size

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { pageCount },
    )
    val currentPage = pagerState.currentPage
    val currentPageData = onboardingPages.getOrNull(currentPage)

    currentPageData?.screenName?.let { screenName ->
        TrackScreenViewEvent(
            key = currentPage,
            screenName = screenName
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(PieceTheme.colors.light3)
    ) {

        PieceSubCloseTopBar(
            title = "",
            contentColor = PieceTheme.colors.black,
            onCloseClick = onStartButtonClick,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier.weight(1f),
            beyondViewportPageCount = 1
        ) { pageIndex ->

            val isCurrentPage = pageIndex == currentPage

            onboardingPages.getOrNull(pageIndex)?.let { data ->
                PageContent(
                    titleRes = data.titleRes,
                    pageContentType = data.contentType,
                    isPageActive = isCurrentPage
                )
            }
        }

        OnboardingBottomButton(
            currentPage = currentPage,
            pageCount = pageCount,
            currentPageData = currentPageData,
            onNextClick = { scope.launch { pagerState.scrollToPage(currentPage + 1) } },
            onStartClick = onStartButtonClick,
            onRestartClick = { scope.launch { pagerState.scrollToPage(0) } }
        )
    }
}

@Composable
private fun OnboardingBottomButton(
    currentPage: Int,
    pageCount: Int,
    currentPageData: OnboardingPageData?,
    onNextClick: () -> Unit,
    onStartClick: () -> Unit,
    onRestartClick: () -> Unit
) {
    if (currentPage == pageCount - 1) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 10.dp, top = 12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PieceOutlinedButton(
                label = stringResource(R.string.onboarding_camera_block_button1),
                onClick = onRestartClick,
                modifier = Modifier.weight(1f)
            )
            PieceSolidButton(
                label = stringResource(R.string.onboarding_camera_block_button2),
                onClick = onStartClick,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        val labelRes = currentPageData?.buttonLabelRes ?: return

        PieceSolidButton(
            label = stringResource(labelRes),
            onClick = onNextClick,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 10.dp, top = 12.dp)
                .fillMaxWidth(),
        )
    }
}