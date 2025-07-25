package com.puzzle.profile.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogIconTop

@Composable
internal fun ConfirmChangeImageDialog(
    onEditClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = { onExitClick() },
        dialogTop = {
            PieceDialogIconTop(
                iconId = com.puzzle.designsystem.R.drawable.ic_notice,
                title = "수정된 사진은 심사가 필요해요!",
                subText = "안전한 커뮤니티를 위해 사진은 심사를\n다시 진행해요. 신중하게 변경해 주세요!",
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = "뒤로",
                rightButtonText = "변경하기",
                onLeftButtonClick = onExitClick,
                onRightButtonClick = onEditClick,
            )
        },
        modifier = Modifier.semantics { contentDescription = "ConfirmExitDialog" },
    )
}
