package com.puzzle.onboarding.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.puzzle.designsystem.R

@Immutable
data class OnboardingPageData(
    val screenName: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val buttonLabelRes: Int?,
    val contentType: PageContentType
)

@Immutable
sealed class PageContentType {

    @Immutable
    data class Lottie(
        @param:RawRes val lottieRes: Int,
    ) : PageContentType()

    @Immutable
    data class Image(
        @param:DrawableRes val imageRes: Int
    ) : PageContentType()
}

internal val onboardingPages = listOf(
    OnboardingPageData(
        screenName = "onboarding_basic",
        titleRes = R.string.onboarding_basic_title,
        buttonLabelRes = R.string.onboarding_basic_button,
        contentType = PageContentType.Lottie(
            R.raw.onboarding_basic,
        )
    ),
    OnboardingPageData(
        screenName = "onboarding_premium",
        titleRes = R.string.onboarding_premium_title,
        buttonLabelRes = R.string.onboarding_premium_button,
        contentType = PageContentType.Lottie(
            R.raw.onboarding_premium,
        )
    ),
    OnboardingPageData(
        screenName = "onboarding_greenlight",
        titleRes = R.string.onboarding_greenlight_title,
        buttonLabelRes = R.string.onboarding_greenlight_button,
        contentType = PageContentType.Lottie(
            R.raw.onboarding_greenlight,
        )
    ),
    OnboardingPageData(
        screenName = "onboarding_talk",
        titleRes = R.string.onboarding_talk_title,
        buttonLabelRes = R.string.onboarding_talk_button,
        contentType = PageContentType.Lottie(
            R.raw.onboarding_talk,
        )
    ),
    OnboardingPageData(
        screenName = "onboarding_camera_block",
        titleRes = R.string.onboarding_camera_block_title,
        buttonLabelRes = null,
        contentType = PageContentType.Image(R.drawable.ic_onboarding_screenshot)
    )
)