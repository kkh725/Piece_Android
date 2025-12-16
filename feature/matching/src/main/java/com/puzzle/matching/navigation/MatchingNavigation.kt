package com.puzzle.matching.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.puzzle.matching.graph.block.BlockRoute
import com.puzzle.matching.graph.contact.ContactRoute
import com.puzzle.matching.graph.detail.MatchingDetailRoute
import com.puzzle.matching.graph.main.MatchingRoute
import com.puzzle.matching.graph.preview.ProfilePreviewRoute
import com.puzzle.matching.graph.report.ReportRoute
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.MatchingGraphBaseRoute

fun NavGraphBuilder.matchingNavGraph() {
    navigation<MatchingGraphBaseRoute>(
        startDestination = MatchingGraph.MatchingRoute,
    ) {
        composable<MatchingGraph.MatchingRoute> {
            MatchingRoute()
        }

        composable<MatchingGraph.MatchingDetailRoute> {
            MatchingDetailRoute()
        }

        composable<MatchingGraph.ReportRoute> {
            ReportRoute()
        }

        composable<MatchingGraph.BlockRoute> {
            BlockRoute()
        }

        composable<MatchingGraph.ContactRoute> {
            ContactRoute()
        }

        composable<MatchingGraph.ProfilePreviewRoute> {
            ProfilePreviewRoute()
        }
    }
}
