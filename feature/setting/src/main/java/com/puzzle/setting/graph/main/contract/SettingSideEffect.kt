package com.puzzle.setting.graph.main.contract

sealed class SettingSideEffect {
    data object OpenOssLicense : SettingSideEffect()
}