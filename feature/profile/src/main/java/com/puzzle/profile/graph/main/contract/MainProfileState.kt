package com.puzzle.profile.graph.main.contract

import com.puzzle.common.base.UiState

data class MainProfileState(
    val selfDescription: String = "",
    val nickName: String = "",
    val age: Int = 0,
    val birthYear: String = "",
    val height: Int = 0,
    val weight: Int = 0,
    val location: String = "",
    val job: String = "",
    val smokingStatus: String = "",
    val imageUrl: String = "",
) : UiState
