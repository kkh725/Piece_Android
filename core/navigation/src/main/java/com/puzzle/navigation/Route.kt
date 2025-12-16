package com.puzzle.navigation

import kotlinx.serialization.Serializable

sealed interface Route

@Serializable
data object AuthGraphBaseRoute : Route

sealed interface AuthGraph : Route {
    @Serializable
    data object LoginRoute : AuthGraph

    @Serializable
    data object VerificationRoute : AuthGraph

    @Serializable
    data object SignUpRoute : AuthGraph
}

@Serializable
data object SettingGraphBaseRoute : Route

sealed interface SettingGraph : Route {
    @Serializable
    data object SettingRoute : SettingGraph

    @Serializable
    data object WithdrawRoute : SettingGraph

    @Serializable
    data class WebViewRoute(val title: String, val url: String) : SettingGraph
}

@Serializable
data object MatchingGraphBaseRoute : Route

sealed interface MatchingGraph : Route {
    @Serializable
    data object MatchingRoute : MatchingGraph

    @Serializable
    data class MatchingDetailRoute(val matchId : Int) : MatchingGraph

    @Serializable
    data class ReportRoute(val userId: Int, val userName: String) : MatchingGraph

    @Serializable
    data class BlockRoute(val matchId: Int, val userName: String) : MatchingGraph

    @Serializable
    data class ContactRoute(val matchId: Int) : MatchingGraph

    @Serializable
    data object ProfilePreviewRoute : MatchingGraph
}

@Serializable
data object ProfileGraphBaseRoute : Route

sealed interface ProfileGraph : Route {
    @Serializable
    data object RegisterProfileRoute : ProfileGraph

    @Serializable
    data object MainProfileRoute : ProfileGraph

    @Serializable
    data object ValueTalkProfileRoute : ProfileGraph

    @Serializable
    data object ValuePickProfileRoute : ProfileGraph

    @Serializable
    data object BasicProfileRoute : ProfileGraph
}

@Serializable
data object OnboardingRoute : Route

@Serializable
data object PauseRoute : Route

@Serializable
data object NotificationRoute : Route

@Serializable
data object StoreRoute : Route

@Serializable
data object AnalyticsRoute : Route
