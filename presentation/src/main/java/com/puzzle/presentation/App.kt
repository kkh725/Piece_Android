package com.puzzle.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.ui.LocalSystemBarState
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
import com.puzzle.navigation.StoreRoute
import com.puzzle.navigation.getRouteName
import com.puzzle.navigation.shouldFullScreen
import com.puzzle.navigation.shouldHideBottomBar
import com.puzzle.presentation.navigation.AppBottomBar
import com.puzzle.presentation.navigation.AppNavHost
import kotlinx.coroutines.launch

@Composable
fun App(
    snackBarHostState: SnackbarHostState,
    sheetState: ModalBottomSheetState,
    navController: NavHostController,
    currentDestination: NavDestination?,
    navigateToBottomNaviDestination: (Route) -> Unit,
) {
    val scope = rememberCoroutineScope()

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
            if (currentDestination?.shouldHideBottomBar() == false) {
                PieceTopShadowFab(
                    onClick = { navigateToBottomNaviDestination(MatchingGraphBaseRoute) },
                    iconResId = R.drawable.ic_matching,
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
    ) { innerPadding ->
        EdgeToEdgeContent {
            val shouldFullScreen = currentDestination?.shouldFullScreen() == true

            val targetTopPadding = if (shouldFullScreen) 0.dp
            else innerPadding.calculateTopPadding()
            val targetBottomPadding = if (shouldFullScreen) 0.dp
            else innerPadding.calculateBottomPadding()

            val animatedTop by animateDpAsState(targetTopPadding, label = "topPadding")
            val animatedBottom by animateDpAsState(targetBottomPadding, label = "bottomPadding")

            val contentModifier = Modifier.padding(
                top = animatedTop,
                bottom = animatedBottom
            )

            AppNavHost(
                navController = navController,
                modifier = contentModifier,
            )

            BackHandler(sheetState.isVisible) {
                scope.launch { sheetState.hide() }
            }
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
fun EdgeToEdgeContent(content: @Composable () -> Unit) {
    val systemBarState = LocalSystemBarState.current
    val statusBarColor by systemBarState.statusBarColor.collectAsStateWithLifecycle()
    val navigationBarColor by systemBarState.navigationBarColor.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        content()

        Spacer(
            modifier = Modifier
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(statusBarColor)
        )

        Spacer(
            modifier = Modifier
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(navigationBarColor)
        )
    }

    StatusBarColor(statusBarColor)
    NavigationBarColor(navigationBarColor)
}

@Composable
private fun SetSystemBarColor(currentDestination: NavDestination?) {
    val statusBarColor = when {
        currentDestination?.shouldFullScreen() == true -> Color.Transparent
        currentDestination?.route?.startsWith(
            MatchingGraph.MatchingRoute::class.qualifiedName ?: ""
        ) == true -> PieceTheme.colors.black

        currentDestination?.route?.startsWith(
            StoreRoute::class.qualifiedName ?: ""
        ) == true -> PieceTheme.colors.light3

        else -> PieceTheme.colors.white
    }

    val navigationBarColor = when {
        currentDestination?.shouldFullScreen() == true -> Color.Transparent
        currentDestination?.route?.startsWith(
            StoreRoute::class.qualifiedName ?: ""
        ) == true -> PieceTheme.colors.light3

        else -> PieceTheme.colors.white
    }

    val systemBarController = LocalSystemBarState.current

    LaunchedEffect(statusBarColor) {
        systemBarController.setStatusBarColor(statusBarColor)
    }
    LaunchedEffect(navigationBarColor) {
        systemBarController.setNavigationBarColor(navigationBarColor)
    }
}
