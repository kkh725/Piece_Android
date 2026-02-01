package com.puzzle.setting.graph.main.contract

import com.puzzle.common.base.UiState
import com.puzzle.domain.model.auth.OAuthProvider
import com.puzzle.domain.model.match.MatchingAgeSpec

data class SettingState(
    val oAuthProvider: OAuthProvider? = OAuthProvider.KAKAO,
    val email: String = "example@kakao.com",
    val isPushNotificationEnabled: Boolean = false,
    val isContactBlocked: Boolean = false,
    val lastRefreshTime: String = "YYYY년 MM월 DD일 00:00",
    val isLoadingContactsBlocked: Boolean = false,
    val version: String = "",
    val allowedMatchingMinAge: Int = MatchingAgeSpec.MIN,
    val allowedMatchingMaxAge: Int = MatchingAgeSpec.MAX
) : UiState
