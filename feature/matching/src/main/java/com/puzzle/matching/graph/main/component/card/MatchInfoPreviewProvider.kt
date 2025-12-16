package com.puzzle.matching.graph.main.component.card

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus.GREEN_LIGHT
import com.puzzle.domain.model.match.MatchStatus.WAITING
import com.puzzle.domain.model.match.MatchStatus.BEFORE_OPEN
import com.puzzle.domain.model.match.MatchStatus.RESPONDED
import com.puzzle.domain.model.match.MatchStatus.MATCHED
import com.puzzle.domain.model.match.MatchType


class MatchInfoPreviewProvider : PreviewParameterProvider<MatchInfo> {

    override val values: Sequence<MatchInfo> = sequenceOf(
        sampleMatchInfo(matchStatus = GREEN_LIGHT,matchType = MatchType.AUTO,),
        sampleMatchInfo(matchStatus = MATCHED),
        sampleMatchInfo(matchStatus = RESPONDED),
        sampleMatchInfo(matchStatus = WAITING),
        sampleMatchInfo(matchStatus = GREEN_LIGHT, matchType = MatchType.TRIAL),
        sampleMatchInfo(matchStatus = BEFORE_OPEN, isExpanded = true),
        sampleMatchInfo(matchStatus = WAITING, isExpanded = true),
        sampleMatchInfo(matchStatus = GREEN_LIGHT, matchType = MatchType.AUTO,isExpanded = true),
        sampleMatchInfo(matchStatus = RESPONDED, isExpanded = true),
        sampleMatchInfo(matchStatus = MATCHED, isExpanded = true),
        sampleMatchInfo(matchStatus = GREEN_LIGHT, matchType = MatchType.PREMIUM, isExpanded = true)
    )
}
