package com.puzzle.matching.graph.main.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.component.PiecePullRefreshBox
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus.BEFORE_OPEN
import com.puzzle.domain.model.match.MatchStatus.GREEN_LIGHT
import com.puzzle.domain.model.match.MatchStatus.MATCHED
import com.puzzle.matching.graph.main.component.card.MatchingUserCard
import com.puzzle.matching.graph.main.component.card.NewMatchingCard
import com.puzzle.matching.graph.main.component.card.sampleMatchInfo
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentHashMapOf
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun MatchingUserScreen(
    isRefreshing: Boolean,
    canFreeMatch: Boolean,
    matchInfoList: ImmutableList<MatchInfo>,
    remainTimeHashMap: ImmutableMap<Int, String>,
    onMatchingCardClick: (MatchInfo) -> Unit,
    onNewMatchingCardClick: () -> Unit,
    onPullToRefresh: () -> Unit
) {
    PiecePullRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onPullToRefresh,
        modifier = Modifier.semantics { contentDescription = "MatchingUserScreen" }
    ) {
        LazyColumn(
            modifier = Modifier.semantics { contentDescription = "MatchingUserScreen" },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = matchInfoList,
                key = { it.matchId }
            ) { matchInfo ->
                MatchingUserCard(
                    matchInfo = matchInfo,
                    remainTime = remainTimeHashMap[matchInfo.matchId] ?: "00:00:00",
                    onCardClick = { onMatchingCardClick(matchInfo) }
                )
            }
            item {
                NewMatchingCard(
                    modifier = Modifier.padding(bottom = 18.dp),
                    isFreeMatching = canFreeMatch,
                    onNewMatchingCardClick = onNewMatchingCardClick
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun PreviewMatchingUserScreen() {
    var isExpanded by remember { mutableStateOf(false) }
    PieceTheme {
        MatchingUserScreen(
            matchInfoList = persistentListOf(
                sampleMatchInfo(1, MATCHED, isExpanded = isExpanded),
                sampleMatchInfo(2, GREEN_LIGHT, isExpanded = true),
                sampleMatchInfo(3, BEFORE_OPEN, isExpanded = isExpanded),
                sampleMatchInfo(4, MATCHED, isExpanded = true)
            ),
            remainTimeHashMap = persistentHashMapOf(3 to "00:00:01", 1 to "00:10:02"),
            onMatchingCardClick = { isExpanded = !isExpanded },
            onNewMatchingCardClick = {},
            canFreeMatch = true,
            isRefreshing = true,
            onPullToRefresh = {}
        )
    }
}

