package com.example.ui.components

import android.media.AudioManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LauncherSettings
import com.example.data.VolumePosition
import com.example.data.VolumeState
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.liquidGlassSurface
import kotlin.math.roundToInt

/**
 * Streamlined Volume HUD: exclusively the White Liquid Pill + Liquid Glass style.
 * Crisp pure white fill inside refractive translucent glass — zero neon color accents.
 */
@Composable
fun VolumeHudOverlay(
    visible: Boolean,
    expanded: Boolean,
    volumeState: VolumeState,
    settings: LauncherSettings,
    isLightWallpaper: Boolean,
    onSetStreamVolume: (Int, Float) -> Unit,
    onToggleMute: () -> Unit,
    onToggleExpanded: () -> Unit,
    onDismiss: () -> Unit,
) {
    val position = settings.volumePosition
    val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color.White

    val alignment = when {
        expanded -> Alignment.Center
        position == VolumePosition.LEFT -> Alignment.CenterStart
        else -> Alignment.CenterEnd
    }

    val enterAnim = when {
        expanded -> fadeIn() + scaleIn(initialScale = 0.90f, animationSpec = ElecMotion.iOSBouncy)
        position == VolumePosition.LEFT ->
            slideInHorizontally(animationSpec = ElecMotion.iOSOffsetSpring) { -it } + fadeIn()
        else ->
            slideInHorizontally(animationSpec = ElecMotion.iOSOffsetSpring) { it } + fadeIn()
    }

    val exitAnim = when {
        expanded -> fadeOut() + scaleOut(targetScale = 0.92f)
        position == VolumePosition.LEFT ->
            slideOutHorizontally(animationSpec = ElecMotion.iOSOffsetSpring) { -it } + fadeOut()
        else ->
            slideOutHorizontally(animationSpec = ElecMotion.iOSOffsetSpring) { it } + fadeOut()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = alignment,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = enterAnim,
            exit = exitAnim,
        ) {
            if (expanded) {
                WhiteGlassVolumeMixer(
                    volumeState = volumeState,
                    ink = ink,
                    isLight = isLightWallpaper,
                    onSetStream = onSetStreamVolume,
                    onToggleMute = onToggleMute,
                    onClose = onDismiss,
                )
            } else {
                WhiteLiquidPillVolumeBar(
                    volumeState = volumeState,
                    ink = ink,
                    isLight = isLightWallpaper,
                    onVolumeChange = { onSetStreamVolume(AudioManager.STREAM_MUSIC, it) },
                    onToggleMute = onToggleMute,
                    onExpand = onToggleExpanded,
                )
            }
        }
    }
}

