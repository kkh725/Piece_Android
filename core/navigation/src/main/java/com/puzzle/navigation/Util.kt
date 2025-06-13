package com.puzzle.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import kotlin.reflect.KClass

private val HIDDEN_BOTTOM_BAR_ROUTES = setOf(
    OnboardingRoute::class,
    PauseRoute::class,
    AuthGraphBaseRoute::class,
    MatchingGraph.BlockRoute::class,
    MatchingGraph.ReportRoute::class,
    MatchingGraph.ContactRoute::class,
    MatchingGraph.ProfilePreviewRoute::class,
    MatchingGraph.MatchingDetailRoute::class,
    ProfileGraph.RegisterProfileRoute::class,
    ProfileGraph.ValueTalkProfileRoute::class,
    ProfileGraph.ValuePickProfileRoute::class,
    ProfileGraph.BasicProfileRoute::class,
    SettingGraph.WithdrawRoute::class,
    SettingGraph.WebViewRoute::class,
    NotificationRoute::class,
    StoreRoute::class,
)

private val FULL_SCREEN_ROUTES = setOf(
    MatchingGraph.MatchingDetailRoute::class,
    MatchingGraph.ContactRoute::class,
    MatchingGraph.ProfilePreviewRoute::class,
)

fun NavDestination?.shouldHideBottomBar(): Boolean = this?.hierarchy?.any { destination ->
    HIDDEN_BOTTOM_BAR_ROUTES.any {
        destination.route?.startsWith(it.qualifiedName ?: "") == true
    }
} ?: false

fun NavDestination?.shouldFullScreen(): Boolean = this?.hierarchy?.any { destination ->
    FULL_SCREEN_ROUTES.any {
        destination.route?.startsWith(it.qualifiedName ?: "") == true
    }
} ?: false

fun NavDestination?.isWebViewRoute(): Boolean = this?.hierarchy?.any { destination ->
    destination.route?.startsWith(SettingGraph.WebViewRoute::class.qualifiedName ?: "") == true
} ?: false

fun NavDestination?.isRouteInHierarchy(route: KClass<*>): Boolean =
    this?.hierarchy?.any { it.hasRoute(route) } == true

fun NavDestination.getRouteName(): String? = this.route?.let { mapRouteToName(it) }

private fun mapRouteToName(route: String): String? = when {
    route.startsWith(AuthGraph.LoginRoute::class.qualifiedName.orEmpty()) -> "login_intro"
    route.startsWith(AuthGraph.VerificationRoute::class.qualifiedName.orEmpty()) -> "login_phone_verify"
    route.startsWith(SettingGraph.SettingRoute::class.qualifiedName.orEmpty()) -> "setting_intro"
    route.startsWith(MatchingGraph.ReportRoute::class.qualifiedName.orEmpty()) -> "report_intro"
    route.startsWith(MatchingGraph.BlockRoute::class.qualifiedName.orEmpty()) -> "block_intro"
    route.startsWith(MatchingGraph.ContactRoute::class.qualifiedName.orEmpty()) -> "contact_share_result"
    route.startsWith(ProfileGraph.MainProfileRoute::class.qualifiedName.orEmpty()) -> "profile_edit_basic"
    route.startsWith(ProfileGraph.ValueTalkProfileRoute::class.qualifiedName.orEmpty()) -> "profile_edit_value_talk"
    route.startsWith(ProfileGraph.ValuePickProfileRoute::class.qualifiedName.orEmpty()) -> "profile_edit_value_pick"
    route.startsWith(ProfileGraph.BasicProfileRoute::class.qualifiedName.orEmpty()) -> "profile_basic"
    route.startsWith(NotificationRoute::class.qualifiedName.orEmpty()) -> "notification"
    else -> null // Route 안에 내부적으로 여러 개의 페이지가 있는 화면이므로 해당 모듈 안에서 별도로 로깅합니다.
}
