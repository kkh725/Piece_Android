package com.puzzle.matching.graph.detail.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun DeclineMatchingDialog(
    nickname: String?,
    onDismissRequest: () -> Unit,
    onDeclineClick: () -> Unit,
) {
    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = buildAnnotatedString {
                    append("${nickname}님과의\n인연을 ")
                    withStyle(style = SpanStyle(color = PieceTheme.colors.error)) {
                        append("거절")
                    }
                    append("할까요?")
                },
                subText = stringResource(R.string.matching_refuse_subtext),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.back),
                rightButtonText = stringResource(R.string.refuse_matching),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = {
                    onDismissRequest()
                    onDeclineClick()
                },
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_detail_reject_popup")
}

@Preview
@Composable
fun DeclineMatchingDialogPreview() {
    DeclineMatchingDialog(
        nickname = "닉네임",
        onDismissRequest = {},
        onDeclineClick = {},
    )
}