@Composable
private fun WhiteLiquidPillVolumeBar(
    volumeState: VolumeState,
    ink: Color,
    isLight: Boolean,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onExpand: () -> Unit,
) {
    var isDragging by remember { mutableStateOf(false) }
    var trackHeightPx by remember { mutableFloatStateOf(1f) }
    val displayLevel = if (volumeState.mediaMuted) 0f else volumeState.media
    val smoothLevel by animateFloatAsState(
        targetValue = displayLevel,
        animationSpec = ElecMotion.iOSFluid,
        label = "pill_volume",
    )
    val capsuleWidth by animateDpAsState(
        targetValue = if (isDragging) 64.dp else 54.dp,
        animationSpec = ElecMotion.iOSBouncyDp,
        label = "pill_width",
    )
    val pct = (smoothLevel * 100).roundToInt()

    Column(
        modifier = Modifier
            .testTag("volume_hud_liquid_pill")
            .width(capsuleWidth)
            .liquidGlassSurface(
                cornerRadius = 32.dp,
                tintOverride = if (isLight) Color(0xFFFFFFFF) else Color(0xFF1A1D24),
                tintAlphaOverride = if (isLight) 0.34f else 0.38f,
                refractionMultiplier = 1.40f,
                blurMixOverride = 0.74f,
                strokeAlpha = 0.62f,
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "$pct",
            style = MaterialTheme.typography.labelSmall.copy(
                color = ink,
                fontWeight = FontWeight.SemiBold,
            ),
        )

        // Pure White Liquid level track inside translucent glass
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(176.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (isLight) Color(0x200F172A) else Color(0x2CFFFFFF))
                .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = 1f - (offset.y / trackHeightPx)
                        onVolumeChange(frac.coerceIn(0f, 1f))
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val frac = 1f - (change.position.y / trackHeightPx)
                            onVolumeChange(frac.coerceIn(0f, 1f))
                        },
                    )
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(smoothLevel.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.96f)),
            )
            Icon(
                imageVector = when {
                    volumeState.mediaMuted || smoothLevel <= 0.01f -> ElecIcons.VolumeOff
                    smoothLevel < 0.45f -> ElecIcons.VolumeMute
                    else -> ElecIcons.VolumeUp
                },
                contentDescription = "Toggle mute",
                tint = if (smoothLevel > 0.20f) Color(0xFF141820) else ink,
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .size(20.dp)
                    .clickable(onClick = onToggleMute),
            )
        }

        IconButton(
            onClick = onExpand,
            modifier = Modifier.testTag("volume_expand_button"),
        ) {
            Icon(
                imageVector = ElecIcons.MoreHoriz,
                contentDescription = "Open full volume mixer",
                tint = ink.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun WhiteGlassVolumeMixer(
    volumeState: VolumeState,
    ink: Color,
    isLight: Boolean,
    onSetStream: (Int, Float) -> Unit,
    onToggleMute: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .testTag("volume_hud_studio_deck")
            .fillMaxWidth()
            .widthIn(max = 380.dp)
            .liquidGlassSurface(
                cornerRadius = 30.dp,
                tintOverride = if (isLight) Color(0xFFFFFFFF) else Color(0xFF181B22),
                tintAlphaOverride = if (isLight) 0.56f else 0.52f,
                blurMixOverride = 0.92f,
                refractionMultiplier = 1.25f,
                strokeAlpha = 0.58f,
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Volume",
                style = MaterialTheme.typography.titleLarge.copy(color = ink),
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = ink,
                )
            }
        }

        WhiteGlassChannelSlider(
            label = "Media",
            value = if (volumeState.mediaMuted) 0f else volumeState.media,
            icon = if (volumeState.mediaMuted) ElecIcons.VolumeOff
            else ElecIcons.VolumeUp,
            ink = ink,
            isLight = isLight,
            onIconClick = onToggleMute,
            onChange = { onSetStream(AudioManager.STREAM_MUSIC, it) },
        )
        WhiteGlassChannelSlider(
            label = "Ringtone",
            value = volumeState.ring,
            icon = ElecIcons.PhoneInTalk,
            ink = ink,
            isLight = isLight,
            onIconClick = null,
            onChange = { onSetStream(AudioManager.STREAM_RING, it) },
        )
        WhiteGlassChannelSlider(
            label = "Alerts",
            value = volumeState.notification,
            icon = Icons.Rounded.Notifications,
            ink = ink,
            isLight = isLight,
            onIconClick = null,
            onChange = { onSetStream(AudioManager.STREAM_NOTIFICATION, it) },
        )
        WhiteGlassChannelSlider(
            label = "Alarm",
            value = volumeState.alarm,
            icon = ElecIcons.Alarm,
            ink = ink,
            isLight = isLight,
            onIconClick = null,
            onChange = { onSetStream(AudioManager.STREAM_ALARM, it) },
        )
    }
}

@Composable
private fun WhiteGlassChannelSlider(
    label: String,
    value: Float,
    icon: ImageVector,
    ink: Color,
    isLight: Boolean,
    onIconClick: (() -> Unit)?,
    onChange: (Float) -> Unit,
) {
    var trackWidth by remember { mutableFloatStateOf(1f) }
    val smooth by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = ElecMotion.iOSSnappy,
        label = "channel_$label",
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(color = ink),
            )
            Text(
                text = "${(smooth * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(color = ink.copy(alpha = 0.80f)),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (isLight) Color(0x1F0F172A) else Color(0x28FFFFFF))
                .onSizeChanged { trackWidth = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { off -> onChange((off.x / trackWidth).coerceIn(0f, 1f)) }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onChange((change.position.x / trackWidth).coerceIn(0f, 1f))
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(smooth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.94f)),
            )
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(32.dp)
                    .then(
                        if (onIconClick != null) Modifier.clickable(onClick = onIconClick)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (smooth > 0.16f) Color(0xFF141820) else ink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
