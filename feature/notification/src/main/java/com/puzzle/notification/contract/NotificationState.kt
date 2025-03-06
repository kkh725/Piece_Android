package com.puzzle.notification.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.model.notification.NotificationType

data class NotificationState(
    val notifications: List<Notification> = listOf(
        Notification(
            notificationType = NotificationType.PROFILE_APPROVED,
            id = "1",
            title = "가입이 승인되었어요!",
            body = "매일 밤 10시, 설레는 인연을 만나보세요✨",
            dateTime = "2024.03.06 10:00",
            isRead = false
        ),
        Notification(
            notificationType = NotificationType.PROFILE_REJECTED,
            id = "2",
            title = "프로필이 반려되었어요😥",
            body = "반려 사유를 확인하고 수정해보세요!",
            dateTime = "2024.03.06 11:30",
            isRead = true
        ),
        Notification(
            notificationType = NotificationType.MATCH_NEW,
            id = "3",
            title = "새로운 인연 도착",
            body = "지금 상대방과의 퍼즐 조건을 맞춰보세요🍀",
            dateTime = "2024.03.06 15:45",
            isRead = false
        ),
        Notification(
            notificationType = NotificationType.MATCH_ACCEPTED,
            id = "4",
            title = "누군가 먼저 다가왔어요!",
            body = "당신을 기다리는 조건이 있어요. 마음이 동하면 응답해보세요💕",
            dateTime = "2024.03.06 18:20",
            isRead = true
        ),
        Notification(
            notificationType = NotificationType.MATCH_SUCCESS,
            id = "5",
            title = "퍼즐이 완성되었어요🎉",
            body = "OOO님과 연락처가 공개되었어요. 대화를 시작해보세요!",
            dateTime = "2024.03.06 20:10",
            isRead = false
        )
    ),
) : MavericksState
