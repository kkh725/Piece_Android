package com.puzzle.setting.graph.main.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogDefaultTop

@Composable
internal fun LogoutDialog(
    onDismissRequest: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = onDismissRequest,
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(R.string.setting_logout),
                subText = stringResource(R.string.setting_logout_description),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.cancel),
                rightButtonText = stringResource(R.string.confirm),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = onLogoutClick,
            )
        },
    )

    TrackScreenViewEvent(screenName = "logout_popup")
}
