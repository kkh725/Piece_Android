package com.puzzle.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.puzzle.analytics.TrackNavigationDestination
import com.puzzle.common.ui.PieceBottomSheetState
import com.puzzle.common.ui.rememberPieceBottomSheetState
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.navigation.Route
import com.puzzle.navigation.SettingGraph
import com.puzzle.presentation.network.NetworkMonitor
import kotlin.reflect.KClass

@Composable
internal fun rememberPieceAppState(
    networkMonitor: NetworkMonitor,
    navController: NavHostController = rememberNavController(),
    bottomSheetState: PieceBottomSheetState = rememberPieceBottomSheetState(),
): PieceAppState {
    TrackNavigationDestination(navController)
    return remember(navController, networkMonitor, bottomSheetState) {
        PieceAppState(
            navController = navController,
            bottomSheetState = bottomSheetState,
            networkMonitor = networkMonitor,
        )
    }
}

@Stable
class PieceAppState(
    val navController: NavHostController,
    val bottomSheetState: PieceBottomSheetState,
    private val networkMonitor: NetworkMonitor,
) {
    val networkState
        @Composable get() = networkMonitor.networkState.collectAsStateWithLifecycle().value

    val currentDestination: NavDestination?
        @Composable get() = navController.currentBackStackEntryAsState().value?.destination

    val shouldHideBottomBar: Boolean
        @Composable get() = currentDestination.startsWithAnyRouteIn(AppUiPolicy.bottomBarHiddenRoutes)

    val shouldFullScreen: Boolean
        @Composable get() = currentDestination.startsWithAnyRouteIn(AppUiPolicy.fullScreenRoutes)

    val isWebViewRoute: Boolean
        @Composable get() = currentDestination.isRouteInHierarchy(SettingGraph.WebViewRoute::class)

    var showBannedDialog by mutableStateOf(false)

    val statusBarColor: Color
        @Composable get() = when {
            shouldFullScreen -> Color.Transparent
            currentDestination.startsWithAnyRouteIn(AppUiPolicy.blackStatusBarRoutes) -> PieceTheme.colors.black
            currentDestination.startsWithAnyRouteIn(AppUiPolicy.lightStatusBarRoutes) -> PieceTheme.colors.light3
            else -> PieceTheme.colors.white
        }

    val navigationBarColor: Color
        @Composable get() = when {
            shouldFullScreen -> Color.Transparent
            currentDestination.startsWithAnyRouteIn(AppUiPolicy.lightNavigationBarRoutes) -> PieceTheme.colors.light3
            else -> PieceTheme.colors.white
        }
}

private fun NavDestination?.startsWithAnyRouteIn(routes: Set<KClass<out Route>>): Boolean =
    this?.hierarchy?.any { dest ->
        routes.any { route -> dest.route?.startsWith(route.qualifiedName ?: "") == true }
    } == true

fun NavDestination?.isRouteInHierarchy(route: KClass<*>): Boolean =
    this?.hierarchy?.any { it.hasRoute(route) } == true
