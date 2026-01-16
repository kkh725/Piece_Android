package com.puzzle.presentation.ui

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
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.common.ui.LocalSystemBarState
import com.puzzle.common.ui.NavigationBarColor
import com.puzzle.common.ui.PieceBottomBarAnimation
import com.puzzle.common.ui.StatusBarColor
import com.puzzle.common.ui.blur
import com.puzzle.debug.DebugDrawer
import com.puzzle.designsystem.R
import com.puzzle.designsystem.component.PieceModalBottomSheet
import com.puzzle.designsystem.component.PieceSnackBar
import com.puzzle.designsystem.component.PieceSnackBarHost
import com.puzzle.designsystem.component.PieceTopShadowFab
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.configure.ForceUpdate
import com.puzzle.domain.model.configure.MaintenancePeriod
import com.puzzle.navigation.MatchingGraphBaseRoute
import com.puzzle.navigation.Route
import com.puzzle.presentation.maintenance.MaintenanceDialog
import com.puzzle.presentation.navigation.AppBottomBar
import com.puzzle.presentation.navigation.AppNavHost
import com.puzzle.presentation.network.NetworkScreen
import com.puzzle.presentation.update.ForceUpdateDialog
import com.puzzle.presentation.update.isShowForceUpdateDialog
import kotlinx.coroutines.launch

@Composable
internal fun PieceApp(
    appState: PieceAppState,
    forceUpdate: ForceUpdate?,
    maintenancePeriod: MaintenancePeriod?,
    snackBarHostState: SnackbarHostState,
    navigateToBottomNaviDestination: (Route) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val maintenanceString = maintenancePeriod?.maintenancePeriod?.takeIf { it.isNotBlank() }
    val isUpdateNeeded = maintenanceString == null && isShowForceUpdateDialog(context, forceUpdate)
    val isShowingPopup = maintenanceString != null || isUpdateNeeded

    DebugDrawer(navController = appState.navController) {
        PieceModalBottomSheet(bottomSheetState = appState.bottomSheetState) {
            Scaffold(
                modifier = Modifier.blur(isShowingPopup),
                containerColor = PieceTheme.colors.white,
                bottomBar = {
                    PieceBottomBarAnimation(
                        visible = !appState.shouldHideBottomBar,
                        modifier = Modifier.navigationBarsPadding(),
                    ) {
                        AppBottomBar(
                            appState = appState,
                            navigateToBottomNaviDestination = navigateToBottomNaviDestination,
                        )
                    }
                },
                floatingActionButton = {
                    if (!appState.shouldHideBottomBar) {
                        PieceTopShadowFab(
                            onClick = { navigateToBottomNaviDestination(MatchingGraphBaseRoute) },
                            iconResId = R.drawable.ic_matching,
                        )
                    }
                },
                floatingActionButtonPosition = FabPosition.Center,
            ) { innerPadding ->
                val isFullScreen = appState.shouldFullScreen
                val topPadding by animateDpAsState(
                    targetValue = if (isFullScreen) 0.dp else innerPadding.calculateTopPadding(),
                    label = "topPadding",
                )
                val bottomPadding by animateDpAsState(
                    targetValue = if (isFullScreen) 0.dp else innerPadding.calculateBottomPadding(),
                    label = "bottomPadding"
                )
                val contentModifier = Modifier.padding(
                    top = topPadding,
                    bottom = bottomPadding
                )

                EdgeToEdgeContent {
                    AppNavHost(
                        navController = appState.navController,
                        modifier = contentModifier,
                    )

                    BackHandler(appState.bottomSheetState.isVisible) {
                        scope.launch { appState.bottomSheetState.hide() }
                    }
                }
            }

            PieceSnackBarHost(
                hostState = snackBarHostState,
                snackbar = { snackBarData -> PieceSnackBar(snackBarData) },
            )

            NetworkScreen(appState.networkState)

            if (maintenanceString != null) {
                MaintenanceDialog(maintenancePeriodString = maintenanceString)
            } else if (isUpdateNeeded) {
                ForceUpdateDialog()
            }

            SetSystemBarColor(appState)
        }
    }
}

@Composable
private fun EdgeToEdgeContent(content: @Composable () -> Unit) {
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
private fun SetSystemBarColor(appState: PieceAppState) {
    val systemBarController = LocalSystemBarState.current
    val statusBarColor = appState.statusBarColor
    val navigationBarColor = appState.navigationBarColor

    LaunchedEffect(appState.statusBarColor) {
        systemBarController.setStatusBarColor(statusBarColor)
    }
    LaunchedEffect(appState.navigationBarColor) {
        systemBarController.setNavigationBarColor(navigationBarColor)
    }
}
