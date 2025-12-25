package com.puzzle.matching.graph.block.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun BlockDoneDialog(
    userName: String,
    onBlockDoneClick: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = {},
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(R.string.block_done_title, userName),
                subText = stringResource(R.string.block_done_subtitle),
            )
        },
        dialogBottom = {
            PieceSolidButton(
                label = stringResource(R.string.report_home),
                onClick = {
                    onDismissRequest()
                    onBlockDoneClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp, top = 12.dp),
            )
        },
    )

    TrackScreenViewEvent(screenName = "block_complete_popup")
}

@Preview
@Composable
private fun BlockDoneDialogPreview() = PieceTheme {
    BlockDoneDialog(
        userName = "김건흥",
        onBlockDoneClick = {},
        onDismissRequest = {}
    )
}
