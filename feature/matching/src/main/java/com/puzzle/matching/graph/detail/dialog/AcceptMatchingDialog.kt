package com.puzzle.matching.graph.detail.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun AcceptMatchingDialog(
    nickname: String?,
    onDismissRequest: () -> Unit,
    onAcceptClick: () -> Unit,
){
    val analyticsHelper = LocalAnalyticsHelper.current

    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(nickname)
                    }
                    append(stringResource(R.string.purchase_accept_title))
                },
                subText = stringResource(R.string.matching_accept_subtext),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.back),
                rightButtonText = stringResource(R.string.accept_matching),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = {
                    onAcceptClick()

                    analyticsHelper.trackClickEvent(
                        screenName = "match_dialog",
                        buttonName = "accept_matching",
                    )
                }
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_main_accept_popup")
}

@Preview(showBackground = true)
@Composable
private fun PreviewBasicContactDialog() {
    PieceTheme {
        AcceptMatchingDialog(
            nickname = "감성적인 여우",
            onDismissRequest = {},
            onAcceptClick = {},
        )
    }
}
