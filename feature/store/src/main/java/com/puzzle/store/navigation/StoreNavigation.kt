package com.puzzle.store.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.puzzle.navigation.StoreRoute
import com.puzzle.store.StoreRoute

fun NavGraphBuilder.storeNavigation() {
    composable<StoreRoute> {
        StoreRoute()
    }
}
