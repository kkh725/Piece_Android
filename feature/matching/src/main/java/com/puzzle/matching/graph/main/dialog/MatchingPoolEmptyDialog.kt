package com.puzzle.matching.graph.main.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceDialog
import com.puzzle.designsystem.component.PieceDialogIconTop
import com.puzzle.designsystem.component.PieceDialogOneButtonBottom
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.matching.graph.main.constant.MatchingPoolEmptyType


@Composable
internal fun MatchingPoolEmptyDialog(
    matchingPoolEmptyType: MatchingPoolEmptyType,
    onNextTryClick: () -> Unit
) {

    val (subText, label) = when (matchingPoolEmptyType) {
        MatchingPoolEmptyType.Basic -> R.string.basic_matching_pool_empty_dialog_subtext to R.string.basic_matching_pool_empty_dialog_button_label
        MatchingPoolEmptyType.New -> R.string.new_matching_pool_empty_dialog_subtext to R.string.new_matching_pool_empty_dialog_button_label
    }

    PieceDialog(
        dialogTop = {
            PieceDialogIconTop(
                iconId = R.drawable.ic_notice,
                title = stringResource(R.string.matching_pool_empty_dialog_title),
                subText = stringResource(subText)
            )
        },
        dialogBottom = {
            PieceDialogOneButtonBottom(
                buttonText = stringResource(label),
                onButtonClick = {
                    onNextTryClick()
                }
            )
        },
        onDismissRequest = {}
    )
}

@Preview
@Composable
private fun PreviewBasicMatchingPoolEmptyDialog() {
    PieceTheme {
        Column {
            MatchingPoolEmptyDialog(MatchingPoolEmptyType.Basic,{})
        }
    }
}

@Preview
@Composable
private fun PreviewNewMatchingPoolEmptyDialog() {
    PieceTheme {
        Column {
            MatchingPoolEmptyDialog(MatchingPoolEmptyType.Basic,{})
        }
    }
}