package com.puzzle.store

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puzzle.store.contract.StoreState

@Composable
internal fun StoreRoute(viewModel: StoreViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    StoreScreen(state)
}

@Composable
private fun StoreScreen(state: StoreState) {

}
