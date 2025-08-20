package com.puzzle.presentation.notification

enum class NotificationType {
    // 심사 승인
    PROFILE_APPROVED,

    // 심사 반려
    PROFILE_REJECTED,

    // 프로필 이미지 재심사 승인
    PROFILE_IMAGE_APPROVED,

    // 프로필 이미지 재심사 반려
    PROFILE_IMAGE_REJECTED,

    // 새로운 매칭
    MATCH_NEW,

    // 상대방이 먼저 매칭 수락
    MATCH_ACCEPTED,

    // 매칭 성사(상대방과 사용자 모두 수락)
    MATCH_COMPLETED;

    companion object {
        fun create(value: String): NotificationType? =
            NotificationType.entries.firstOrNull { it.name == value }
    }
}
