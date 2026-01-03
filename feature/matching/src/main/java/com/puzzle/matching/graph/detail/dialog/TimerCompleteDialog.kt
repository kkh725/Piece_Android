package com.puzzle.matching.graph.detail.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogIconTop
import com.puzzle.designsystem.component.PieceDialogOneButtonBottom
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun TimerCompleteDialog(
    onHomeClick: () -> Unit
) {
    PieceDialog(
        dialogTop = {
            PieceDialogIconTop(
                iconId = R.drawable.ic_notice,
                title = stringResource(R.string.match_timer_complete_dialog_title),
                subText = stringResource(R.string.match_timer_complete_dialog_subtitle)
            )
        },
        dialogBottom = {
            PieceDialogOneButtonBottom(
                buttonText = stringResource(R.string.match_timer_complete_dialog_button_label),
                onButtonClick = {
                    onHomeClick()
                }
            )
        },
        onDismissRequest = {}
    )
}

@Preview
@Composable
private fun PreviewTimerCompleteDialog() {
    PieceTheme {
        TimerCompleteDialog({})
    }
}