package com.puzzle.matching.graph.detail.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun RefuseMatchingDialog(
    nickname: String?,
    onDismissRequest: () -> Unit,
    onRefuseClick: () -> Unit,
) {
    val analyticsHelper = LocalAnalyticsHelper.current

    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = buildAnnotatedString {
                    append(stringResource(R.string.matching_refuse_title_prefix, nickname ?: ""))
                    append(" ")
                    withStyle(style = SpanStyle(color = PieceTheme.colors.error)) {
                        append(stringResource(R.string.matching_refuse_keyword))
                    }
                    append(stringResource(R.string.matching_refuse_title_suffix))
                },
                subText = stringResource(R.string.matching_refuse_subtext),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.back),
                rightButtonText = stringResource(R.string.matching_refuse_button_label),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = {
                    onRefuseClick()

                    analyticsHelper.trackClickEvent(
                        screenName = "match_dialog",
                        buttonName = "refuse_matching",
                    )
                })
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_detail_refuse_popup")
}


@Preview
@Composable
fun RefuseMatchingDialogPreview() {
    RefuseMatchingDialog(
        nickname = "닉네임",
        onDismissRequest = {},
        onRefuseClick = {},
    )
}