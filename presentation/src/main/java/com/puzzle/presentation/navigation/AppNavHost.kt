package com.puzzle.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.puzzle.auth.navigation.authNavGraph
import com.puzzle.common.ui.pieceEnterTransitionAnimation
import com.puzzle.common.ui.pieceExitTransitionAnimation
import com.puzzle.matching.navigation.matchingNavGraph
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.notification.navigation.notificationNavigation
import com.puzzle.onboarding.navigation.onboardingNavigation
import com.puzzle.pause.navigation.pauseNavigation
import com.puzzle.profile.navigation.profileNavGraph
import com.puzzle.setting.navigation.settingNavGraph
import com.puzzle.store.navigation.storeNavigation

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        popExitTransition = { pieceExitTransitionAnimation() },
        popEnterTransition = { pieceEnterTransitionAnimation() },
        startDestination = AuthGraphBaseRoute,
        modifier = modifier,
    ) {
        onboardingNavigation()
        pauseNavigation()
        authNavGraph()
        matchingNavGraph()
        profileNavGraph()
        settingNavGraph()
        notificationNavigation()
        storeNavigation()
    }
}
