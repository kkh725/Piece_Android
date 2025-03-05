package com.puzzle.alarm

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.mvrx.compose.collectAsState
import com.airbnb.mvrx.compose.mavericksViewModel
import com.puzzle.alarm.contract.AlarmIntent
import com.puzzle.alarm.contract.AlarmState
import com.puzzle.common.ui.clickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.foundation.PieceTheme

@Composable
internal fun AlarmRoute(
    viewModel: AlarmViewModel = mavericksViewModel()
) {
    val state by viewModel.collectAsState()

    AlarmScreen(
        state = state,
        onItemClick = {
            viewModel.onIntent(AlarmIntent.OnItemClick(it))
        }
    )
}

@Composable
private fun AlarmScreen(
    state: AlarmState,
    onItemClick: (AlarmState.Type) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PieceTheme.colors.white),
    ) {
        PieceSubBackTopBar(
            title = stringResource(R.string.setting_notification),
            onBackClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.itemStates) { item ->
                AlarmItem(
                    type = item.type,
                    arriveTime = item.arrivedTime,
                    onItemClick = onItemClick,
                    modifier = if (item.isChecked) {
                        Modifier.background(PieceTheme.colors.white)
                    } else {
                        Modifier.background(PieceTheme.colors.primaryLight)
                    },
                )
            }
        }
    }
}

@Composable
private fun AlarmItem(
    type: AlarmState.Type,
    arriveTime: String,
    onItemClick: (AlarmState.Type) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = PieceTheme.colors.light2
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 20.dp)
            .clickable {
                onItemClick(type)
            }
    ) {
        Image(
            painter = painterResource(type.imageId),
            contentDescription = null,
            modifier = Modifier.size(32.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp)
        ) {
            Text(
                text = stringResource(type.titleId),
                style = PieceTheme.typography.bodySSB,
                color = PieceTheme.colors.black,
            )

            Text(
                text = stringResource(type.contentId),
                style = PieceTheme.typography.bodySR,
                color = PieceTheme.colors.black.copy(alpha = 0.4f),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = arriveTime,
                style = PieceTheme.typography.bodySR,
                color = PieceTheme.colors.black.copy(alpha = 0.4f),
            )
        }
    }
}

@Preview
@Composable
private fun AlarmScreenPreview() {
    PieceTheme {
        AlarmScreen(
            state = AlarmState(
                itemStates = listOf(
                    AlarmState.ItemState(
                        type = AlarmState.Type.PROFILE_APPROVED,
                        isChecked = false,
                    ),
                    AlarmState.ItemState(
                        type = AlarmState.Type.PROFILE_REJECTED,
                        isChecked = true,
                    ),
                    AlarmState.ItemState(
                        type = AlarmState.Type.MATCH_NEW,
                        isChecked = false,
                    ),
                    AlarmState.ItemState(
                        type = AlarmState.Type.MATCH_ACCEPTED,
                        isChecked = true,
                    ),
                    AlarmState.ItemState(
                        type = AlarmState.Type.MATCH_SUCCESS,
                        isChecked = false,
                    ),
                    AlarmState.ItemState(
                        type = AlarmState.Type.PROFILE_APPROVED,
                        isChecked = true,
                    ),
                    AlarmState.ItemState(
                        type = AlarmState.Type.PROFILE_REJECTED,
                        isChecked = false,
                        _arrivedTime = 1511111111111L,
                    ),
                )
            ),
            onItemClick = {},
        )
    }
}