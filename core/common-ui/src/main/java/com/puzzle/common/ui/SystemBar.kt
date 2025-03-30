package com.puzzle.common.ui

import android.app.Activity
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SystemBarController {
    private val _statusBarColor = MutableStateFlow(Color.Transparent)
    val statusBarColor: StateFlow<Color> = _statusBarColor.asStateFlow()

    private val _navigationBarColor = MutableStateFlow(Color.Transparent)
    val navigationBarColor: StateFlow<Color> = _navigationBarColor

    fun setStatusBarColor(color: Color) {
        _statusBarColor.value = color
    }

    fun setNavigationBarColor(color: Color) {
        _navigationBarColor.value = color
    }
}

val LocalSystemBarController = compositionLocalOf {
    SystemBarController()
}

@Composable
fun StatusBarColor(color: Color) {
    val view = LocalView.current
    val useDarkIcons = color.luminance() > 0.5f || color == Color.Transparent
    val activity = LocalActivity.current as ComponentActivity

    LaunchedEffect(color) {
        if (!view.isInEditMode) {
            val window = (view.context as Activity).window

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                val style = if (useDarkIcons) {
                    SystemBarStyle.light(
                        scrim = color.toArgb(),
                        darkScrim = Color.Black.toArgb()
                    )
                } else {
                    SystemBarStyle.dark(scrim = color.toArgb())
                }

                activity.enableEdgeToEdge(statusBarStyle = style)
            } else {
                window.statusBarColor = color.toArgb()
            }


            delay(200L)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                useDarkIcons
        }
    }
}

@Composable
fun NavigationBarColor(color: Color) {
    val view = LocalView.current
    val useDarkIcons = color.luminance() > 0.5f || color == Color.Transparent
    val activity = LocalActivity.current as ComponentActivity

    LaunchedEffect(color) {
        if (!view.isInEditMode) {
            val window = (view.context as Activity).window

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                val style = if (useDarkIcons) {
                    SystemBarStyle.light(
                        scrim = color.toArgb(),
                        darkScrim = Color.Black.toArgb()
                    )
                } else {
                    SystemBarStyle.dark(scrim = color.toArgb())
                }

                activity.enableEdgeToEdge(navigationBarStyle = style)
            } else {
                window.navigationBarColor = color.toArgb()
            }

            view.post {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = useDarkIcons
            }
        }
    }
}
