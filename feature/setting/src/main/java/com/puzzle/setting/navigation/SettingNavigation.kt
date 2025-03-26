package com.puzzle.setting.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.puzzle.navigation.SettingGraphBaseRoute
import com.puzzle.navigation.SettingGraph
import com.puzzle.setting.graph.main.SettingRoute
import com.puzzle.setting.graph.webview.WebViewRoute
import com.puzzle.setting.graph.withdraw.WithdrawRoute

fun NavGraphBuilder.settingNavGraph() {
    navigation<SettingGraphBaseRoute>(
        startDestination = SettingGraph.SettingRoute,
    ) {
        composable<SettingGraph.SettingRoute> {
            SettingRoute()
        }

        composable<SettingGraph.WithdrawRoute> {
            WithdrawRoute()
        }

        composable<SettingGraph.WebViewRoute> { backStackEntry ->
            val webView = backStackEntry.toRoute<SettingGraph.WebViewRoute>()
            WebViewRoute(
                title = webView.title,
                url = webView.url,
            )
        }
    }
}
