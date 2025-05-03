package com.puzzle.presentation.dialog

import androidx.compose.runtime.Composable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogIconTop

@Composable
internal fun BannedDialog(
    onInquiryClick: () -> Unit,
    onFinishClick: () -> Unit,
) {
    PieceDialog(
        onDismissRequest = {},
        dialogTop = {
            PieceDialogIconTop(
                iconId = R.drawable.ic_notice,
                title = "계정 이용이 영구 제한되었습니다.",
                subText = "궁금한 점이 있다면 고객센터로 문의해주세요.",
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = "문의하기",
                rightButtonText = "종료",
                onLeftButtonClick = onInquiryClick,
                onRightButtonClick = onFinishClick,
            )
        },
    )
}
