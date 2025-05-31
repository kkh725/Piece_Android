package com.puzzle.common.ui

enum class SnackBarType {
    TextOnly,
    Info,
    Matching;

    companion object {
        fun create(value: String): SnackBarType = entries.find { it.name == value } ?: TextOnly
    }
}

