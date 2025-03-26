package com.puzzle.profile.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.puzzle.navigation.ProfileGraphBaseRoute
import com.puzzle.navigation.ProfileGraph
import com.puzzle.profile.graph.basicprofile.BasicProfileRoute
import com.puzzle.profile.graph.main.MainProfileRoute
import com.puzzle.profile.graph.register.RegisterProfileRoute
import com.puzzle.profile.graph.valuepick.ValuePickRoute
import com.puzzle.profile.graph.valuetalk.ValueTalkRoute

fun NavGraphBuilder.profileNavGraph() {
    navigation<ProfileGraphBaseRoute>(startDestination = ProfileGraph.RegisterProfileRoute) {
        composable<ProfileGraph.MainProfileRoute> {
            MainProfileRoute()
        }

        composable<ProfileGraph.ValueTalkProfileRoute> {
            ValueTalkRoute()
        }

        composable<ProfileGraph.ValuePickProfileRoute> {
            ValuePickRoute()
        }

        composable<ProfileGraph.BasicProfileRoute> {
            BasicProfileRoute()
        }

        composable<ProfileGraph.RegisterProfileRoute> {
            RegisterProfileRoute()
        }
    }
}
