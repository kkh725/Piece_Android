package com.puzzle.profile.graph.register.page

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.common.ui.PAGE_TRANSITION_DURATION
import com.puzzle.common.ui.PieceGuideMessageAnimation
import com.puzzle.common.ui.TEXT_DISPLAY_DURATION
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceTextInputLong
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.profile.graph.register.model.ValueTalkRegisterRO
import kotlinx.coroutines.delay

@Composable
internal fun ValueTalkPage(
    valueTalks: List<ValueTalkRegisterRO>,
    onValueTalkContentChange: (List<ValueTalkRegisterRO>) -> Unit,
) {
    val analyticsHelper = LocalAnalyticsHelper.current
    var isContentEdited: Boolean by remember { mutableStateOf(false) }
    val startTime = remember { System.currentTimeMillis() }

    DisposableEffect(Unit) {
        onDispose {
            val endTime = System.currentTimeMillis()

            analyticsHelper.trackActionEvent(
                screenName = "value_talk_input",
                actionName = "value_talk_duration",
                properties = mutableMapOf("duration" to endTime - startTime),
            )
        }
    }

    ValueTalkCards(
        valueTalks = valueTalks,
        onContentChange = { editedValueTalk ->
            val updatedValueTalks = valueTalks.map { valueTalk ->
                if (valueTalk.id == editedValueTalk.id) {
                    valueTalk.copy(answer = editedValueTalk.answer)
                } else {
                    valueTalk
                }
            }
            isContentEdited = updatedValueTalks != valueTalks
            onValueTalkContentChange(updatedValueTalks)
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ValueTalkCards(
    valueTalks: List<ValueTalkRegisterRO>,
    onContentChange: (ValueTalkRegisterRO) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(bottom = imeBottom)
    ) {
        item {
            Text(
                text = stringResource(R.string.value_talk_profile_page_header),
                style = PieceTheme.typography.headingLSB,
                color = PieceTheme.colors.black,
                modifier = Modifier
                    .padding(top = 20.dp)
                    .padding(horizontal = 20.dp),
            )

            Text(
                text = stringResource(R.string.ai_description),
                style = PieceTheme.typography.bodySM,
                color = PieceTheme.colors.dark3,
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .padding(horizontal = 20.dp),
            )
        }

        itemsIndexed(items = valueTalks) { idx, item ->
            ValueTalkCard(
                item = item,
                listState = listState,
                index = idx + 1,
                onContentChange = onContentChange,
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 24.dp,
                )
            )

            if (idx < valueTalks.size - 1) {
                HorizontalDivider(
                    thickness = 12.dp,
                    color = PieceTheme.colors.light3,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ValueTalkCard(
    item: ValueTalkRegisterRO,
    listState: LazyListState,
    index: Int,
    onContentChange: (ValueTalkRegisterRO) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val isImeVisible = WindowInsets.isImeVisible

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenHeightPx = remember(configuration, density) {
        with(density) { configuration.screenHeightDp.dp.roundToPx() }
    }

    val scrollOffset = remember(screenHeightPx) {
        -(screenHeightPx * 0.1f).toInt()
    }

    LaunchedEffect(isImeVisible, isFocused) {
        if (isImeVisible && isFocused) {
            delay(200)
            listState.animateScrollToItem(
                index = index,
                scrollOffset = scrollOffset
            )
        }
    }

    Column(modifier = modifier) {
        Text(
            text = item.category,
            style = PieceTheme.typography.bodySSB,
            color = PieceTheme.colors.primaryDefault,
            modifier = Modifier.padding(bottom = 6.dp),
        )

        Text(
            text = item.title,
            style = PieceTheme.typography.headingMSB,
            color = PieceTheme.colors.dark1,
            modifier = Modifier.padding(bottom = 20.dp),
        )

        PieceTextInputLong(
            value = item.answer,
            onValueChange = { onContentChange(item.copy(answer = it)) },
            hint = item.placeholder,
            errorMessage = stringResource(R.string.value_talk_error),
            isError = item.answer.length < 30,
            limit = 300,
            readOnly = false,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                }
        )

        GuideRow(
            guides = item.guides,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )
    }
}

@Composable
fun GuideRow(
    guides: List<String>,
    modifier: Modifier = Modifier,
) {
    // 각 Row의 높이는 고정되어 있으므로 고정값 사용
    val rowHeightDp = 26.dp
    val density = LocalDensity.current
    val rowHeightPx = with(density) { rowHeightDp.toPx() }
    // 총 높이 = rowHeightPx * 메시지 개수
    val totalHeightPx = rowHeightPx * guides.size

    // ScrollState를 이용한 자동 스크롤
    val scrollState = rememberScrollState()
    var isGuideVisible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(TEXT_DISPLAY_DURATION)
            val target = scrollState.value + rowHeightPx.toInt()

            if (target >= totalHeightPx.toInt() - rowHeightPx.toInt()) {
                isGuideVisible = false
                delay(1000)
                scrollState.scrollTo(0)
                isGuideVisible = true
            } else {
                scrollState.animateScrollTo(
                    value = target,
                    animationSpec = tween(
                        durationMillis = PAGE_TRANSITION_DURATION,
                        easing = LinearEasing
                    ),
                )
            }
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(id = R.string.value_talk_profile_guide_title),
            style = PieceTheme.typography.bodySR,
            color = PieceTheme.colors.subDefault,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(PieceTheme.colors.subLight)
                .padding(vertical = 4.dp, horizontal = 6.dp),
        )

        PieceGuideMessageAnimation(visible = isGuideVisible) {
            Column(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .height(rowHeightDp)
                    .verticalScroll(state = scrollState, enabled = false),
            ) {
                guides.forEach { message ->
                    Text(
                        text = message,
                        style = PieceTheme.typography.bodySR,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = PieceTheme.colors.dark2,
                        modifier = Modifier
                            .height(rowHeightDp)
                            .padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ValueTalkPagePreview() {
    PieceTheme {
        ValueTalkPage(
            valueTalks = listOf(
                ValueTalkRegisterRO(
                    id = 1,
                    category = "개인 성장",
                    title = "당신의 장기적인 목표는 무엇인가요?",
                    answer = "",
                    placeholder = "연애에서 중요하게 생각하는 가치와 관계의 \n모습을 구체적으로 적어보세요. 따뜻하고 진실된 태도는 큰 매력이 됩니다.",
                    guides = listOf("5년 후의 모습을 상상해보세요", "목표 달성을 위한 단계를 생각해보세요")
                ),
                ValueTalkRegisterRO(
                    id = 2,
                    category = "관계",
                    title = "가장 영향력 있는 사람은 누구인가요?",
                    answer = "",
                    placeholder = "연애에서 중요하게 생각하는 가치와 관계의 \n모습을 구체적으로 적어보세요. 따뜻하고 진실된 태도는 큰 매력이 됩니다.",
                    guides = listOf("그 사람의 어떤 점이 영향을 주었나요?", "그 영향은 당신의 삶을 어떻게 변화시켰나요?")
                ),
                ValueTalkRegisterRO(
                    id = 3,
                    category = "직업",
                    title = "이상적인 직장 환경은 어떤 모습인가요?",
                    answer = "",
                    placeholder = "연애에서 중요하게 생각하는 가치와 관계의 \n모습을 구체적으로 적어보세요. 따뜻하고 진실된 태도는 큰 매력이 됩니다.",
                    guides = listOf("팀 문화, 업무 방식, 근무 환경 등을 고려해보세요", "현재 직장과 비교해 보세요")
                ),
                ValueTalkRegisterRO(
                    id = 4,
                    category = "취미",
                    title = "새롭게 도전해보고 싶은 취미는 무엇인가요?",
                    answer = "",
                    placeholder = "연애에서 중요하게 생각하는 가치와 관계의 \n모습을 구체적으로 적어보세요. 따뜻하고 진실된 태도는 큰 매력이 됩니다.",
                    guides = listOf("그 취미에 관심을 갖게 된 이유는 무엇인가요?", "어떤 점이 흥미롭게 느껴지나요?")
                ),
                ValueTalkRegisterRO(
                    id = 5,
                    category = "건강",
                    title = "스트레스 해소 방법은 무엇인가요?",
                    answer = "",
                    placeholder = "연애에서 중요하게 생각하는 가치와 관계의 \n모습을 구체적으로 적어보세요. 따뜻하고 진실된 태도는 큰 매력이 됩니다.",
                    guides = listOf("효과적인 스트레스 해소 방법 3가지를 적어보세요", "새로운 방법을 시도해본다면 어떤 것이 있을까요?")
                )
            ),
            onValueTalkContentChange = {},
        )
    }
}


