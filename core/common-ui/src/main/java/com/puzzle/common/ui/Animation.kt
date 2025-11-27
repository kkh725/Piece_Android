package com.puzzle.common.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private const val BOTTOM_BAR_ANIMATION_DURATION = 700
private const val AI_GUIDE_MESSAGE_ANIMATION_DURATION = 500
const val AI_GUIDE_BALLON_DURATION = 5000L
const val TEXT_DISPLAY_DURATION = 3000L
const val PAGE_TRANSITION_DURATION = 1000
fun pieceExitTransitionAnimation() = fadeOut(tween(BOTTOM_BAR_ANIMATION_DURATION))
fun pieceEnterTransitionAnimation() = fadeIn(tween(BOTTOM_BAR_ANIMATION_DURATION))

@Composable
fun PieceBottomBarAnimation(
    visible: Boolean,
    modifier: Modifier = Modifier,
    contents: @Composable AnimatedVisibilityScope.() -> Unit,
) = AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(BOTTOM_BAR_ANIMATION_DURATION)) + expandVertically(
        tween(
            BOTTOM_BAR_ANIMATION_DURATION
        )
    ),
    exit = fadeOut(tween(BOTTOM_BAR_ANIMATION_DURATION)) + shrinkVertically(
        tween(
            BOTTOM_BAR_ANIMATION_DURATION
        )
    ),
    content = contents,
    modifier = modifier,
)

@Composable
fun <S> PiecePageTransitionAnimation(
    targetState: S,
    modifier: Modifier = Modifier,
    content: @Composable() AnimatedContentScope.(targetState: S) -> Unit
) = AnimatedContent(
    targetState = targetState,
    transitionSpec = {
        fadeIn(tween(BOTTOM_BAR_ANIMATION_DURATION)) togetherWith fadeOut(
            tween(
                BOTTOM_BAR_ANIMATION_DURATION
            )
        )
    },
    content = content,
    modifier = modifier,
)

@Composable
fun <S> PieceCardTransitionAnimation(
    targetState: S,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit
) = AnimatedContent(
    targetState = targetState,
    transitionSpec = {
        (EnterTransition.None togetherWith ExitTransition.None)
            .using(SizeTransform(clip = false))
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
fun PieceGuideMessageAnimation(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) = AnimatedVisibility(
    visible = visible,
    enter = fadeIn(
        tween(
            durationMillis = AI_GUIDE_MESSAGE_ANIMATION_DURATION,
            easing = LinearEasing
        )
    ),
    exit = fadeOut(
        tween(
            durationMillis = AI_GUIDE_MESSAGE_ANIMATION_DURATION,
            easing = LinearEasing
        )
    ),
    content = content,
    modifier = modifier,
)
