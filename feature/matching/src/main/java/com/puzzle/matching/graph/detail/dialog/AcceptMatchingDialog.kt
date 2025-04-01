package com.puzzle.matching.graph.detail.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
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
    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(nickname)
                    }
                    append("님과의\n인연을 이어가시겠습니까?")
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
                    onDismissRequest()
                    onAcceptClick()
                },
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_main_accpet_popup")
}
