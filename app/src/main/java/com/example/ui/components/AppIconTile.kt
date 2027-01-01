package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IconLoopAnimation
import com.example.data.IconMaskShape
import com.example.data.IconPackStyle
import com.example.data.IconToneMode
import com.example.data.IconTouchEffect
import com.example.data.InstalledAppInfo
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.LocalLiquidGlassState
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.DisplayFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

fun iconCornerRadiusFor(mask: IconMaskShape, size: Dp): Dp = when (mask) {
    IconMaskShape.SQUIRCLE -> size * 0.25f
    IconMaskShape.CIRCLE -> size * 0.50f
    IconMaskShape.ROUNDED -> size * 0.18f
    IconMaskShape.TEARDROP -> size * 0.36f
}

fun iconShapeFor(mask: IconMaskShape, size: Dp): Shape = when (mask) {
    IconMaskShape.SQUIRCLE -> RoundedCornerShape(size * 0.25f)
    IconMaskShape.CIRCLE -> CircleShape
    IconMaskShape.ROUNDED -> RoundedCornerShape(size * 0.18f)
    IconMaskShape.TEARDROP -> RoundedCornerShape(
        topStart = size * 0.48f,
        topEnd = size * 0.48f,
        bottomStart = size * 0.48f,
        bottomEnd = size * 0.12f,
    )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: InstalledAppInfo,
    iconSize: Dp,
    iconPackStyle: IconPackStyle,
    toneMode: IconToneMode = IconToneMode.LIGHT,
    tintColor: Color = Color(0xFF38BDF8),
    maskShape: IconMaskShape,
    showLabel: Boolean,
    isLightWallpaper: Boolean,
    hapticsEnabled: Boolean,
    loopAnimation: IconLoopAnimation = IconLoopAnimation.NONE,
    loopSpeed: Float = 1.0f,
    touchEffect: IconTouchEffect = IconTouchEffect.SQUISH,
    jiggleEnabled: Boolean = false,
    isResumed: Boolean = true,
    phaseSeed: Int = 0,
    onClick: (android.view.View, Rect) -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val glassState = LocalLiquidGlassState.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = remember(maskShape, iconSize) { iconShapeFor(maskShape, iconSize) }
    val cornerRadius = remember(maskShape, iconSize) { iconCornerRadiusFor(maskShape, iconSize) }

    val pressScaleTarget = when {
        !isPressed -> 1f
        touchEffect == IconTouchEffect.BOUNCE -> 0.80f
        touchEffect == IconTouchEffect.GLASS_RIPPLE -> 0.93f
        else -> 0.87f
    }
    val pressScale by animateFloatAsState(
        targetValue = pressScaleTarget,
        animationSpec = if (touchEffect == IconTouchEffect.BOUNCE) ElecMotion.iOSBouncy else ElecMotion.iOSSnappy,
        label = "icon_press_scale",
    )

    // Smooth GPU loop animation phase — halted automatically when app leaves foreground!
    val speed = loopSpeed.coerceIn(0.4f, 2.2f)
    val needsLoop = isResumed && (loopAnimation != IconLoopAnimation.NONE || jiggleEnabled)
    val phase = if (needsLoop) {
        val infinite = rememberInfiniteTransition(label = "icon_loop_${app.packageName}")
        val durationMs = (2600f / speed).toInt().coerceAtLeast(650)
        val raw by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "icon_phase",
        )
        raw
    } else 0f

    val jiggleAngle = if (jiggleEnabled) {
        val offset = ((phaseSeed % 7) * 0.14f)
        sin((phase + offset) * 2f * PI.toFloat() * 3f) * 2.5f
    } else 0f

    val staggeredPhase = (phase + (phaseSeed % 9) * 0.11f) % 1f
    val wave = sin(staggeredPhase * 2f * PI.toFloat())
    val loopScale = when (loopAnimation) {
        IconLoopAnimation.BREATHE -> 1f + wave * 0.036f
        IconLoopAnimation.PULSE_GLOW -> 1f + abs(wave) * 0.025f
        else -> 1f
    }
    val loopOffsetY = if (loopAnimation == IconLoopAnimation.FLOAT) wave * 4.5f else 0f
    val shimmerProgress = if (loopAnimation == IconLoopAnimation.SHIMMER) staggeredPhase else -1f
    val pulseGlowAlpha = if (loopAnimation == IconLoopAnimation.PULSE_GLOW) {
        (abs(wave) * 0.42f).coerceIn(0f, 0.42f)
    } else 0f

    val useDarkGlass = when (toneMode) {
        IconToneMode.DARK -> true
        IconToneMode.LIGHT -> false
        IconToneMode.AUTO -> !isLightWallpaper
    }

    val isClearGlass = glassState.enabled && iconPackStyle == IconPackStyle.LIQUID_GLASS
    val isTintedGlass = iconPackStyle == IconPackStyle.ELECTRIC_TINT
    val isDarkStyle = iconPackStyle == IconPackStyle.FROSTED_DARK
    val useAppleGlyph = iconPackStyle != IconPackStyle.SYSTEM
    val glyphKind = remember(app.packageName, app.label) {
        detectAppleGlyph(app.packageName, app.label)
    }

    var iconBounds by remember { mutableStateOf(Rect.Zero) }

    val fallbackColorFilter = remember(iconPackStyle, tintColor) {
        when (iconPackStyle) {
            IconPackStyle.LIQUID_GLASS -> ColorFilter.colorMatrix(
                ColorMatrix().apply { setToSaturation(0.06f) }
            )
            IconPackStyle.FROSTED_DARK -> ColorFilter.colorMatrix(
                ColorMatrix().apply { setToSaturation(0.22f) }
            )
            IconPackStyle.ELECTRIC_TINT -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        tintColor.red * 0.65f + 0.15f, tintColor.red * 0.35f, tintColor.red * 0.25f, 0f, 12f,
                        tintColor.green * 0.25f, tintColor.green * 0.65f + 0.15f, tintColor.green * 0.35f, 0f, 12f,
                        tintColor.blue * 0.25f, tintColor.blue * 0.35f, tintColor.blue * 0.65f + 0.15f, 0f, 12f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
            )
            else -> null
        }
    }

    val glyphTint = when {
        isTintedGlass -> Color.White.copy(alpha = 0.94f)
        isDarkStyle -> Color(0xFFE5E7EB)
        useDarkGlass -> Color(0xFFF1F5F9)
        else -> Color(0xFFFAF6F0)
    }

    val labelColor = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)

    Column(
        modifier = modifier
            .testTag("app_icon_${app.packageName}")
            .graphicsLayer {
                scaleX = pressScale * loopScale
                scaleY = pressScale * loopScale
                translationY = loopOffsetY
                rotationZ = jiggleAngle
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick(view, iconBounds)
                },
                onLongClick = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onLongClick()
                },
            )
            .padding(vertical = 3.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .onGloballyPositioned { coords ->
                    iconBounds = coords.boundsInRoot()
                }
                .shadow(
                    elevation = if (isClearGlass || isTintedGlass) 12.dp else 7.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = if (isLightWallpaper) 0.15f else 0.40f),
                    spotColor = Color.Black.copy(alpha = if (isLightWallpaper) 0.18f else 0.45f),
                )
                .then(
                    when {
                        isClearGlass -> Modifier.liquidGlassSurface(
                            cornerRadius = cornerRadius,
                            tintOverride = if (useDarkGlass) Color(0xFF1A1817) else Color(0xFFEAF3FF),
                            tintAlphaOverride = if (useDarkGlass) 0.34f else 0.24f,
                            refractionMultiplier = 1.0f,
                            blurMixOverride = 0.34f,
                            strokeAlpha = 0.72f,
                            fastGlass = true,
                        )
                        isTintedGlass -> Modifier.liquidGlassSurface(
                            cornerRadius = cornerRadius,
                            tintOverride = tintColor,
                            tintAlphaOverride = 0.44f,
                            refractionMultiplier = 1.0f,
                            blurMixOverride = 0.38f,
                            strokeAlpha = 0.62f,
                            fastGlass = true,
                        )
                        isDarkStyle -> Modifier
                            .clip(shape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xE824262B), Color(0xF2121317))
                                )
                            )
                        else -> Modifier.clip(shape)
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                app.isElecLauch && !isClearGlass && !isTintedGlass -> {
                    Image(
                        painter = painterResource(R.drawable.eleclauch_logo),
                        contentDescription = stringResource(R.string.cd_eleclauch_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(shape),
                    )
                }
                useAppleGlyph && glyphKind != AppleGlyphKind.NONE -> {
                    AppleGlassGlyph(
                        kind = glyphKind,
                        tint = glyphTint,
                        iconSize = iconSize,
                    )
                }
                app.isElecLauch -> {
                    Image(
                        painter = painterResource(R.drawable.eleclauch_logo),
                        contentDescription = stringResource(R.string.cd_eleclauch_logo),
                        colorFilter = fallbackColorFilter,
                        alpha = 0.90f,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                            .clip(iconShapeFor(maskShape, (iconSize - 10.dp).coerceAtLeast(16.dp))),
                    )
                }
                app.iconBitmap != null -> {
                    Image(
                        bitmap = app.iconBitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_app_icon, app.label),
                        colorFilter = fallbackColorFilter,
                        alpha = if (isClearGlass || isTintedGlass) 0.88f else 1f,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isClearGlass || isDarkStyle) 5.dp else 0.dp)
                            .clip(iconShapeFor(maskShape, (iconSize - 10.dp).coerceAtLeast(16.dp))),
                    )
                }
                else -> {
                    Text(
                        text = app.label.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge.copy(color = glyphTint),
                    )
                }
            }

            // Glass Ripple tap highlight feedback
            if (isPressed && touchEffect == IconTouchEffect.GLASS_RIPPLE) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(Color.White.copy(alpha = 0.34f)),
                )
            }

            // Optional Pulse Glow aura loop
            if (pulseGlowAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .border(
                            width = 2.dp,
                            color = Color.White.copy(alpha = pulseGlowAlpha),
                            shape = shape,
                        ),
                )
            }

            // Optional Glass Shimmer sweep loop
            if (shimmerProgress in 0f..1f) {
                val offset = (shimmerProgress * 2.4f - 0.7f) * 200f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.34f),
                                    Color.Transparent,
                                ),
                                start = Offset(offset - 60f, offset - 60f),
                                end = Offset(offset + 60f, offset + 60f),
                            )
                        ),
                )
            }

            // Crisp iOS 26 Clear Liquid Glass bevel rim & top sheen
            if (iconPackStyle != IconPackStyle.SYSTEM) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isClearGlass) 0.28f else 0.12f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = if (isClearGlass) 0.08f else 0.16f),
                                )
                            )
                        )
                        .border(
                            width = if (isClearGlass || isTintedGlass) 1.25.dp else 0.85.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isClearGlass) 0.80f else 0.28f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = if (isClearGlass) 0.44f else 0.16f),
                                )
                            ),
                            shape = shape,
                        )
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = DisplayFontFamily,
                    color = labelColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = if (!isLightWallpaper) {
                        Shadow(color = Color.Black.copy(alpha = 0.55f), blurRadius = 8f)
                    } else null,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(iconSize + 14.dp),
            )
        }
    }
}
