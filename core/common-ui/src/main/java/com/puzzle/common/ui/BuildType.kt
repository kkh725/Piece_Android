package com.puzzle.common.ui

private const val RELEASE = "release"
fun isRelease() = BuildConfig.BUILD_TYPE == RELEASE
