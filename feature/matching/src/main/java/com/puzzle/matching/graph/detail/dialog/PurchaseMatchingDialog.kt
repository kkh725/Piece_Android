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
import com.puzzle.matching.graph.detail.common.constant.PurchaseDialogType

@Composable
internal fun PurchaseContactDialog(
    nickname: String?,
    puzzleCount : Int = 3,
    onDismissRequest: () -> Unit,
    onAcceptClick: (PurchaseDialogType) -> Unit,
){
    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = PieceTheme.colors.primaryDefault)) {
                        append(nickname)
                    }
                    append(stringResource(R.string.purchase_contact_title))
                },
                subText = buildAnnotatedString {
                    append("${stringResource(R.string.purchase_puzzle)} ")
                    withStyle(
                        style = SpanStyle(color = PieceTheme.colors.primaryDefault)
                    ) {
                        append(stringResource(R.string.purchase_puzzle_count, puzzleCount))
                    }
                    append(stringResource(R.string.purchase_contact_subtext))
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
                    onAcceptClick(PurchaseDialogType.PurchaseContact(nickname ?: ""))
                },
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_main_accept_popup")
}


@Composable
internal fun PurchaseNewMatchDialog(
    puzzleCount : Int = 2,
    onDismissRequest: () -> Unit,
    onAcceptClick: (PurchaseDialogType) -> Unit,
){
    PieceDialog(
        dialogTop = {
            PieceDialogDefaultTop(
                title = stringResource(R.string.purchase_find_new_match_title),
                subText = buildAnnotatedString {
                    append("${stringResource(R.string.purchase_puzzle)} ")
                    withStyle(
                        style = SpanStyle(color = PieceTheme.colors.primaryDefault)
                    ) {
                        append(stringResource(R.string.purchase_puzzle_count, puzzleCount))
                    }
                    append(stringResource(R.string.purchase_find_new_match_subtext))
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
                    onAcceptClick(PurchaseDialogType.PurchaseNewMatch)
                },
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_main_accept_popup")
}

@Composable
internal fun InsufficientPuzzleDialog(
    onDismissRequest: () -> Unit,
    onAcceptClick: (PurchaseDialogType) -> Unit,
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
                    onAcceptClick(PurchaseDialogType.InsufficientPuzzle)
                },
            )
        },
        onDismissRequest = onDismissRequest,
    )

    TrackScreenViewEvent(screenName = "match_main_accept_popup")
}

@Preview(showBackground = true)
@Composable
private fun PreviewPurchaseContactDialog() {
    PieceTheme {
        PurchaseContactDialog(
            nickname = "수줍은 수달",
            puzzleCount = 3,
            onDismissRequest = {},
            onAcceptClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewPurchaseNewMatchDialog() {
    PieceTheme {
        PurchaseNewMatchDialog(
            puzzleCount = 2,
            onDismissRequest = {},
            onAcceptClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewInsufficientPuzzleDialog() {
    PieceTheme {
        InsufficientPuzzleDialog(
            onDismissRequest = {},
            onAcceptClick = {},
        )
    }
}

