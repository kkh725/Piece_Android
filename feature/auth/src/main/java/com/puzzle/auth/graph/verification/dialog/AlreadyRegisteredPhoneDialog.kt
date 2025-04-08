package com.puzzle.auth.graph.verification.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogIconTop
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.domain.model.auth.OAuthProvider

@Composable
internal fun AlreadyRegisteredPhoneDialog(
    oAuthProvider: OAuthProvider,
    onConfirmButtonClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = {},
        dialogTop = {
            PieceDialogIconTop(
                iconId = R.drawable.ic_notice,
                title = stringResource(
                    R.string.already_registered_title,
                    oAuthProvider.displayName
                ),
                subText = stringResource(R.string.already_registered_subtext),
            )
        },
        dialogBottom = {
            PieceSolidButton(
                label = stringResource(R.string.confirm),
                onClick = onConfirmButtonClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 20.dp),
            )
        },
    )

    TrackScreenViewEvent(screenName = "already_registered_popup")
}
