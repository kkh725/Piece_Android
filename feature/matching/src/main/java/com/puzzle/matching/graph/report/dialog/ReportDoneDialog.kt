package com.puzzle.matching.graph.report.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.component.PieceSolidButton

@Composable
internal fun ReportDoneDialog(
    userName: String,
    onReportDoneClick: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = {},
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(R.string.report_done_title, userName),
                subText = stringResource(R.string.report_done_subtitle),
            )
        },
        dialogBottom = {
            PieceSolidButton(
                label = stringResource(R.string.report_home),
                onClick = {
                    onDismissRequest()
                    onReportDoneClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp, top = 12.dp),
            )
        },
    )

    TrackScreenViewEvent(screenName = "report_complete_popup")
}
