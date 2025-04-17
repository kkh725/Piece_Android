package com.puzzle.notification

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.common.ui.throttledClickable
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.model.notification.NotificationType
import com.puzzle.notification.contract.NotificationIntent
import com.puzzle.notification.contract.NotificationState
import com.puzzle.notification.contract.NotificationState.PagingState

@Composable
internal fun NotificationRoute(
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    NotificationScreen(
        state = state,
        onNotificationClick = { viewModel.onIntent(NotificationIntent.OnItemClick(it)) },
        onBackClick = { viewModel.onIntent(NotificationIntent.OnBackClick) },
        onListEndReached = { viewModel.onIntent(NotificationIntent.OnListEndReached) }
    )
}

@Composable
private fun NotificationScreen(
    state: NotificationState,
    onNotificationClick: (Notification) -> Unit,
    onBackClick: () -> Unit,
    onListEndReached: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    val shouldStartPaginate by remember(state.pagingState) {
        derivedStateOf {
            state.pagingState == PagingState.IDLE && listState.firstVisibleItemIndex +
                    listState.layoutInfo.visibleItemsInfo.size >=
                    (state.notifications?.size ?: 0) - 10
        }
    }

    LaunchedEffect(shouldStartPaginate) {
        if (shouldStartPaginate) onListEndReached()
    }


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

        state.notifications?.let { notifications ->
            if (notifications.isNotEmpty()) {
                NotificationList(
                    listState = listState,
                    notifications = notifications,
                    onNotificationClick = onNotificationClick,
                    modifier = Modifier.weight(1f),
                )
            } else {
                NotificationNoDataScreen()
            }
        } ?: CircularProgressIndicator(
            color = PieceTheme.colors.primaryDefault,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun NotificationList(
    listState: LazyListState,
    notifications: List<Notification>,
    onNotificationClick: (Notification) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier
    ) {
        items(
            items = notifications,
            key = { it.id },
        ) { item ->
            NotificationItem(
                notification = item,
                onItemClick = onNotificationClick,
            )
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

@Composable
private fun NotificationNoDataScreen() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Spacer(modifier = Modifier.weight(2f))

        Image(
            painter = painterResource(R.drawable.ic_notification_nodata),
            contentDescription = null,
            modifier = Modifier.size(240.dp),
        )

        Text(
            text = "받은 알림이 없어요",
            style = PieceTheme.typography.headingSM,
            color = PieceTheme.colors.dark2,
        )

        Spacer(modifier = Modifier.weight(5f))
    }
}

@Preview
@Composable
private fun NotificationScreenPreview() {
    PieceTheme {
        NotificationScreen(
            state = NotificationState(
                notifications = listOf(
                    Notification(
                        notificationType = NotificationType.PROFILE_APPROVED,
                        id = 1,
                        title = "가입이 승인되었어요!",
                        body = "매일 밤 10시, 설레는 인연을 만나보세요✨",
                        dateTime = "2024.03.06 10:00",
                        isRead = false
                    ),
                    Notification(
                        notificationType = NotificationType.PROFILE_REJECTED,
                        id = 2,
                        title = "프로필이 반려되었어요😥",
                        body = "반려 사유를 확인하고 수정해보세요!",
                        dateTime = "2024.03.06 11:30",
                        isRead = true
                    ),
                    Notification(
                        notificationType = NotificationType.MATCH_NEW,
                        id = 3,
                        title = "새로운 인연 도착",
                        body = "지금 상대방과의 퍼즐 조건을 맞춰보세요🍀",
                        dateTime = "2024.03.06 15:45",
                        isRead = false
                    ),
                    Notification(
                        notificationType = NotificationType.MATCH_ACCEPTED,
                        id = 4,
                        title = "누군가 먼저 다가왔어요!",
                        body = "당신을 기다리는 조건이 있어요. 마음이 동하면 응답해보세요💕",
                        dateTime = "2024.03.06 18:20",
                        isRead = true
                    ),
                    Notification(
                        notificationType = NotificationType.MATCH_SUCCESS,
                        id = 5,
                        title = "퍼즐이 완성되었어요🎉",
                        body = "OOO님과 연락처가 공개되었어요. 대화를 시작해보세요!",
                        dateTime = "2024.03.06 20:10",
                        isRead = false
                    )
                )
            ),
            onNotificationClick = {},
            onBackClick = {},
            onListEndReached = {},
        )
    }
}
