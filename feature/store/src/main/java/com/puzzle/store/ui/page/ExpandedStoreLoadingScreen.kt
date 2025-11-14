package com.puzzle.store.ui.page

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.store.ui.components.StoreTopBarLoading
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
internal fun ExpandedStoreLoadingScreen(
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PieceTheme.colors.light3)
            .padding(horizontal = 20.dp)
    ) {
        StoreTopBarLoading(onBackClick)

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            val bigAlpha = rememberBigCardPulse()

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(0.5f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PieceTheme.colors.white.copy(alpha = bigAlpha))
            )

            val progressList = rememberRightListSkeletonProgress()

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                progressList.forEach { progress ->
                    val alpha = 0.2f + 0.7f * progress
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PieceTheme.colors.white.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberBigCardPulse(): Float {
    val transition = rememberInfiniteTransition(label = "bigCardPulse")
    val alpha by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bigCardAlpha"
    )
    return alpha
}

@Composable
private fun rememberRightListSkeletonProgress(): ImmutableList<Float> {
    val transition = rememberInfiniteTransition(label = "rightListSkeleton")
    val baseProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "listProgress"
    )

    val itemCount = 4
    val delayStep = 1f / itemCount
    return List(itemCount) { index ->
        ((baseProgress - index * delayStep).coerceIn(0f, 1f))
    }.toImmutableList()
}


@Preview(
    widthDp = 1092,  // 2184px / 2 (Compose는 dp 기준, 픽셀 밀도에 따라 조정)
    heightDp = 984,  // 1968px / 2
)
@Composable
private fun PreviewExpandedStoreLoadingScreen() {
    PieceTheme {
        ExpandedStoreLoadingScreen({})
    }
}