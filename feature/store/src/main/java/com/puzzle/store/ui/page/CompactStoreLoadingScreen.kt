package com.puzzle.store.ui.page

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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

@Composable
internal fun CompactStoreLoadingScreen(
    onBackClick: () -> Unit
) {
    val progress = rememberSkeletonProgress()

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(PieceTheme.colors.light3)
            .padding(horizontal = 20.dp)
    ) {
        StoreTopBarLoading(onBackClick)

        val heights = listOf(200.dp, 78.dp, 78.dp, 78.dp, 78.dp)
        val itemCount = heights.size
        val segment = 1f / itemCount

        heights.forEachIndexed { index, height ->
            val start = index * segment
            val localProgress = ((progress - start) / segment).coerceIn(0f, 1f)
            val alpha = 0.2f + 0.7f * localProgress

            Spacer(
                modifier = Modifier
                    .padding(top = if (index == 0) 8.dp else 0.dp)
                    .fillMaxWidth()
                    .height(height)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PieceTheme.colors.white.copy(alpha = alpha))
            )
        }
    }
}


@Composable
private fun rememberSkeletonProgress(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "skeletonTransition")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress"
    )
    return progress
}

@Preview
@Composable
private fun PreviewCompactStoreLoadingScreen(){
    PieceTheme {
        CompactStoreLoadingScreen(
            onBackClick = {},
        )
    }
}
