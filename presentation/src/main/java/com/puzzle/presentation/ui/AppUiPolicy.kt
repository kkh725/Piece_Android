package com.puzzle.presentation.ui

import com.puzzle.navigation.AnalyticsRoute
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NotificationRoute
import com.puzzle.navigation.OnboardingRoute
import com.puzzle.navigation.PauseRoute
import com.puzzle.navigation.ProfileGraph
import com.puzzle.navigation.SettingGraph
import com.puzzle.navigation.StoreRoute

object AppUiPolicy {
    val bottomBarHiddenRoutes = setOf(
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
        AnalyticsRoute::class,
    )

    val fullScreenRoutes = setOf(
        MatchingGraph.MatchingDetailRoute::class,
        MatchingGraph.ContactRoute::class,
        MatchingGraph.ProfilePreviewRoute::class,
    )

    val blackStatusBarRoutes = setOf(
        MatchingGraph.MatchingRoute::class,
    )

    val lightStatusBarRoutes = setOf(
        OnboardingRoute::class,
        StoreRoute::class,
    )

    val lightNavigationBarRoutes = setOf(
        StoreRoute::class,
    )
}
