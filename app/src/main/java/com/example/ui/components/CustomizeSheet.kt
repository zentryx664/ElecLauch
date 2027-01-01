package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IconPackStyle
import com.example.data.IconToneMode
import com.example.data.LauncherSettings
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.DisplayFontFamily

/**
 * Exact iOS 26 bottom "Customize" Liquid Glass sheet opened directly by holding any app icon.
 * Matches the reference screenshot:
 * - Header: Dim/Brightness icon (left) · "Customize" (center) · Small/Large icons icon (right)
 * - 4 live preview tiles: Default · Dark · Clear · Tinted
 * - Hue tint slider (when Tinted is active)
 * - Bottom segmented glass pill: Light · Dark · Auto
 */
@Composable
fun CustomizeBottomSheet(
    visible: Boolean,
    settings: LauncherSettings,
    tintColor: Color,
    isLightWallpaper: Boolean,
    onToggleDim: () -> Unit,
    onToggleLargeIcons: () -> Unit,
    onSelectStyle: (IconPackStyle) -> Unit,
    onSelectTone: (IconToneMode) -> Unit,
    onChangeTintHue: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    if (visible) {
        BackHandler { onDismiss() }
    }

    val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color.White

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = ElecMotion.iOSSnappy) +
            slideInVertically(animationSpec = ElecMotion.iOSOffsetSpring) { it },
        exit = fadeOut(animationSpec = ElecMotion.iOSSnappy) +
            slideOutVertically(animationSpec = ElecMotion.iOSOffsetSpring) { it },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onDismiss)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .testTag("customize_bottom_sheet")
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .liquidGlassSurface(
                        cornerRadius = 38.dp,
                        tintOverride = if (isLightWallpaper) Color(0xFFEAE3DA) else Color(0xFF282524),
                        tintAlphaOverride = if (isLightWallpaper) 0.44f else 0.46f,
                        blurMixOverride = 0.88f,
                        refractionMultiplier = 1.25f,
                        strokeAlpha = 0.56f,
                    )
                    .clickable(enabled = false) {}
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header: Dim toggle (left) · Customize · Large/Small toggle (right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onToggleDim,
                        modifier = Modifier.testTag("customize_dim_button"),
                    ) {
                        Icon(
                            imageVector = ElecIcons.Contrast,
                            contentDescription = "Dim wallpaper",
                            tint = if (settings.dimWallpaper) Color(0xFFFFD60A) else ink,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Text(
                        text = "Customize",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = DisplayFontFamily,
                            color = ink,
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp,
                        ),
                    )

                    IconButton(
                        onClick = onToggleLargeIcons,
                        modifier = Modifier.testTag("customize_large_icons_button"),
                    ) {
                        Icon(
                            imageVector = if (settings.largeIcons) ElecIcons.ViewAgenda
                            else ElecIcons.GridView,
                            contentDescription = "Toggle large icons",
                            tint = if (settings.largeIcons) Color(0xFF64D2FF) else ink,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4 Preview Tiles: Default · Dark · Clear · Tinted
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    val ordered = listOf(
                        IconPackStyle.SYSTEM,
                        IconPackStyle.FROSTED_DARK,
                        IconPackStyle.LIQUID_GLASS,
                        IconPackStyle.ELECTRIC_TINT,
                    )
                    ordered.forEach { style ->
                        val active = settings.iconPackStyle == style && settings.externalIconPackPackage == null
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectStyle(style) }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("customize_style_${style.id}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .border(
                                        width = if (active) 2.dp else 0.dp,
                                        color = if (active) ink.copy(alpha = 0.85f) else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .padding(2.dp),
                            ) {
                                CustomizeStylePreviewTile(
                                    style = style,
                                    tintColor = tintColor,
                                )
                            }
                            Spacer(modifier = Modifier.height(7.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (active) ink.copy(alpha = 0.24f) else Color.Transparent
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = DisplayFontFamily,
                                        color = if (active) ink else ink.copy(alpha = 0.72f),
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 12.sp,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Hue color tint slider when Tinted mode is active
                AnimatedVisibility(visible = settings.iconPackStyle == IconPackStyle.ELECTRIC_TINT) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, start = 8.dp, end = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.hsv(0f, 0.78f, 0.95f),
                                            Color.hsv(60f, 0.78f, 0.95f),
                                            Color.hsv(120f, 0.78f, 0.95f),
                                            Color.hsv(180f, 0.78f, 0.95f),
                                            Color.hsv(240f, 0.78f, 0.95f),
                                            Color.hsv(300f, 0.78f, 0.95f),
                                            Color.hsv(360f, 0.78f, 0.95f),
                                        )
                                    )
                                ),
                        )
                        Slider(
                            value = (settings.tintHue / 360f).coerceIn(0f, 1f),
                            onValueChange = { onChangeTintHue(it * 360f) },
                            colors = SliderDefaults.colors(
                                thumbColor = tintColor,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent,
                            ),
                            modifier = Modifier.height(26.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Segmented Glass Pill: Light · Dark · Auto
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ink.copy(alpha = 0.12f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconToneMode.entries.forEach { tone ->
                        val active = settings.iconToneMode == tone
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .width(74.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) ink.copy(alpha = 0.24f) else Color.Transparent
                                )
                                .clickable { onSelectTone(tone) }
                                .testTag("customize_tone_${tone.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tone.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = DisplayFontFamily,
                                    color = if (active) ink else ink.copy(alpha = 0.68f),
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 12.5.sp,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
