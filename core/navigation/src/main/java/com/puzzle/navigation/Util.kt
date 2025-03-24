package com.puzzle.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import kotlin.reflect.KClass

private val HIDDEN_BOTTOM_BAR_ROUTES = setOf(
    OnboardingRoute::class,
    AuthGraph::class,
    MatchingGraphDest.BlockRoute::class,
    MatchingGraphDest.ReportRoute::class,
    MatchingGraphDest.ContactRoute::class,
    MatchingGraphDest.ProfilePreviewRoute::class,
    MatchingGraphDest.MatchingDetailRoute::class,
    ProfileGraphDest.RegisterProfileRoute::class,
    ProfileGraphDest.ValueTalkProfileRoute::class,
    ProfileGraphDest.ValuePickProfileRoute::class,
    ProfileGraphDest.BasicProfileRoute::class,
    SettingGraphDest.WithdrawRoute::class,
    SettingGraphDest.WebViewRoute::class,
    NotificationRoute::class,
)

private val FULL_SCREEN_ROUTES = setOf(
    MatchingGraphDest.MatchingDetailRoute::class,
    MatchingGraphDest.ContactRoute::class,
    MatchingGraphDest.ProfilePreviewRoute::class,
)

fun getRouteClassName(route: String?): String? = route?.substringAfterLast(".")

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

fun NavDestination?.isRouteInHierarchy(route: KClass<*>): Boolean =
    this?.hierarchy?.any { it.hasRoute(route) } == true
