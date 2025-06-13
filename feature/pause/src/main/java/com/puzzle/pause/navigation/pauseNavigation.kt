package com.puzzle.pause.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.puzzle.navigation.PauseRoute
import com.puzzle.pause.PauseRoute

fun NavGraphBuilder.pauseNavigation() {
    composable<PauseRoute> {
        PauseRoute()
    }
}
