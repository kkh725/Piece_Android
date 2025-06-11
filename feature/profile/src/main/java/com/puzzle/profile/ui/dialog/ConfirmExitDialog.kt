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
    onContinueClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = { onContinueClick() },
        dialogTop = {
            PieceDialogIconTop(
                iconId = com.puzzle.designsystem.R.drawable.ic_notice,
                title = "작성 중인 프로필이 사라져요!",
                subText = "지금 뒤로 가면 프로필이 저장되지 않습니다.\n계속 이어서 작성해 보세요.",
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
