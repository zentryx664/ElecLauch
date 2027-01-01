package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.LocalLiquidGlassState
import com.example.ui.theme.ClockCondensedFontFamily
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Authentic iOS 26 stretched Liquid Glass clock:
 * - Tall condensed SF Pro-inspired numerals (`Barlow Condensed`)
 * - Translucent optical glass gradient fill reacting to tilt light direction
 * - Drag downward/upward directly on the clock handle to stretch its height live (1.0x .. 2.05x)
 */
@Composable
fun StretchedGlassClock(
    stretchFactor: Float,
    isLightWallpaper: Boolean,
    hapticsEnabled: Boolean,
    isResumed: Boolean = true,
    onStretchCommit: (Float) -> Unit,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glassState = LocalLiquidGlassState.current
    val haptic = LocalHapticFeedback.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val is24h = remember(context) { android.text.format.DateFormat.is24HourFormat(context) }

    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(isResumed) {
        if (!isResumed) return@LaunchedEffect
        while (true) {
            now = Date()
            val msToNext = (10_000L - (System.currentTimeMillis() % 10_000L)).coerceAtLeast(500L)
            delay(msToNext)
        }
    }

    var localStretch by remember(stretchFactor) { mutableFloatStateOf(stretchFactor) }
    var isDragging by remember { mutableStateOf(false) }

    val animatedStretch by animateFloatAsState(
        targetValue = localStretch,
        animationSpec = if (isDragging) ElecMotion.iOSMicroSpring else ElecMotion.iOSBouncy,
        label = "clock_stretch",
    )

    val timePattern = if (is24h) "HH:mm" else "h:mm"
    val timeFormat = remember(timePattern) { SimpleDateFormat(timePattern, Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }
    val dateColor = if (isLightWallpaper) Color(0xCC0F172A) else Color(0xE0F1F5F9)

    // Translucent glass numeral gradient
    val glassTextBrush = remember(glassState.enabled, isLightWallpaper) {
        if (glassState.enabled) {
            if (isLightWallpaper) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xD80B132B),
                        Color(0x88334155),
                        Color(0xC00A84FF),
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xF5FFFFFF),
                        Color(0x9CE0F2FE),
                        Color(0x7093C5FD),
                    )
                )
            }
        } else {
            val solid = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)
            Brush.verticalGradient(listOf(solid, solid))
        }
    }

    val clockShadow = Shadow(
        color = if (isLightWallpaper) Color.White.copy(alpha = 0.55f)
        else Color.Black.copy(alpha = 0.35f),
        blurRadius = 18f,
    )

    val handleAlpha by animateFloatAsState(
        targetValue = if (isDragging) 0.85f else 0.28f,
        animationSpec = ElecMotion.iOSSnappy,
        label = "handle_alpha",
    )

    val dynamicTopHeight = (88f * (animatedStretch * 0.86f).coerceIn(0.95f, 1.55f)).dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stretched_glass_clock")
            .clickable(onClick = onTap)
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = dateFormat.format(now),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                letterSpacing = 0.3.sp,
                color = dateColor,
                shadow = if (!isLightWallpaper) {
                    Shadow(color = Color.Black.copy(alpha = 0.45f), blurRadius = 8f)
                } else null,
            ),
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier
                .height(dynamicTopHeight)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            isDragging = true
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            localStretch = (localStretch + dragAmount / 240f).coerceIn(1.0f, 1.95f)
                        },
                        onDragEnd = {
                            isDragging = false
                            onStretchCommit(localStretch)
                        },
                        onDragCancel = {
                            isDragging = false
                            onStretchCommit(localStretch)
                        },
                    )
                },
            contentAlignment = Alignment.TopCenter,
        ) {
            Text(
                text = timeFormat.format(now),
                style = TextStyle(
                    fontFamily = ClockCondensedFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 96.sp,
                    lineHeight = 96.sp,
                    letterSpacing = (-1.5).sp,
                    brush = glassTextBrush,
                    shadow = clockShadow,
                ),
                modifier = Modifier.graphicsLayer {
                    scaleY = animatedStretch.coerceIn(1.0f, 1.95f)
                    scaleX = 1.0f - ((animatedStretch - 1f) * 0.04f).coerceIn(0f, 0.08f)
                    transformOrigin = TransformOrigin(0.5f, 0.0f)
                    alpha = if (glassState.enabled) 0.90f else 1.0f
                },
            )
        }

        // Subtle draggable stretch handle (mirrors iOS 26 clock resize bar)
        Box(
            modifier = Modifier
                .width(if (isDragging) 48.dp else 30.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(
                    (if (isLightWallpaper) Color(0xFF0F172A) else Color.White)
                        .copy(alpha = handleAlpha)
                ),
        )
    }
}
