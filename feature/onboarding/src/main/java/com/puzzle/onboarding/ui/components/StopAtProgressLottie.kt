package com.puzzle.onboarding.ui.components

import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

// Lottie 리소스의 마지막 프레임에 투명 레이어가 있어
// 1.0f까지 재생하면 애니메이션 종료 후 화면이 계속 비어있는 문제가 발생
// 위의 문제 때문에 마지막 직전 프레임(STOP_PROGRESS)에서 애니메이션을 고정
// 리소스가 수정되면 해당 로직 제거 필요
@Composable
internal fun StopAtProgressLottie(
    @RawRes lottieRes: Int,
    shouldPlay: Boolean,
    modifier: Modifier = Modifier
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))

    val animProgressState by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
        isPlaying = shouldPlay,
        restartOnPlay = true
    )

    var isStopped by remember { mutableStateOf(false) }

    val hasReachedTarget by remember {
        derivedStateOf { animProgressState >= STOP_PROGRESS }
    }

    LaunchedEffect(shouldPlay, hasReachedTarget) {
        if (shouldPlay) {
            isStopped = false
        }

        if (hasReachedTarget && !isStopped) {
            isStopped = true
        }
    }

    val finalProgress = if (isStopped) STOP_PROGRESS else animProgressState

    LottieAnimation(
        composition = composition,
        progress = { finalProgress },
        contentScale = ContentScale.FillWidth,
        modifier = modifier
    )
}

private const val STOP_PROGRESS = 0.99f