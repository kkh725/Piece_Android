package com.puzzle.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.puzzle.auth.graph.login.LoginRoute
import com.puzzle.auth.graph.signup.SignUpRoute
import com.puzzle.auth.graph.verification.VerificationRoute
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.navigation.AuthGraph

fun NavGraphBuilder.authNavGraph() {
    navigation<AuthGraphBaseRoute>(startDestination = AuthGraph.LoginRoute) {
        composable<AuthGraph.LoginRoute> {
            LoginRoute()
        }

        composable<AuthGraph.SignUpRoute> {
            SignUpRoute()
        }

        composable<AuthGraph.VerificationRoute> {
            VerificationRoute()
        }
    }
}
