package com.puzzle.matching.graph.main.dialog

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

@Composable
internal fun ProfileRejectDialog(
    descriptionComposable: @Composable (() -> Unit)? = null,
    onEditButtonClick: () -> Unit,
) {
    PieceDialog(
        dialogTop = {
            PieceDialogIconTop(
                iconId = R.drawable.ic_notice,
                title = stringResource(R.string.please_edit_profile),
                descriptionComposable = descriptionComposable,
            )
        },
        dialogBottom = {
            PieceSolidButton(
                label = stringResource(R.string.edit_profile),
                onClick = onEditButtonClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 20.dp),
            )
        },
        onDismissRequest = {}
    )

    TrackScreenViewEvent(screenName = "match_main_profile_reject_popup")
}
