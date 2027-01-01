package com.example.ui.glass

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

/**
 * Creamy, continuous liquid spring physics inspired by iOS fluidity.
 * Tuned with high damping ratios (0.84..0.94) so motion glides seamlessly with zero harsh snaps.
 */
object ElecMotion {
    // Silky responsive touch response
    val iOSSnappy = spring<Float>(
        dampingRatio = 0.88f,
        stiffness = 480f,
    )

    // Smooth balanced settle for panels & overlays
    val iOSBalanced = spring<Float>(
        dampingRatio = 0.90f,
        stiffness = 300f,
    )

    // Gentle liquid bloom bounce (subtle, never jittery)
    val iOSBouncy = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = 320f,
    )

    val iOSBouncyDp = spring<Dp>(
        dampingRatio = 0.80f,
        stiffness = 310f,
    )

    // Ultra-creamy continuous liquid motion for screen recession & volume fill
    val iOSFluid = spring<Float>(
        dampingRatio = 0.94f,
        stiffness = 220f,
    )

    val iOSOffsetSpring = spring<IntOffset>(
        dampingRatio = 0.90f,
        stiffness = 310f,
    )

    val iOSMicroSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 860f,
    )

    fun rubberBand(distance: Float, limit: Float = 240f, coefficient: Float = 0.55f): Float {
        if (distance == 0f) return 0f
        val absD = kotlin.math.abs(distance)
        val sign = if (distance >= 0f) 1f else -1f
        return sign * (1f - (1f / ((absD * coefficient / limit) + 1f))) * limit
    }
}

fun Modifier.iosPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.90f,
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = if (isPressed) ElecMotion.iOSSnappy else ElecMotion.iOSBouncy,
        label = "ios_press_scale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
