package com.puzzle.domain.model.user

data class UserSetting(
    val isNotificationEnabled: Boolean,
    val isAcquaintanceBlockEnabled: Boolean,
    val allowedMinAge: Int,
    val allowedMaxAge: Int
)
