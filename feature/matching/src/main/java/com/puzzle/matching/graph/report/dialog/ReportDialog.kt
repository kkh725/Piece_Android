package com.puzzle.matching.graph.report.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogDefaultTop

@Composable
internal fun ReportDialog(
    userName: String,
    onDismissRequest: () -> Unit,
    onReportClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = onDismissRequest,
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(R.string.report_main_title, userName),
                subText = stringResource(R.string.report_subtitle),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.cancel),
                rightButtonText = stringResource(R.string.report),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = onReportClick,
            )
        },
    )

    TrackScreenViewEvent(screenName = "report_confirm_popup")
}
