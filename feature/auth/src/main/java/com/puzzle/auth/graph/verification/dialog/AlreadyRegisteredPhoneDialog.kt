package com.puzzle.auth.graph.verification.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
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

    val title = if (oAuthProvider == OAuthProvider.UNKNOWN) {
        stringResource(R.string.already_registered_unknown_title)
    } else {
        stringResource(
            R.string.already_registered_title,
            oAuthProvider.displayName
        )
    }

    PieceDialog(
        onDismissRequest = {},
        dialogTop = {
            PieceDialogIconTop(
                iconId = R.drawable.ic_notice,
                title = title,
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

private class OAuthProviderParameterProvider : PreviewParameterProvider<OAuthProvider> {
    override val values: Sequence<OAuthProvider> = OAuthProvider.entries.asSequence()
}

@Preview(showBackground = true)
@Composable
private fun PreviewAlreadyRegisteredPhoneDialog(
    @PreviewParameter(OAuthProviderParameterProvider::class) oAuthProvider: OAuthProvider
) {
    AlreadyRegisteredPhoneDialog(
        oAuthProvider = oAuthProvider,
        onConfirmButtonClick = {}
    )
}