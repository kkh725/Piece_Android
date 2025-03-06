package com.puzzle.notification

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
import com.puzzle.common.ui.throttledClickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.model.notification.NotificationType
import com.puzzle.notification.contract.NotificationIntent
import com.puzzle.notification.contract.NotificationState

@Composable
internal fun NotificationRoute(
    viewModel: NotificationViewModel = mavericksViewModel()
) {
    val state by viewModel.collectAsState()

    NotificationScreen(
        state = state,
        onNotificationClick = { viewModel.onIntent(NotificationIntent.OnItemClick(it)) },
        onBackClick = { viewModel.onIntent(NotificationIntent.OnBackClick) },
    )
}

@Composable
private fun NotificationScreen(
    state: NotificationState,
    onNotificationClick: (Notification) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PieceTheme.colors.white),
    ) {
        PieceSubBackTopBar(
            title = stringResource(R.string.setting_notification),
            onBackClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(
                items = state.notifications,
                key = { it.id },
            ) { item ->
                NotificationItem(
                    notification = item,
                    onItemClick = onNotificationClick,
                )
            }
        }
    }
}

@Composable
private fun NotificationItem(
    notification: Notification,
    onItemClick: (Notification) -> Unit,
) {
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = PieceTheme.colors.light2
    )

    Row(
        modifier = Modifier
            .then(
                if (notification.isRead) {
                    Modifier.background(PieceTheme.colors.white)
                } else {
                    Modifier.background(PieceTheme.colors.primaryLight)
                },
            )
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 20.dp)
            .throttledClickable(throttleTime = 1500L) { onItemClick(notification) }
    ) {
        val imgRes = when (notification.notificationType) {
            NotificationType.PROFILE_APPROVED -> R.drawable.ic_approve
            NotificationType.PROFILE_REJECTED -> R.drawable.ic_rebellion
            NotificationType.MATCH_NEW -> R.drawable.ic_basic
            NotificationType.MATCH_ACCEPTED -> R.drawable.ic_basic
            NotificationType.MATCH_SUCCESS -> R.drawable.ic_matching_success
        }
        Image(
            painter = painterResource(imgRes),
            contentDescription = null,
            modifier = Modifier.size(32.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp)
        ) {
            Text(
                text = notification.title,
                style = PieceTheme.typography.bodySSB,
                color = PieceTheme.colors.black,
            )

            Text(
                text = notification.body,
                style = PieceTheme.typography.bodySR,
                color = PieceTheme.colors.black.copy(alpha = 0.4f),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = notification.dateTime,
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
        NotificationScreen(
            state = NotificationState(),
            onNotificationClick = {},
            onBackClick = {},
        )
    }
}
