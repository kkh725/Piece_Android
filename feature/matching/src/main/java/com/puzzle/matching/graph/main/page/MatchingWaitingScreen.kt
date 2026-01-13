package com.puzzle.matching.graph.main.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PiecePullRefreshBox
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.matching.graph.main.component.card.NewMatchingCard

@Composable
internal fun MatchingWaitingScreen(
    isRefreshing: Boolean,
    canFreeMatch: Boolean,
    onCheckMyProfileClick: () -> Unit,
    onNewMatchingCardClick: () -> Unit,
    onPullToRefresh: () -> Unit
) {
    PiecePullRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onPullToRefresh,
    ) {
        Column(modifier = Modifier
            .semantics { contentDescription = "WaitingScreen" }
            .verticalScroll(rememberScrollState())) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PieceTheme.colors.white)
                    .padding(20.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                            append(stringResource(R.string.new_match_middle))
                        }
                        append(stringResource(R.string.new_match_suffix))
                    },
                    style = PieceTheme.typography.headingMSB,
                    color = PieceTheme.colors.black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                )

                Text(
                    text = stringResource(R.string.new_match_body),
                    style = PieceTheme.typography.bodySM,
                    color = PieceTheme.colors.dark3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 32.dp),
                )

                Image(
                    painter = painterResource(R.drawable.ic_onboarding_matching),
                    contentDescription = null,
                    modifier = Modifier
                        .size(260.dp)
                )

                Spacer(Modifier.height(32.dp))

                PieceSolidButton(
                    label = stringResource(R.string.check_my_profile),
                    onClick = onCheckMyProfileClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            NewMatchingCard(
                modifier = Modifier.padding(bottom = 18.dp),
                isFreeMatching = canFreeMatch,
                onNewMatchingCardClick = onNewMatchingCardClick
            )
        }
    }
}


@Preview
@Composable
private fun PreviewMatchingWaitingScreen() {
    PieceTheme {
        MatchingWaitingScreen(
            canFreeMatch = true,
            isRefreshing = false,
            onCheckMyProfileClick = {},
            onNewMatchingCardClick = {},
            onPullToRefresh = {}
        )
    }
}
