package com.puzzle.presentation

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.navOptions
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.analytics.LocalAnalyticsHelper
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.event.PieceEvent.HideBottomSheet
import com.puzzle.common.event.PieceEvent.HideSnackBar
import com.puzzle.common.event.PieceEvent.ShowBannedDialog
import com.puzzle.common.event.PieceEvent.ShowBottomSheet
import com.puzzle.common.event.PieceEvent.ShowSnackBar
import com.puzzle.common.ui.SnackBarState
import com.puzzle.common.ui.isRelease
import com.puzzle.designsystem.R
import com.puzzle.designsystem.foundation.PieceTheme
import com.puzzle.domain.model.user.UserRole
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationEvent.BottomBarTo
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationEvent.TopLevelTo
import com.puzzle.navigation.NavigationEvent.Up
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.ProfileGraph
import com.puzzle.navigation.Route
import com.puzzle.navigation.SettingGraph
import com.puzzle.presentation.dialog.BannedDialog
import com.puzzle.presentation.network.NetworkMonitor
import com.puzzle.presentation.ui.PieceApp
import com.puzzle.presentation.ui.PieceAppState
import com.puzzle.presentation.ui.rememberPieceAppState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var networkMonitor: NetworkMonitor

    @Inject
    lateinit var analyticsHelper: AnalyticsHelper

    @Inject
    lateinit var navigationHelper: NavigationHelper

    @Inject
    lateinit var eventHelper: EventHelper

    private val viewModel: MainViewModel by viewModels()

    private var isInitialized: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        blockScreenShot()

        splashScreen.setKeepOnScreenCondition { isInitialized }
        lifecycleScope.launch {
            viewModel.initConfigure()

            if (intent.extras != null) handleNotificationIntent(intent)
            else viewModel.checkSessionRouting()

            delay(200L)
            isInitialized = false
        }

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CompositionLocalProvider(LocalAnalyticsHelper provides analyticsHelper) {
                val scope = rememberCoroutineScope()
                val forceUpdate by viewModel.forceUpdate.collectAsStateWithLifecycle()
                val maintenancePeriod by viewModel.maintenancePeriod.collectAsStateWithLifecycle()
                val userRole by viewModel.userRole.collectAsStateWithLifecycle()
                val snackBarHostState = remember { SnackbarHostState() }
                val appState = rememberPieceAppState(networkMonitor = networkMonitor)

                PieceTheme {
                    PieceApp(
                        appState = appState,
                        forceUpdate = forceUpdate,
                        maintenancePeriod = maintenancePeriod,
                        snackBarHostState = snackBarHostState,
                        navigateToBottomNaviDestination = { bottomBarDestination ->
                            if (isPendingUser(bottomBarDestination, userRole)) {
                                eventHelper.sendEvent(
                                    ShowSnackBar(
                                        SnackBarState.TextOnly(
                                            getString(R.string.profile_block_descriptioin)
                                        )
                                    )
                                )
                            } else {
                                navigationHelper.navigate(BottomBarTo(bottomBarDestination))
                            }
                        }
                    )

                    if (appState.showBannedDialog && appState.isWebViewRoute) {
                        BannedDialog(
                            onInquiryClick = {
                                navigationHelper.navigate(
                                    To(
                                        SettingGraph.WebViewRoute(
                                            title = "문의하기",
                                            url = BuildConfig.PIECE_CHANNEL_TALK_URL
                                        )
                                    )
                                )
                            },
                            onFinishClick = { finish() },
                        )
                    }
                }

                HandleSideEffects(
                    appState = appState,
                    snackBarHostState = snackBarHostState,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            viewModel.refreshAppStatus()
        }
    }

    private fun handleNotificationIntent(intent: Intent?) {
        intent?.getStringExtra(NOTIFCATION_ID)?.let { id ->
            viewModel.readNotification(id.toIntOrNull() ?: return@let)
            navigationHelper.navigate(To(MatchingGraph.MatchingRoute))

            // Todo : 서버 Fcm Data 스펙 변경되면 Notification Type이 추가되면 그대로 유지, 아니라면 navigation 로직 위로 올려야 함
//            intent?.getStringExtra(NOTIFCATION_TYPE)?.let { type ->
//                val notificationType = NotificationType.create(type)
//                when (notificationType) {
//                    else -> navigationHelper.navigate(To(MatchingGraph.MatchingRoute))
//                }
        }
    }

    @Composable
    private fun HandleSideEffects(
        appState: PieceAppState,
        snackBarHostState: SnackbarHostState,
    ) {
        LaunchedEffect(appState, snackBarHostState) {
            launch {
                navigationHelper.navigationFlow.collect { event ->
                    appState.handleNavigation(event)

                    // 네비게이션 작동 시 현재 화면에 뛰워져 있는 스낵바를 숨깁니다.
//                    snackBarHostState.currentSnackbarData?.dismiss()
                }
            }

            launch {
                eventHelper.eventFlow.collect { event ->
                    appState.handleEvent(
                        event = event,
                        snackBarHostState = snackBarHostState,
                    )
                }
            }
        }
    }

    private fun PieceAppState.handleNavigation(event: NavigationEvent) {
        when (event) {
            is To -> {
                val navOptions = navOptions {
                    if (event.popUpTo) {
                        popUpTo(
                            navController.currentBackStackEntry?.destination?.route
                                ?: navController.graph.startDestinationRoute
                                ?: AuthGraphBaseRoute.toString()
                        ) { inclusive = true }
                    }
                    launchSingleTop = true
                }

                navController.navigate(
                    route = event.route,
                    navOptions = navOptions
                )
            }

            is Up -> navController.navigateUp()

            is TopLevelTo -> {
                val topLevelNavOptions = navOptions {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }

                navController.navigate(
                    route = event.route,
                    navOptions = topLevelNavOptions
                )
            }

            is BottomBarTo -> {
                val topLevelNavOptions = navOptions {
                    popUpTo(MatchingGraph.MatchingRoute) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }

                navController.navigate(
                    route = event.route,
                    navOptions = topLevelNavOptions
                )
            }
        }
    }

    private suspend fun PieceAppState.handleEvent(
        snackBarHostState: SnackbarHostState,
        event: PieceEvent,
    ) {
        when (event) {
            is ShowSnackBar -> {
                snackBarHostState.currentSnackbarData?.dismiss()
                val raw = SnackBarState.toRaw(event.state)
                snackBarHostState.showSnackbar(raw)
            }

            HideSnackBar -> snackBarHostState.currentSnackbarData?.dismiss()

            is ShowBottomSheet -> {
                bottomSheetState.content = event.content
                bottomSheetState.show()
            }

            HideBottomSheet -> {
                bottomSheetState.content = bottomSheetState.content?.copy(onDismiss = {})
                bottomSheetState.hide()
            }

            ShowBannedDialog -> {
                showBannedDialog = true
            }
        }
    }

    private fun blockScreenShot() {
        // 디버그, QA 모드에서는 스크린샷을 허용합니다
        if (!isRelease()) return

        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    private fun isPendingUser(bottomBarDestination: Route, userRole: UserRole): Boolean =
        bottomBarDestination == ProfileGraph.MainProfileRoute && userRole != UserRole.USER

    companion object {
        private const val NOTIFCATION_ID = "notificationId"
        private const val NOTIFCATION_TYPE = "notificationType"
    }
}
