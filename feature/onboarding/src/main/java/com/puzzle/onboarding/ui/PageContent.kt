package com.puzzle.onboarding.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.puzzle.common.ui.PieceGuideMessageAnimation
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.onboarding.model.OnboardingPageData
import com.puzzle.onboarding.model.PageContentType
import com.puzzle.onboarding.model.onboardingPages
import com.puzzle.onboarding.ui.components.StopAtProgressLottie

@Composable
internal fun PageContent(
    @StringRes titleRes: Int,
    pageContentType: PageContentType,
    isPageActive: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        PieceGuideMessageAnimation(
            visible = isPageActive,
            modifier = Modifier.padding(start = 20.dp)
        ) {
            Text(
                text = stringResource(titleRes),
                textAlign = TextAlign.Start,
                style = PieceTheme.typography.headingLSB,
                color = PieceTheme.colors.black,
            )
        }

        when (pageContentType) {
            is PageContentType.Image -> {
                Image(
                    painter = painterResource(pageContentType.imageRes),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(375f / 433f),
                    contentScale = ContentScale.FillWidth
                )
            }

            is PageContentType.Lottie -> {
                StopAtProgressLottie(
                    lottieRes = pageContentType.lottieRes,
                    shouldPlay = isPageActive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(375f / 433f),
                )
            }
        }
    }
}

class OnboardingPageProvider : PreviewParameterProvider<OnboardingPageData> {
    override val values: Sequence<OnboardingPageData> = onboardingPages.asSequence()
}

@Preview
@Composable
private fun PreviewOnboardingAllPages(
    @PreviewParameter(OnboardingPageProvider::class) pageData: OnboardingPageData
) {
    PieceTheme {
        PageContent(
            titleRes = pageData.titleRes,
            pageContentType = pageData.contentType,
            isPageActive = true
        )
    }
}