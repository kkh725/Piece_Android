package com.puzzle.matching.graph.block.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogDefaultTop

@Composable
internal fun BlockDialog(
    userName: String,
    onDismissRequest: () -> Unit,
    onBlockClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = onDismissRequest,
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(R.string.block_dialog_title, userName),
                subText = stringResource(R.string.block_dialog_subtitle),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.cancel),
                rightButtonText = stringResource(R.string.block),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = onBlockClick,
            )
        },
    )

    TrackScreenViewEvent(screenName = "report_confirm_popup")
}
