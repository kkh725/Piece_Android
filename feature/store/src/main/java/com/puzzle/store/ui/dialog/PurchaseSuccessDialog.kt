package com.puzzle.store.ui.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun PurchaseSuccessDialog(
    purchasedPuzzleCount: Int,
    onHomeClick: () -> Unit,
    onDismiss: () -> Unit,
) {

    val rawText = stringResource(R.string.store_purchase_success_dialog_title, purchasedPuzzleCount.toString())

    val target = purchasedPuzzleCount.toString()
    val start = rawText.indexOf(target)
    val end = start + target.length

    PieceDialog(
        onDismissRequest = onDismiss,
        dialogTop = {
            PieceDialogDefaultTop(
                title = buildAnnotatedString {
                    append(rawText)
                    addStyle(
                        style = SpanStyle(color = PieceTheme.colors.primaryDefault),
                        start = start,
                        end = end
                    )
                },
                subText = stringResource(R.string.store_purchase_success_dialog_subtext)
            )
        },
        dialogBottom = {
            PieceSolidButton(
                label = stringResource(R.string.store_purchase_success_dialog_btn_label),
                onClick = {
                    onDismiss()
                    onHomeClick()
                },
                modifier = Modifier
                    .semantics { contentDescription = "PurchaseSuccessDialog" }
                    .fillMaxWidth()
                    .padding(bottom = 20.dp, top = 12.dp)
            )
        }
    )
}

@Preview
@Composable
private fun PreviewPurchaseSuccessDialog() {
    PieceTheme {
        PurchaseSuccessDialog(
            purchasedPuzzleCount = 3,
            onHomeClick = {  },
            onDismiss = {  }
        )
    }
}
