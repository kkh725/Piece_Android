package com.puzzle.common.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@Composable
fun <T> rememberPrevious(value: T): T? {
    val previous = remember { mutableStateOf<T?>(null) }

    SideEffect {
        previous.value = value
    }

    return previous.value
}