@file:OptIn(ExperimentalMaterial3Api::class)

package com.puzzle.presentation

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.puzzle.analytics.TrackScreenViewEvent
import com.puzzle.common.ui.NoRippleInteractionSource
import com.puzzle.common.ui.PieceBottomBarAnimation
import com.puzzle.common.ui.pieceColorTransitionAnimation
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceSnackBar
import com.puzzle.designsystem.component.PieceSnackBarHost
import com.puzzle.designsystem.component.PieceTopShadowFab
import com.puzzle.designsystem.foundation.NavigationBarColor
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.designsystem.foundation.StatusBarColor
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.MatchingGraphBaseRoute
import com.puzzle.navigation.ProfileGraph.MainProfileRoute
import com.puzzle.navigation.Route
import com.puzzle.navigation.SettingGraphBaseRoute
import com.puzzle.navigation.getRouteName
import com.puzzle.navigation.isRouteInHierarchy
import com.puzzle.navigation.shouldFullScreen
import com.puzzle.navigation.shouldHideBottomBar
import com.puzzle.presentation.navigation.AppNavHost
import com.puzzle.presentation.navigation.TopLevelDestination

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

    SystemBarColor(currentDestination)

    currentDestination?.getRouteName()?.let { screenName ->
        TrackScreenViewEvent(
            key = currentDestination,
            screenName = screenName,
        )
    }
}

@Composable
private fun AppBottomBar(
    currentDestination: NavDestination?,
    navigateToBottomNaviDestination: (Route) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = Modifier
            .height(71.dp)
            .drawBehind {
                val shadowHeight = 3.dp.toPx()

                // ✅ 그림자 상단에 그리도록 위치 설정
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.1f),
                        ),
                        startY = 0f,
                        endY = shadowHeight
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                    size = Size(size.width, shadowHeight)
                )
            }
    ) {
        NavigationBar(
            containerColor = PieceTheme.colors.white,
            modifier = modifier
                .align(Alignment.BottomCenter)
                .height(68.dp),
        ) {
            TopLevelDestination.topLevelDestinations.forEach { topLevelRoute ->
                NavigationBarItem(
                    icon = {
                        if (topLevelRoute != TopLevelDestination.MATCHING) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 2.dp),
                            ) {
                                Icon(
                                    painter = painterResource(topLevelRoute.iconDrawableId),
                                    contentDescription = topLevelRoute.contentDescription,
                                    modifier = Modifier.size(32.dp),
                                )

                                Text(
                                    text = topLevelRoute.title,
                                    style = PieceTheme.typography.captionM,
                                )
                            }
                        }
                    },
                    alwaysShowLabel = false,
                    selected = currentDestination.isRouteInHierarchy(topLevelRoute.route),
                    colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                        selectedIconColor = PieceTheme.colors.primaryDefault,
                        unselectedIconColor = PieceTheme.colors.dark3,
                        selectedTextColor = PieceTheme.colors.primaryDefault,
                        unselectedTextColor = PieceTheme.colors.dark3,
                        indicatorColor = Color.Transparent,
                    ),
                    interactionSource = remember { NoRippleInteractionSource() },
                    onClick = {
                        when (topLevelRoute) {
                            TopLevelDestination.MATCHING -> navigateToBottomNaviDestination(
                                MatchingGraphBaseRoute
                            )

                            TopLevelDestination.PROFILE -> navigateToBottomNaviDestination(
                                MainProfileRoute
                            )

                            TopLevelDestination.SETTING -> navigateToBottomNaviDestination(
                                SettingGraphBaseRoute
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SystemBarColor(currentDestination: NavDestination?) {
    val view = LocalView.current
    val window = (view.context as Activity).window
    if (!view.isInEditMode) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
    } else {
        WindowCompat.setDecorFitsSystemWindows(window, true)
    }

    SetStatusBarColor(currentDestination)
    SetNavigationBarColor(currentDestination)
}

@Composable
private fun SetStatusBarColor(currentDestination: NavDestination?) {
    val statusBarColor by pieceColorTransitionAnimation(
        targetValue = when {
            currentDestination?.shouldFullScreen() == true -> Color.Transparent
            currentDestination?.route?.startsWith(
                MatchingGraph.MatchingRoute::class.qualifiedName ?: ""
            ) == true -> PieceTheme.colors.black

            else -> PieceTheme.colors.white
        }
    )

    StatusBarColor(statusBarColor)
}

@Composable
private fun SetNavigationBarColor(currentDestination: NavDestination?) {
    val navigationBarColor: Color by pieceColorTransitionAnimation(
        targetValue = if (currentDestination?.shouldFullScreen() == true) Color.Transparent
        else PieceTheme.colors.white,
    )

    NavigationBarColor(navigationBarColor)
}
