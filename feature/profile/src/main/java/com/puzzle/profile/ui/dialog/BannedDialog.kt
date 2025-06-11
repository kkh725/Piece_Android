package com.puzzle.profile.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogIconTop

@Composable
internal fun ConfirmExitDialog(
    title: String,
    subText: String,
    onContinueClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = { onContinueClick() },
        dialogTop = {
            PieceDialogIconTop(
                iconId = com.puzzle.designsystem.R.drawable.ic_notice,
                title = title,
                subText = subText,
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = "작성 중단하기",
                rightButtonText = "이어서 작성하기",
                onLeftButtonClick = onExitClick,
                onRightButtonClick = onContinueClick,
            )
        },
        modifier = Modifier.semantics { contentDescription = "ConfirmExitDialog" },
    )
}
