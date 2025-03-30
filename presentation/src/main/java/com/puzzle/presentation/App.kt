@file:OptIn(ExperimentalMaterial3Api::class)

package com.puzzle.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.ui.LocalSystemBarController
import com.puzzle.common.ui.NavigationBarColor
import com.puzzle.common.ui.PieceBottomBarAnimation
import com.puzzle.common.ui.StatusBarColor
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSnackBar
import com.puzzle.designsystem.component.PieceSnackBarHost
import com.puzzle.designsystem.component.PieceTopShadowFab
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.MatchingGraphBaseRoute
import com.puzzle.navigation.Route
import com.puzzle.navigation.getRouteName
import com.puzzle.navigation.shouldFullScreen
import com.puzzle.navigation.shouldHideBottomBar
import com.puzzle.presentation.navigation.AppBottomBar
import com.puzzle.presentation.navigation.AppNavHost

@Composable
fun App(
    snackBarHostState: SnackbarHostState,
    navController: NavHostController,
    navigateToBottomNaviDestination: (Route) -> Unit,
) {
    val currentDestination = navController.currentBackStackEntryAsState()
        .value?.destination

    Scaffold(
        snackbarHost = {
            PieceSnackBarHost(
                hostState = snackBarHostState,
                snackbar = { snackBarData -> PieceSnackBar(snackBarData) },
            )
        },
        containerColor = PieceTheme.colors.white,
        bottomBar = {
            PieceBottomBarAnimation(
                visible = currentDestination?.shouldHideBottomBar() == false,
                modifier = Modifier.navigationBarsPadding(),
            ) {
                AppBottomBar(
                    currentDestination = currentDestination,
                    navigateToBottomNaviDestination = navigateToBottomNaviDestination,
                )
            }
        },
        floatingActionButton = {
            PieceBottomBarAnimation(visible = currentDestination?.shouldHideBottomBar() == false) {
                PieceTopShadowFab(
                    onClick = { navigateToBottomNaviDestination(MatchingGraphBaseRoute) },
                    iconResId = R.drawable.ic_matching,
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
    ) { innerPadding ->
        EdgeToEdgeContent {
            val contentModifier = if (currentDestination?.shouldFullScreen() == true) {
                Modifier.consumeWindowInsets(innerPadding)
            } else {
                Modifier.padding(innerPadding)
            }

            AppNavHost(
                navController = navController,
                modifier = contentModifier,
            )
        }
    }

    currentDestination?.getRouteName()?.let { screenName ->
        TrackScreenViewEvent(
            key = currentDestination,
            screenName = screenName,
        )
    }

    SetSystemBarColor(currentDestination)
}

@Composable
private fun SetSystemBarColor(currentDestination: NavDestination?) {
    val statusBarColor = when {
        currentDestination?.shouldFullScreen() == true -> Color.Transparent
        currentDestination?.route?.startsWith(
            MatchingGraph.MatchingRoute::class.qualifiedName ?: ""
        ) == true -> PieceTheme.colors.black

        else -> PieceTheme.colors.white
    }

    val navigationBarColor = if (currentDestination?.shouldFullScreen() == true) {
        Color.Transparent
    } else {
        PieceTheme.colors.white
    }

    val systemBarController = LocalSystemBarController.current

    LaunchedEffect(statusBarColor) {
        systemBarController.setStatusBarColor(statusBarColor)
    }
    LaunchedEffect(navigationBarColor) {
        systemBarController.setNavigationBarColor(navigationBarColor)
    }
}

@Composable
fun EdgeToEdgeContent(content: @Composable () -> Unit) {
    val systemBarController = LocalSystemBarController.current
    val appliedStatusBarColor by systemBarController.statusBarColor.collectAsStateWithLifecycle()
    val appliedNavigationBarColor by systemBarController.navigationBarColor.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        content()

        Spacer(
            modifier = Modifier
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(appliedStatusBarColor)
        )

        Spacer(
            modifier = Modifier
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(appliedNavigationBarColor)
        )
    }

    StatusBarColor(appliedStatusBarColor)
    NavigationBarColor(appliedNavigationBarColor)
}
