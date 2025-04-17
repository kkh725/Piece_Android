package com.puzzle.auth.graph.login.contract

import com.puzzle.common.base.UiIntent
import com.puzzle.domain.model.auth.OAuthProvider
import com.puzzle.navigation.NavigationEvent

sealed class LoginIntent : UiIntent {
    data class Navigate(val navigationEvent: NavigationEvent) : LoginIntent()
    data class LoginOAuth(val oAuthProvider: OAuthProvider) : LoginIntent()
}
