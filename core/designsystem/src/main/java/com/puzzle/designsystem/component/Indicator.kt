package com.puzzle.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults.ProgressAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
fun PiecePageIndicator(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = (currentStep / totalSteps.toFloat()),
        animationSpec = ProgressAnimationSpec,
    )

    LinearProgressIndicator(
        progress = { progress },
        color = PieceTheme.colors.primaryDefault,
        trackColor = PieceTheme.colors.light2,
        gapSize = 0.dp,
        drawStopIndicator = {},
        modifier = modifier
            .height(4.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(100.dp))
            .background(PieceTheme.colors.light2),
    )
}

@Composable
fun PieceSpinnerOverlay() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
        )
    }

@Preview
@Composable
private fun PreviewPiecePageIndicator() {
    PieceTheme {
        PiecePageIndicator(
            currentStep = 3,
            totalSteps = 5,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun PreviewPieceSpinnerOverlay() =
    PieceTheme {
        PieceSpinnerOverlay()
    }