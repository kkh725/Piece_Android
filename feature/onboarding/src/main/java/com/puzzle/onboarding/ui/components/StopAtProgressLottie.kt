package com.puzzle.onboarding.ui.components

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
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

    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
        isPlaying = shouldPlay,
        restartOnPlay = false,
        clipSpec = LottieClipSpec.Progress(0f, STOP_PROGRESS)
    )

    Box(modifier = modifier) {
        if (composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private const val STOP_PROGRESS = 0.99f