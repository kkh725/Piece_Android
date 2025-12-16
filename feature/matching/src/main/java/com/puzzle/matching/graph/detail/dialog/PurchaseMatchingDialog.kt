package com.puzzle.matching.graph.detail.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogBottom
import com.puzzle.designsystem.component.PieceDialogDefaultTop
import com.puzzle.designsystem.component.PiecePurchaseDialogBottom
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.matching.graph.detail.common.constant.PurchaseType

@Composable
internal fun PurchaseDialog(
    nickname: String? = null,
    purchaseType: PurchaseType,
    onDismissRequest: () -> Unit,
    onAcceptClick: () -> Unit,
) {
    val puzzleCount = purchaseType.puzzleCount

    val (title, subText) = when (purchaseType) {
        PurchaseType.PURCHASE_CONTACT -> R.string.purchase_contact_title to R.string.purchase_contact_subtext
        PurchaseType.PURCHASE_ACCEPT_MATCHING -> R.string.purchase_accept_title to R.string.purchase_accept_subtext
        PurchaseType.PURCHASE_CHECK_PICTURE -> R.string.purchase_check_picture_title to R.string.purchase_check_picture_subtext
        PurchaseType.PURCHASE_NEW_MATCH -> R.string.purchase_find_new_match_title to R.string.purchase_find_new_match_subtext
    }

    val screenName = when(purchaseType){
        PurchaseType.PURCHASE_CONTACT -> "match_main_contact_dialog"
        PurchaseType.PURCHASE_ACCEPT_MATCHING -> "match_main_accept_dialog"
        PurchaseType.PURCHASE_CHECK_PICTURE -> "match_main_check_picture_dialog"
        PurchaseType.PURCHASE_NEW_MATCH -> "match_main_new_match_dialog"
    }

    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(nickname.orEmpty())
                    }
                    append(stringResource(title))
                },
                subText = buildAnnotatedString {
                    append("${stringResource(R.string.purchase_puzzle)} ")
                    withStyle(style = SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(stringResource(R.string.purchase_puzzle_count, puzzleCount))
                    }
                    append(stringResource(subText))
                }
            )
        },
        dialogBottom = {
            PiecePurchaseDialogBottom(
                imageId = R.drawable.ic_puzzle_white,
                leftButtonText = stringResource(R.string.back),
                rightButtonText = puzzleCount.toString(),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = {
                    onDismissRequest()
                    onAcceptClick()
                },
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = screenName)
}

@Composable
internal fun InsufficientPuzzleDialog(
    onDismissRequest: () -> Unit,
    onAcceptClick: () -> Unit,
){
    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(R.string.store_insufficient_puzzle),
                subText = stringResource(R.string.store_purchase_puzzle_in_store),
            )
        },
        dialogBottom = {
            PieceDialogBottom(
                leftButtonText = stringResource(R.string.back),
                rightButtonText = stringResource(R.string.store_purchase),
                onLeftButtonClick = onDismissRequest,
                onRightButtonClick = {
                    onDismissRequest()
                    onAcceptClick()
                },
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_main_accept_popup")
}

@Preview(showBackground = true, name = "Purchase Accept Matching")
@Composable
private fun PreviewPurchaseAcceptMatchingDialog() {
    PieceTheme {
        PurchaseDialog(
            nickname = "홍길동",
            purchaseType = PurchaseType.PURCHASE_ACCEPT_MATCHING,
            onDismissRequest = {},
            onAcceptClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Purchase Contact")
@Composable
private fun PreviewPurchaseContactDialog() {
    PieceTheme {
        PurchaseDialog(
            nickname = "홍길동",
            purchaseType = PurchaseType.PURCHASE_CONTACT,
            onDismissRequest = {},
            onAcceptClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Purchase Check Picture")
@Composable
private fun PreviewPurchaseCheckPictureDialog() {
    PieceTheme {
        PurchaseDialog(
            nickname = "홍길동",
            purchaseType = PurchaseType.PURCHASE_CHECK_PICTURE,
            onDismissRequest = {},
            onAcceptClick = {}
        )
    }
}

@Preview(showBackground = true, name = "New Matching")
@Composable
private fun PreviewNewMatchingDialog() {
    PieceTheme {
        PurchaseDialog(
            nickname = null,
            purchaseType = PurchaseType.PURCHASE_NEW_MATCH,
            onDismissRequest = {},
            onAcceptClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Insufficient Puzzle")
@Composable
private fun PreviewInsufficientPuzzleDialog() {
    PieceTheme {
        InsufficientPuzzleDialog(
            onDismissRequest = {},
            onAcceptClick = {},
        )
    }
}


