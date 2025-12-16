package com.puzzle.matching.graph.main.component.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.common.ui.PieceCardTransitionAnimation
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchStatus.BEFORE_OPEN
import com.puzzle.domain.model.match.MatchStatus.GREEN_LIGHT
import com.puzzle.domain.model.match.MatchStatus.MATCHED
import com.puzzle.domain.model.match.MatchStatus.RESPONDED
import com.puzzle.domain.model.match.MatchStatus.WAITING
import com.puzzle.domain.model.match.MatchType

@Composable
internal fun NewMatchingCard(
    modifier: Modifier = Modifier,
    isFreeMatching: Boolean,
    onNewMatchingCardClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clickable(onClick = onNewMatchingCardClick)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PieceTheme.colors.white)
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .semantics { contentDescription = "NewMatchingCard" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_plus_circle_gray),
            contentDescription = null,
        )

        Text(
            text = stringResource(R.string.find_new_matching),
            style = PieceTheme.typography.bodyMSB,
            color = PieceTheme.colors.dark2,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        if (isFreeMatching) {
            Image(
                painter = painterResource(R.drawable.badge_free),
                contentDescription = null,
            )
        }
    }
}

@Composable
internal fun MatchingUserCard(
    matchInfo: MatchInfo,
    remainTime: String,
    onCardClick: () -> Unit
) {
    val analyticsHelper = LocalAnalyticsHelper.current
    val isMatched = matchInfo.matchStatus == MATCHED

    val matchedColor =
        if (isMatched) PieceTheme.colors.white60 else PieceTheme.colors.dark2
    val matchValueCountTextColor =
        if (isMatched) PieceTheme.colors.white else PieceTheme.colors.black
    val dividerColor =
        if (isMatched) PieceTheme.colors.white60 else PieceTheme.colors.light1

    PieceCardTransitionAnimation(
        targetState = matchInfo.isExpanded,
    ) { isExpanded ->
        Column(
            modifier = Modifier
                .semantics {
                    contentDescription =
                        if (isExpanded) "ExpandedMatchingUserCard" else "CollapsedMatchingUserCard"
                }
        ) {
            MatchingCardBackground(
                matchStatus = matchInfo.matchStatus,
                matchType = matchInfo.matchType,
                isExpanded = isExpanded
            ) {
                Column(
                    modifier = Modifier.padding(
                        top = 20.dp,
                        start = 20.dp,
                        end = 20.dp,
                        bottom = if (isExpanded) 20.dp else 12.dp
                    )
                ) {
                    // 상단 매칭 상태 row (공통)
                    MatchStatusRow(
                        matchInfo = matchInfo,
                        remainTime = remainTime
                    )

                    if (isExpanded) {
                        Spacer(Modifier.height(40.dp))

                        ExpandedContent(
                            matchInfo = matchInfo,
                            matchedColor = matchedColor,
                            matchValueCountTextColor = matchValueCountTextColor,
                            dividerColor = dividerColor,
                            onClick = {
                                onCardClick()
                                analyticsHelper.trackClickEvent(
                                    screenName = "match_main_home",
                                    buttonName = "expand_match_button",
                                )
                            }
                        )

                        Spacer(Modifier.height(60.dp))
                    } else {
                        CollapsedContent(
                            matchInfo = matchInfo,
                            matchedColor = matchedColor,
                            dividerColor = dividerColor,
                            onClick = {
                                onCardClick()
                                analyticsHelper.trackClickEvent(
                                    screenName = "match_main_home",
                                    buttonName = "collapsed_match_button",
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedContent(
    matchInfo: MatchInfo,
    matchedColor: Color,
    matchValueCountTextColor: Color,
    dividerColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Text(
            text = matchInfo.description,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.headingLSB,
            color = matchedColor,
        )

        Text(
            text = "${matchInfo.nickname},",
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = PieceTheme.typography.headingLSB,
            color = matchedColor,
        )

        Text(
            text = buildAnnotatedString {
                append("${stringResource(R.string.match_prefix)} ")
                withStyle(SpanStyle(color = matchValueCountTextColor)) {
                    append(stringResource(R.string.match_middle, matchInfo.matchedValueCount))
                }
                append(" ${stringResource(R.string.match_suffix)}")
            },
            maxLines = 1,
            style = PieceTheme.typography.headingLSB,
            color = matchedColor,
        )

        UserInfoRow(
            birthYear = matchInfo.birthYear,
            location = matchInfo.location,
            job = matchInfo.job,
            textColor = matchedColor,
            dividerColor = dividerColor,
            topPadding = 12.dp
        )
    }
}

@Composable
private fun CollapsedContent(
    matchInfo: MatchInfo,
    matchedColor: Color,
    dividerColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        UserInfoRow(
            birthYear = matchInfo.birthYear,
            location = matchInfo.location,
            job = matchInfo.job,
            textColor = matchedColor,
            dividerColor = dividerColor,
            topPadding = 4.dp
        )
    }
}

@Composable
private fun MatchStatusRow(
    matchInfo: MatchInfo,
    remainTime: String
) {
    val (imageRes, tag) = when (matchInfo.matchStatus) {
        BEFORE_OPEN -> R.drawable.ic_matching_loading to stringResource(R.string.before_open)
        WAITING -> R.drawable.ic_matching_loading to stringResource(R.string.waiting_for_response)
        RESPONDED -> R.drawable.ic_matching_check to stringResource(R.string.responded)
        GREEN_LIGHT -> R.drawable.ic_matching_heart to stringResource(R.string.green_light)
        MATCHED -> R.drawable.ic_check_matched to stringResource(R.string.matched)
        else -> R.drawable.ic_matching_loading to stringResource(R.string.before_open)
    }
    
    val titleTextColor = when(matchInfo.matchStatus){
        MATCHED -> PieceTheme.colors.white
        RESPONDED, GREEN_LIGHT ->
            if (matchInfo.isExpanded) PieceTheme.colors.primaryDefault else PieceTheme.colors.black
        BEFORE_OPEN, WAITING -> if (matchInfo.isExpanded) PieceTheme.colors.dark2 else PieceTheme.colors.black
        else -> PieceTheme.colors.black
    }

    val timerColor = if (matchInfo.matchStatus == MATCHED) PieceTheme.colors.white60 else PieceTheme.colors.subDefault

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
        )

        if (matchInfo.isExpanded) {
            Text(
                text = tag,
                style = PieceTheme.typography.bodySSB,
                color = titleTextColor
            )
        } else {
            Text(
                text = matchInfo.nickname,
                style = PieceTheme.typography.headingSSB,
                color = titleTextColor
            )
        }

        Spacer(Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_clock),
                contentDescription = null,
                colorFilter = ColorFilter.tint(timerColor)
            )
            Text(
                text = remainTime,
                style = PieceTheme.typography.bodySM,
                color = timerColor
            )
        }
    }
}

@Composable
private fun UserInfoRow(
    birthYear: String,
    location: String,
    job: String,
    textColor: Color,
    dividerColor: Color,
    topPadding: Dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = topPadding),
    ) {
        Text(
            text = stringResource(R.string.birth_year_format, birthYear),
            style = PieceTheme.typography.bodyMM,
            color = textColor,
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        VerticalDivider(
            thickness = 1.dp,
            color = dividerColor,
            modifier = Modifier.height(12.dp)
        )

        Text(
            text = location,
            style = PieceTheme.typography.bodyMM,
            color = textColor,
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        VerticalDivider(
            thickness = 1.dp,
            color = dividerColor,
            modifier = Modifier.height(12.dp)
        )

        Text(
            text = job,
            style = PieceTheme.typography.bodyMM,
            color = textColor,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
    }
}

@Composable
private fun MatchingCardBackground(
    matchStatus: MatchStatus,
    matchType: MatchType,
    isExpanded: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val isMatched = matchStatus == MATCHED
    val isGreenLightToMe = matchStatus == GREEN_LIGHT && matchType == MatchType.AUTO

    val backgroundColor =
        if (isGreenLightToMe) PieceTheme.colors.primaryLight else PieceTheme.colors.white

    val imageContentScale = if (isExpanded) ContentScale.FillHeight else ContentScale.FillWidth
    val minHeight = if (isExpanded) 292.dp else 86.dp

    Box(
        modifier = Modifier
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
    ) {
        if (isMatched) {
            Image(
                painter = painterResource(R.drawable.bg_matched_card),
                contentDescription = "bg_matched_card",
                contentScale = imageContentScale,
                modifier = Modifier.matchParentSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            content()
        }
    }
}

@Preview
@Composable
private fun NewMatchingCardPreview() {
    PieceTheme {
        NewMatchingCard(isFreeMatching = false, onNewMatchingCardClick = {})
    }
}

@Preview
@Composable
private fun NewFreeMatchingCardPreview() {
    PieceTheme {
        NewMatchingCard(isFreeMatching = true, onNewMatchingCardClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchingUserCardPreview(
    @PreviewParameter(MatchInfoPreviewProvider::class) matchInfo: MatchInfo
) {
    PieceTheme {
        MatchingUserCard(
            matchInfo = matchInfo,
            remainTime = "00:00:00",
            onCardClick = {}
        )
    }
}

internal fun sampleMatchInfo(
    matchId: Int = 0,
    matchStatus: MatchStatus,
    isExpanded: Boolean = false,
    matchType: MatchType = MatchType.BASIC
) = MatchInfo(
    matchId = matchId,
    matchedUserId = 1,
    matchStatus = matchStatus,
    description = "음악과 요리를 좋아하는",
    nickname = "수줍은 수달",
    birthYear = "02",
    location = "광주광역시",
    job = "학생",
    isBlocked = false,
    matchedValueCount = 7,
    matchedValueList = listOf(
        "바깥 데이트 스킨십도 가능",
        "함께 술을 즐기고 싶어요",
        "커밍아웃은 가까운 친구에게만 했어요",
    ),
    matchType = matchType,
    matchedDateTime = "",
    isExpanded = isExpanded,
    contactViewed = false,
    imageViewed = false
)