package com.puzzle.matching.graph.block

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSolidButton
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.matching.graph.block.contract.BlockIntent
import com.puzzle.matching.graph.block.contract.BlockState
import com.puzzle.matching.graph.block.dialog.BlockDialog
import com.puzzle.matching.graph.block.dialog.BlockDoneDialog

@Composable
internal fun BlockRoute(viewModel: BlockViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BlockScreen(
        state = state,
        userName = viewModel.userName,
        onBackClick = { viewModel.onIntent(BlockIntent.OnBackClick) },
        onBlockButtonClick = { viewModel.onIntent(BlockIntent.OnBlockButtonClick) },
        onBlockDoneClick = { viewModel.onIntent(BlockIntent.OnBlockDoneClick) },
        onDismissClick = { viewModel.onIntent(BlockIntent.OnDismissClick) }
    )
}

@Composable
internal fun BlockScreen(
    state: BlockState,
    userName: String,
    onBackClick: () -> Unit,
    onBlockButtonClick: () -> Unit,
    onBlockDoneClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    var isBlockDialogShow by remember { mutableStateOf(false) }

    if (isBlockDialogShow) {
        BlockDialog(
            userName = userName,
            onDismissRequest = { isBlockDialogShow = false },
            onBlockClick = {
                isBlockDialogShow = false
                onBlockButtonClick()
            },
        )
    }

    if (state.isBlockDone) {
        BlockDoneDialog(
            userName = userName,
            onBlockDoneClick = onBlockDoneClick,
            onDismissRequest = onDismissClick
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        PieceSubBackTopBar(
            title = stringResource(R.string.block_title),
            onBackClick = onBackClick,
        )

        Text(
            text = stringResource(R.string.block_main_title, userName),
            textAlign = TextAlign.Start,
            style = PieceTheme.typography.headingLSB,
            color = PieceTheme.colors.black,
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp),
        )

        Text(
            text = stringResource(R.string.block_main_subtitle),
            textAlign = TextAlign.Start,
            style = PieceTheme.typography.bodySM,
            color = PieceTheme.colors.dark2,
            modifier = Modifier.padding(bottom = 52.dp),
        )

        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_block_matching_end),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp),
                )

                Text(
                    text = stringResource(R.string.block_matching_end),
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.dark1,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_block_matching_no_more),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp),
                )

                Text(
                    text = stringResource(R.string.block_no_more_matching),
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.dark1,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_block_notification),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp),
                )

                Text(
                    text = stringResource(R.string.block_no_notification),
                    style = PieceTheme.typography.bodyMSB,
                    color = PieceTheme.colors.dark1,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        PieceSolidButton(
            label = stringResource(R.string.next),
            onClick = { isBlockDialogShow = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp, top = 12.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewBlockScreen() {
    PieceTheme {
        BlockScreen(
            state = BlockState(),
            userName = "수줍은 수달",
            onBackClick = {},
            onBlockButtonClick = {},
            onBlockDoneClick = {},
            onDismissClick = {}
        )
    }
}
