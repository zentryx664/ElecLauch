package com.example.ui.glass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Ultra-lightweight, lifecycle-gated gravity sensor returning a State<Offset> light direction.
 * Callers pass the State object directly into draw lambdas — NEVER delegating with `by` at root —
 * so specular highlights shift smoothly at zero recomposition cost and zero background work.
 */
@Composable
fun rememberGlassLightDirection(enabled: Boolean): State<Offset> {
    val defaultDir = remember { Offset(-0.55f, -0.83f) }
    val lightState = remember { mutableStateOf(defaultDir) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(enabled, lifecycleOwner) {
        if (!enabled) {
            lightState.value = defaultDir
            return@DisposableEffect onDispose { }
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || sensor == null) {
            lightState.value = defaultDir
            return@DisposableEffect onDispose { }
        }

        var smoothX = defaultDir.x
        var smoothY = defaultDir.y
        var lastEmitX = defaultDir.x
        var lastEmitY = defaultDir.y

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                    ?: Surface.ROTATION_0
                val rawX: Float
                val rawY: Float
                when (rotation) {
                    Surface.ROTATION_90 -> {
                        rawX = -event.values[1]
                        rawY = event.values[0]
                    }
                    Surface.ROTATION_180 -> {
                        rawX = -event.values[0]
                        rawY = -event.values[1]
                    }
                    Surface.ROTATION_270 -> {
                        rawX = event.values[1]
                        rawY = -event.values[0]
                    }
                    else -> {
                        rawX = event.values[0]
                        rawY = event.values[1]
                    }
                }
                val tx = (-rawX / 9.81f).coerceIn(-0.9f, 0.9f) * 0.65f - 0.35f
                val ty = (-rawY / 9.81f).coerceIn(-0.9f, 0.9f) * 0.45f - 0.55f
                val len = sqrt(tx * tx + ty * ty).coerceAtLeast(0.001f)
                val alpha = 0.16f
                smoothX += (tx / len - smoothX) * alpha
                smoothY += (ty / len - smoothY) * alpha
                // Throttle insignificant jitter to keep CPU idle
                if (abs(smoothX - lastEmitX) > 0.018f || abs(smoothY - lastEmitY) > 0.018f) {
                    lastEmitX = smoothX
                    lastEmitY = smoothY
                    lightState.value = Offset(smoothX, smoothY)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        var registered = false
        fun register() {
            if (!registered) {
                sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                registered = true
            }
        }

        fun unregister() {
            if (registered) {
                sensorManager.unregisterListener(listener)
                registered = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> unregister()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            register()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
        }
    }

    return lightState
}
