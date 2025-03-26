package com.puzzle.profile.graph.register.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogIconTop

@Composable
internal fun ProfileWarningDialog(
    onBackClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = onDismiss,
        dialogTop = {
            PieceDialogIconTop(
                iconId = R.drawable.ic_notice,
                title = stringResource(R.string.profile_warning_title),
                subText = stringResource(R.string.profile_warning_description),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.back),
                rightButtonText = stringResource(R.string.profile_continue),
                onLeftButtonClick = {
                    onDismiss()
                    onBackClick()
                },
                onRightButtonClick = onDismiss,
            )
        },
    )

    TrackScreenViewEvent(screenName = "basic_info_exit_popup")
}
