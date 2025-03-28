package com.puzzle.common.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private const val ANIMATION_DURATION = 700
const val TEXT_DISPLAY_DURATION = 3000L
const val PAGE_TRANSITION_DURATION = 1000

fun pieceExitTransitionAnimation() = fadeOut(tween(ANIMATION_DURATION))
fun pieceEnterTransitionAnimation() = fadeIn(tween(ANIMATION_DURATION))

@Composable
fun PieceBottomBarAnimation(
    visible: Boolean,
    modifier: Modifier = Modifier,
    contents: @Composable () -> Unit,
) = AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(ANIMATION_DURATION)) + expandVertically(tween(ANIMATION_DURATION)),
    exit = fadeOut(tween(ANIMATION_DURATION)) + shrinkVertically(tween(ANIMATION_DURATION)),
    modifier = modifier,
) {
    contents()
}

@Composable
fun <S> PiecePageTransitionAnimation(
    targetState: S,
    modifier: Modifier = Modifier,
    content: @Composable() AnimatedContentScope.(targetState: S) -> Unit
) = AnimatedContent(
    targetState = targetState,
    transitionSpec = {
        fadeIn(tween(ANIMATION_DURATION)) togetherWith fadeOut(tween(ANIMATION_DURATION))
    },
    content = content,
    modifier = modifier,
)

@Composable
fun PieceVisibleAnimation(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) = AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + expandVertically(),
    exit = fadeOut() + shrinkVertically(),
    content = content,
    modifier = modifier,
)

@Composable
fun pieceColorTransitionAnimation(targetValue: Color) = animateColorAsState(
    targetValue = targetValue,
    animationSpec = tween(ANIMATION_DURATION),
)
