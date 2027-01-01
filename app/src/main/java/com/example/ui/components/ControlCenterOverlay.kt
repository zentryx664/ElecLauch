package com.example.ui.components

import android.app.Activity
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.LauncherSettings
import com.example.data.VolumeState
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PrismViolet
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Minimal iOS-style Liquid Glass Quick Control Center.
 * Zero unnecessary text labels — pure tactile icons, dynamic glass refraction,
 * real AudioManager volume capsule, real window brightness capsule, and drag-to-dismiss physics.
 */
@Composable
fun ControlCenterOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    volumeState: VolumeState,
    isLightWallpaper: Boolean,
    onSetStreamVolume: (Int, Float) -> Unit,
    onToggleMute: () -> Unit,
    onToggleGlass: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenSearch: () -> Unit,
    onClose: () -> Unit,
) {
    if (visible) {
        BackHandler { onClose() }
    }

    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }

    var brightness by remember {
        val current = activity?.window?.attributes?.screenBrightness ?: -1f
        mutableFloatStateOf(if (current in 0f..1f) current else 0.72f)
    }

    val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = ElecMotion.iOSSnappy) +
            slideInVertically(animationSpec = ElecMotion.iOSOffsetSpring) { -it / 4 },
        exit = fadeOut(animationSpec = ElecMotion.iOSSnappy) +
            slideOutVertically(animationSpec = ElecMotion.iOSOffsetSpring) { -it / 4 },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable(onClick = onClose)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .liquidGlassSurface(
                        cornerRadius = 36.dp,
                        refractionMultiplier = 1.35f,
                        blurMixOverride = 0.72f,
                        strokeAlpha = 0.56f,
                    )
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, drag ->
                                scope.launch {
                                    val target = (dragOffsetY.value + drag).coerceAtMost(60f)
                                    dragOffsetY.snapTo(target)
                                }
                            },
                            onDragEnd = {
                                if (dragOffsetY.value < -90f) {
                                    onClose()
                                }
                                scope.launch {
                                    dragOffsetY.animateTo(0f, ElecMotion.iOSBalanced)
                                }
                            },
                            onDragCancel = {
                                scope.launch { dragOffsetY.animateTo(0f, ElecMotion.iOSBalanced) }
                            },
                        )
                    }
                    .clickable(enabled = false) {}
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Row 1: 4 Iconic Circular Glass Quick Toggles + 2 Vertical Sliders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 2x2 Quick Glass Grid
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ControlTile(
                                icon = ElecIcons.AutoAwesome,
                                active = settings.liquidGlassEnabled,
                                accent = ElectricCyan,
                                ink = ink,
                                contentDesc = "Toggle Liquid Glass",
                                onClick = onToggleGlass,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cc_toggle_glass"),
                            )
                            ControlTile(
                                icon = if (volumeState.mediaMuted) ElecIcons.VolumeOff
                                else ElecIcons.VolumeUp,
                                active = !volumeState.mediaMuted,
                                accent = PrismViolet,
                                ink = ink,
                                contentDesc = "Toggle Mute",
                                onClick = onToggleMute,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ControlTile(
                                icon = ElecIcons.Vibration,
                                active = settings.hapticsEnabled,
                                accent = Color(0xFF34D399),
                                ink = ink,
                                contentDesc = "Toggle Haptics",
                                onClick = onToggleHaptics,
                                modifier = Modifier.weight(1f),
                            )
                            ControlTile(
                                icon = Icons.Rounded.Search,
                                active = false,
                                accent = ElectricCyan,
                                ink = ink,
                                contentDesc = "Spotlight Search",
                                onClick = {
                                    onClose()
                                    onOpenSearch()
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Dual Vertical Glass Sliders (Brightness & Volume)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        VerticalGlassCapsuleSlider(
                            value = brightness,
                            icon = ElecIcons.BrightnessHigh,
                            ink = ink,
                            isLight = isLightWallpaper,
                            onChange = { next ->
                                brightness = next
                                activity?.window?.let { win ->
                                    val lp = win.attributes
                                    lp.screenBrightness = next.coerceIn(0.05f, 1f)
                                    win.attributes = lp
                                }
                            },
                        )
                        VerticalGlassCapsuleSlider(
                            value = if (volumeState.mediaMuted) 0f else volumeState.media,
                            icon = if (volumeState.mediaMuted || volumeState.media < 0.02f)
                                ElecIcons.VolumeOff
                            else ElecIcons.VolumeUp,
                            ink = ink,
                            isLight = isLightWallpaper,
                            onChange = { onSetStreamVolume(AudioManager.STREAM_MUSIC, it) },
                        )
                    }
                }

                // Studio shortcut capsule button (icon only + compact spacing)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            if (isLightWallpaper) Color(0x220F172A) else Color(0x26FFFFFF)
                        )
                        .clickable {
                            onClose()
                            onOpenStudio()
                        }
                        .testTag("cc_open_studio"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ElecIcons.Tune,
                        contentDescription = "Open Studio",
                        tint = ink,
                        modifier = Modifier.size(22.dp),
                    )
                }

                // Minimal pull-up handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(ink.copy(alpha = 0.28f)),
                )
            }
        }
    }
}

@Composable
private fun ControlTile(
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    ink: Color,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(68.dp)
            .clip(CircleShape)
            .background(
                if (active) accent.copy(alpha = 0.86f)
                else Color.White.copy(alpha = 0.16f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (active) Color(0xFF060B16) else ink,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun VerticalGlassCapsuleSlider(
    value: Float,
    icon: ImageVector,
    ink: Color,
    isLight: Boolean,
    onChange: (Float) -> Unit,
) {
    var heightPx by remember { mutableFloatStateOf(1f) }
    val smooth by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = ElecMotion.iOSSnappy,
        label = "cc_slider",
    )

    Box(
        modifier = Modifier
            .width(62.dp)
            .height(148.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(if (isLight) Color(0x260F172A) else Color(0x2AFFFFFF))
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onChange((1f - offset.y / heightPx).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    onChange((1f - change.position.y / heightPx).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(smooth)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            Color(0xFFE0F2FE).copy(alpha = 0.88f),
                        )
                    )
                ),
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (smooth > 0.22f) Color(0xFF0A1020) else ink,
            modifier = Modifier
                .padding(bottom = 14.dp)
                .size(22.dp),
        )
    }
}
