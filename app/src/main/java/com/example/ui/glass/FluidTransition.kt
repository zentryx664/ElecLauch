package com.example.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Interruption-capable creamy liquid app open/close transition controller.
 * Preserves position & velocity across rapid re-taps or back gestures.
 */
@Stable
class FluidAppTransitionState(private val scope: CoroutineScope) {
    val progress = Animatable(0f)

    var originRect by mutableStateOf(Rect.Zero)
        private set
    var isAnimatingExternal by mutableStateOf(false)
        private set
    var transitionTint by mutableStateOf(Color(0xFF0A84FF))
        private set

    // Creamy continuous liquid zoom curves
    private val openSpring = spring<Float>(
        dampingRatio = 0.90f,
        stiffness = 280f,
    )
    private val closeSpring = spring<Float>(
        dampingRatio = 0.92f,
        stiffness = 340f,
    )

    fun launchInternal(origin: Rect, tint: Color = Color(0xFF0A84FF)) {
        originRect = origin
        transitionTint = tint
        isAnimatingExternal = false
        scope.launch {
            progress.animateTo(1f, animationSpec = openSpring)
        }
    }

    fun closeInternal(onSettled: () -> Unit = {}) {
        scope.launch {
            progress.animateTo(0f, animationSpec = closeSpring)
            onSettled()
        }
    }

    fun playExternalLaunch(origin: Rect, onLaunchTrigger: () -> Unit) {
        originRect = origin
        isAnimatingExternal = true
        scope.launch {
            progress.animateTo(0.82f, animationSpec = spring(dampingRatio = 0.94f, stiffness = 560f))
            onLaunchTrigger()
        }
    }

    /**
     * Snaps cleanly back to Home on resume so returning from another app feels instant.
     */
    fun settleOnResume() {
        if (progress.value > 0.01f && isAnimatingExternal) {
            isAnimatingExternal = false
            scope.launch {
                progress.animateTo(0f, animationSpec = spring(dampingRatio = 0.94f, stiffness = 520f))
            }
        }
    }

    fun snapOrSettle(target: Float, velocity: Float = 0f, onComplete: () -> Unit = {}) {
        scope.launch {
            progress.animateTo(
                targetValue = target.coerceIn(0f, 1f),
                initialVelocity = velocity,
                animationSpec = if (target > 0.5f) openSpring else closeSpring,
            )
            onComplete()
        }
    }
}
