package com.puzzle.presentation.debug

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.puzzle.common.ui.isRelease
import com.puzzle.designsystem.foundation.PieceTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.sqrt

@Composable
fun DebugDrawer(content: @Composable () -> Unit) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    ShakeDetectorEffect(onShake = { scope.launch { drawerState.open() } })

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = PieceTheme.colors.white,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .padding(vertical = 12.dp)
            ) {
                DebugDrawerItem(
                    title = "전송된 로그 보기",
                    drawerState = drawerState,
                    scope = scope,
                    onClick = {},
                )
            }
        },
        content = content
    )
}

@Composable
private fun DebugDrawerItem(
    title: String,
    drawerState: DrawerState,
    scope: CoroutineScope,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = { Text(title) },
        selected = false,
        onClick = {
            onClick()
            scope.launch { drawerState.close() }
        },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
    )
}

@Composable
private fun ShakeDetectorEffect(
    onShake: () -> Unit,
    thresholdG: Float = 2.5f,
) {
    if (!isRelease()) return

    val context = LocalContext.current
    val onShakeState by rememberUpdatedState(onShake)
    var lastShakeTime by remember { mutableLongStateOf(0L) }

    val listener = remember {
        object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                val g = sqrt(ax * ax + ay * ay + az * az) / SensorManager.GRAVITY_EARTH

                if (g > thresholdG) {
                    val now = System.currentTimeMillis()
                    if (now - lastShakeTime > 1000L) {
                        lastShakeTime = now
                        onShakeState()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
    }

    val sensorManager =
        remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accel = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    LifecycleResumeEffect(Unit) {
        accel?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }

        onPauseOrDispose {
            sensorManager.unregisterListener(listener)
        }
    }
}
