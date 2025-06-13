@file:OptIn(ExperimentalLayoutApi::class)

package com.puzzle.pause

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.ui.SnackBarState
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.pause.contract.PauseIntent
import kotlinx.coroutines.launch

@Composable
internal fun PauseRoute(viewModel: PauseViewModel = hiltViewModel()) {
    val context = LocalContext.current

    PauseScreen(
        onCloseButtonClick = { viewModel.onIntent(PauseIntent.OnCloseClick) },
        onBackPressed = {
            viewModel.eventHelper.sendEvent(
                PieceEvent.ShowSnackBar(
                    SnackBarState.TextOnly(context.getString(R.string.back_description))
                )
            )
        },
    )
}

@Composable
internal fun PauseScreen(
    onCloseButtonClick: () -> Unit,
    onBackPressed: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { 2 },
    )

    val context = LocalContext.current
    var backPressedTime by remember { mutableLongStateOf(0L) }

    BackHandler {
        if (System.currentTimeMillis() - backPressedTime <= 2000L) {
            (context as Activity).finish()
        } else {
            onBackPressed()
        }
        backPressedTime = System.currentTimeMillis()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        PauseTopBar(
            currentPage = pagerState.currentPage,
            onBackClick = { scope.launch { pagerState.animateScrollToPage(0) } },
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
        ) { page ->
            Column(modifier = Modifier.fillMaxSize()) {
                when (page) {
                    0 -> PauseDescriptionContent(modifier = Modifier.padding(top = 49.dp))
                    1 -> PauseDetailContent(modifier = Modifier.padding(top = 24.dp))
                }
            }
        }

        PieceSolidButton(
            label = when (pagerState.currentPage) {
                1 -> stringResource(R.string.close)
                else -> stringResource(R.string.next)
            },
            onClick = {
                when (pagerState.currentPage) {
                    1 -> onCloseButtonClick()
                    else -> scope.launch { pagerState.animateScrollToPage(1) }
                }
            },
            modifier = Modifier
                .padding(bottom = 10.dp, top = 12.dp)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun PauseTopBar(
    currentPage: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
    ) {
        when (currentPage) {
            0 -> Image(
                painter = painterResource(R.drawable.ic_onboarding_logo),
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            1 -> Image(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable { onBackClick() },
            )
        }
    }
}

@Composable
private fun PauseDescriptionContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.ic_pending),
            contentDescription = null,
            modifier = Modifier
                .padding(bottom = 99.dp)
                .size(300.dp)
                .align(Alignment.CenterHorizontally),
        )

        Text(
            text = stringResource(R.string.pause_title),
            textAlign = TextAlign.Start,
            style = PieceTheme.typography.headingLSB,
            color = PieceTheme.colors.black,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        Text(
            text = buildAnnotatedString {
                append(
                    "피스를 이용해주시고, 함께해주셔서 정말 고맙습니다.\n" +
                            "피스의 iOS 버전 출시가 예상보다 지연되면서,\n" +
                            "안드로이드도 잠시 "
                )

                withStyle(SpanStyle(color = PieceTheme.colors.dark1)) {
                    append("일시중지")
                }

                append("하기로 결정했습니다.")
            },
            textAlign = TextAlign.Start,
            style = PieceTheme.typography.bodySSB,
            color = PieceTheme.colors.dark3,
        )
    }
}

@Composable
private fun PauseDetailContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
    ) {
        Text(
            text = stringResource(R.string.pause_title),
            style = PieceTheme.typography.headingLSB,
            color = PieceTheme.colors.black,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        Text(
            text = buildAnnotatedString {
                append(
                    "그동안 피스를 이용해주시고, 함께해주셔서 정말 고맙습니다.\n\n" +
                            "피스의 iOS 버전 출시가 예상보다 지연되면서, 안드로이드 서비스도 잠시 "
                )

                withStyle(SpanStyle(color = PieceTheme.colors.black)) {
                    append("일시중지")
                }

                append(
                    "하기로 결정했습니다.\n\n" +
                            "그동안 유저 여러분의 목소리를 듣고, 전반적인 서비스를 재정비하는 시간을 약 1~2달간 갖고자 합니다.\n\n" +
                            "재정비 기간 동안에도 여러분의 소중한 데이터는 안전하게 보관되며, 언제든 원하신다면 자유롭게 탈퇴하실 수 있습니다.\n\n" +
                            "피스는 기업이 아니라, '가치관 중심의 진지한 만남’이라는 가치를 이쪽 연애에서도 실현하고자 뜻을 모은 사람들의 작은 팀입니다.\n\n" +
                            "부족한 리소스와 여건 속에서도 더 나은 경험을 드리기 위해 끊임없이 고민해왔고, 앞으로도 그 마음은 변하지 않을 것입니다.\n\n" +
                            "혹시 궁금한 점이나 건의하고 싶은 내용이 있다면,"
                )
            },
            style = PieceTheme.typography.bodySSB,
            color = PieceTheme.colors.dark2,
        )

        FlowRow(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = " 고객센터 또는, 공식 인스타그램 ",
                style = PieceTheme.typography.bodySSB,
                color = PieceTheme.colors.dark2,
            )

            Text(
                text = "@piece_puzzly",
                style = PieceTheme.typography.bodySSB,
                color = PieceTheme.colors.primaryDefault,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable {
                    openUrl(context, "https://www.instagram.com/piece_puzzly/")
                }
            )

            Text(
                text = " 로 언제든지 편하게 메시지 주세요.\n\n" +
                        "그리고, 다시 돌아올 그날, 가장 먼저 만나고 싶다면 아래 링크를 눌러주세요.",
                style = PieceTheme.typography.bodySSB,
                color = PieceTheme.colors.dark2,
                modifier = Modifier.padding(bottom = 24.dp),
            )
        }

        Text(
            text = "\uD83D\uDC49  iOS 출시 및 안드로이드 재오픈 알림 신청 하기",
            style = PieceTheme.typography.bodySM,
            textDecoration = TextDecoration.Underline,
            color = PieceTheme.colors.primaryDefault,
            modifier = Modifier
                .padding(bottom = 8.dp)
                .clickable { openUrl(context, "https://forms.gle/hS7H5Y7gAvfGdDiHA") },
        )

        Text(
            text = "\uD83D\uDC49 유저 인터뷰 참여 (익명/비대면/소정의 보상)",
            style = PieceTheme.typography.bodySM,
            textDecoration = TextDecoration.Underline,
            color = PieceTheme.colors.primaryDefault,
            modifier = Modifier
                .padding(bottom = 40.dp)
                .clickable { openUrl(context, "https://forms.gle/LQA42M3RFA81878E9") },
        )
    }
}

private fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    context.startActivity(intent)
}

@Preview
@Composable
private fun PauseScreenPreview() {
    PieceTheme {
        Surface(
            color = PieceTheme.colors.white,
            modifier = Modifier.fillMaxSize(),
        ) {
            PauseScreen(
                onCloseButtonClick = {},
                onBackPressed = {},
            )
        }
    }
}
