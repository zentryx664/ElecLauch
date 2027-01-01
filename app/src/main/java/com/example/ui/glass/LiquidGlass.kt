package com.example.ui.glass

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.intellij.lang.annotations.Language

private val DefaultLightDir = Offset(-0.55f, -0.83f)

/**
 * Optical Liquid Glass configuration driven by user preferences.
 * Dynamic per-frame values (light direction & parallax offset) are stored as State<T>
 * and read strictly inside onDrawBehind so tilt/paging NEVER triggers recomposition
 * or RuntimeShader/BitmapShader reallocations.
 */
@Immutable
data class LiquidGlassState(
    val enabled: Boolean = true,
    val refraction: Float = 0.65f,
    val dispersion: Float = 0.55f,
    val blurRadius: Float = 0.58f,
    val tiltHighlights: Boolean = true,
    val isLightBackdrop: Boolean = false,
    val sharpBitmap: Bitmap? = null,
    val blurredBitmap: Bitmap? = null,
    val rootSize: Size = Size.Zero,
    val parallaxOffsetPxState: State<Float>? = null,
    val lightDirectionState: State<Offset>? = null,
) {
    val lightDirection: Offset
        get() = lightDirectionState?.value ?: DefaultLightDir
}

val LocalLiquidGlassState = compositionLocalOf { LiquidGlassState() }

@Composable
fun ProvideLiquidGlassState(
    state: LiquidGlassState,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLiquidGlassState provides state, content = content)
}

/**
 * Single-pass AGSL Liquid Glass optical shader (Android 13 / API 33+).
 */
@Language("AGSL")
private const val LIQUID_GLASS_AGSL = """
uniform shader sharpBackdrop;
uniform shader blurredBackdrop;
uniform float2 boxSize;
uniform float2 boxOffset;
uniform float2 rootSize;
uniform float2 imgSize;
uniform float2 blurScale;
uniform float parallaxPx;
uniform float cornerRadius;
uniform float refractionPx;
uniform float dispersionPx;
uniform float blurMix;
uniform float vibrancy;
uniform float rimWidthPx;
uniform float2 lightDir;
uniform half4 tintColor;
uniform float tintAlpha;

float sdRoundRect(float2 p, float2 halfSize, float r) {
    float2 q = abs(p) - halfSize + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

float2 sampleToImgCoord(float2 localCoord) {
    float2 safeRoot = max(rootSize, float2(1.0, 1.0));
    float2 safeImg = max(imgSize, float2(1.0, 1.0));
    float2 screenPos = localCoord + boxOffset;
    float overscan = 1.08;
    float scale = max((safeRoot.x * overscan) / safeImg.x, (safeRoot.y * overscan) / safeImg.y);
    float2 scaledSize = safeImg * scale;
    float2 cropOffset = (scaledSize - safeRoot) * 0.5;
    float2 shifted = screenPos + cropOffset + float2(parallaxPx, 0.0);
    float2 imgPos = shifted / max(scale, 0.0001);
    return clamp(imgPos, float2(1.0, 1.0), safeImg - float2(1.0, 1.0));
}

half3 applyVibrancy(half3 rgb, float amount) {
    half luma = dot(rgb, half3(0.2126, 0.7152, 0.0722));
    return clamp(mix(half3(luma), rgb, half(amount)), half3(0.0), half3(1.0));
}

half4 main(float2 fragCoord) {
    float2 halfSize = boxSize * 0.5;
    float safeR = min(cornerRadius, min(halfSize.x, halfSize.y) - 0.5);
    safeR = max(safeR, 1.0);
    float2 p = fragCoord - halfSize;

    float d = sdRoundRect(p, halfSize, safeR);
    float edgeMask = 1.0 - smoothstep(-1.0, 1.0, d);
    if (edgeMask <= 0.001) {
        return half4(0.0);
    }

    float eps = 1.5;
    float gx = sdRoundRect(p + float2(eps, 0.0), halfSize, safeR) - sdRoundRect(p - float2(eps, 0.0), halfSize, safeR);
    float gy = sdRoundRect(p + float2(0.0, eps), halfSize, safeR) - sdRoundRect(p - float2(0.0, eps), halfSize, safeR);
    float gLen = length(float2(gx, gy));
    float2 normal = gLen > 0.0001 ? float2(gx, gy) / gLen : float2(0.0, -1.0);

    float edgeDist = max(-d, 0.0);
    float normEdge = clamp(edgeDist / max(rimWidthPx, 1.0), 0.0, 1.0);
    float dome = pow(1.0 - normEdge, 2.35);

    float2 refractOffset = -normal * dome * refractionPx;
    float2 dispVec = normal * dome * dispersionPx;

    float2 cR = sampleToImgCoord(fragCoord + refractOffset - dispVec);
    float2 cG = sampleToImgCoord(fragCoord + refractOffset);
    float2 cB = sampleToImgCoord(fragCoord + refractOffset + dispVec);

    half localBlur = half(clamp(blurMix * (0.42 + 0.58 * normEdge), 0.0, 1.0));

    half4 sR = sharpBackdrop.eval(cR);
    half4 sG = sharpBackdrop.eval(cG);
    half4 sB = sharpBackdrop.eval(cB);
    half3 sharpRgb = half3(sR.r, sG.g, sB.b);

    float2 bMax = max(imgSize * blurScale - float2(1.0, 1.0), float2(1.0, 1.0));
    half4 bR = blurredBackdrop.eval(clamp(cR * blurScale, float2(0.5), bMax));
    half4 bG = blurredBackdrop.eval(clamp(cG * blurScale, float2(0.5), bMax));
    half4 bB = blurredBackdrop.eval(clamp(cB * blurScale, float2(0.5), bMax));
    half3 blurRgb = half3(bR.r, bG.g, bB.b);

    half3 refracted = mix(sharpRgb, blurRgb, localBlur);
    refracted = applyVibrancy(refracted, vibrancy);

    float sheen = clamp((-p.y / max(halfSize.y, 1.0)) * 0.5 + 0.5, 0.0, 1.0);
    half3 glassRgb = mix(refracted, tintColor.rgb, half(tintAlpha));
    glassRgb += half3(half(0.055 * sheen));

    float rimLine = exp(-edgeDist * 0.42);
    float rimInner = exp(-abs(edgeDist - 2.2) * 0.55);
    float2 nLight = length(lightDir) > 0.0001 ? normalize(lightDir) : float2(-0.55, -0.83);
    float keyLight = max(dot(normal, nLight), 0.0);
    float backLight = max(dot(normal, -nLight), 0.0);
    float specular = (pow(keyLight, 2.2) * 0.62 + pow(backLight, 2.4) * 0.30) * rimLine;
    specular += (0.14 * rimLine) + (0.08 * backLight * rimInner);

    half3 caustic = half3(0.55, 0.85, 1.0) * half(dome * keyLight * 0.16)
                  + half3(0.85, 0.65, 1.0) * half(dome * backLight * 0.14);

    half3 outColor = clamp(glassRgb + half3(half(specular)) + caustic, half3(0.0), half3(1.0));
    half maskH = half(edgeMask);
    return half4(outColor * maskH, maskH);
}
"""

/**
 * Applies authentic Apple-style Liquid Glass background refraction to any Compose surface.
 * - `fastGlass = true`: zero-shader ultra-fast frosted specular glass for dense icon grids.
 * - `fastGlass = false` (default): full GPU AGSL SDF optical refraction on hero glass surfaces
 *   (Dock, Widgets, Search Pill, Volume Pill, Customize Sheet, Control Center).
 */
fun Modifier.liquidGlassSurface(
    cornerRadius: Dp = 28.dp,
    tintOverride: Color? = null,
    tintAlphaOverride: Float? = null,
    refractionMultiplier: Float = 1f,
    blurMixOverride: Float? = null,
    strokeAlpha: Float = 0.34f,
    enabledOverride: Boolean? = null,
    fastGlass: Boolean = false,
): Modifier = composed {
    val state = LocalLiquidGlassState.current
    val enabled = enabledOverride ?: state.enabled
    val density = LocalDensity.current
    val cornerPx = with(density) { cornerRadius.toPx() }
    val rimWidthPx = with(density) { 26.dp.toPx() }
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    // Mutable plain FloatArray holder — updating positionInRoot during paging/scroll
    // NEVER triggers recomposition or shader cache rebuilds.
    val posRef = remember { FloatArray(2) }

    val baseTint = tintOverride ?: if (state.isLightBackdrop) Color(0xFFFFFFFF) else Color(0xFF0E1629)
    val baseTintAlpha = tintAlphaOverride ?: if (state.isLightBackdrop) 0.28f else 0.34f

    val canRunAgsl = !fastGlass &&
        enabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        state.sharpBitmap != null &&
        state.blurredBitmap != null &&
        state.rootSize.width > 1f &&
        state.rootSize.height > 1f

    val canUseApi31Fallback = !fastGlass &&
        enabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        !canRunAgsl

    this
        .then(
            if (canRunAgsl) {
                Modifier.onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    posRef[0] = pos.x
                    posRef[1] = pos.y
                }
            } else {
                Modifier
            }
        )
        .clip(shape)
        .then(
            if (canUseApi31Fallback) {
                Modifier.graphicsLayer {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val blurDp = 18f * (blurMixOverride ?: state.blurRadius)
                        if (blurDp > 1f) {
                            renderEffect = RenderEffect.createBlurEffect(
                                0.1f,
                                0.1f,
                                Shader.TileMode.CLAMP,
                            ).asComposeRenderEffect()
                        }
                    }
                }
            } else {
                Modifier
            }
        )
        .drawWithCache {
            val cr = CornerRadius(cornerPx, cornerPx)
            val strokePx = with(density) { 1.dp.toPx() }

            if (canRunAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val sharp = state.sharpBitmap!!
                val blurred = state.blurredBitmap!!
                val runtimeShader = RuntimeShader(LIQUID_GLASS_AGSL)
                val sharpShader = BitmapShader(sharp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                val blurShader = BitmapShader(blurred, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                runtimeShader.setInputShader("sharpBackdrop", sharpShader)
                runtimeShader.setInputShader("blurredBackdrop", blurShader)

                val blurScaleX = blurred.width.toFloat() / sharp.width.toFloat().coerceAtLeast(1f)
                val blurScaleY = blurred.height.toFloat() / sharp.height.toFloat().coerceAtLeast(1f)
                val brush = ShaderBrush(runtimeShader)
                val borderBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = strokeAlpha),
                        Color.White.copy(alpha = strokeAlpha * 0.22f),
                        Color(0xFF7DD3FC).copy(alpha = strokeAlpha * 0.55f),
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )

                // Set invariant uniforms once per cache cycle
                runtimeShader.setFloatUniform("boxSize", size.width, size.height)
                runtimeShader.setFloatUniform("rootSize", state.rootSize.width, state.rootSize.height)
                runtimeShader.setFloatUniform("imgSize", sharp.width.toFloat(), sharp.height.toFloat())
                runtimeShader.setFloatUniform("blurScale", blurScaleX, blurScaleY)
                runtimeShader.setFloatUniform("cornerRadius", cornerPx)
                runtimeShader.setFloatUniform(
                    "refractionPx",
                    (10f + state.refraction * 28f) * refractionMultiplier,
                )
                runtimeShader.setFloatUniform(
                    "dispersionPx",
                    (0.8f + state.dispersion * 4.8f) * refractionMultiplier,
                )
                runtimeShader.setFloatUniform(
                    "blurMix",
                    (blurMixOverride ?: state.blurRadius).coerceIn(0f, 1f),
                )
                runtimeShader.setFloatUniform("vibrancy", 1.24f)
                runtimeShader.setFloatUniform("rimWidthPx", rimWidthPx)
                runtimeShader.setFloatUniform(
                    "tintColor",
                    baseTint.red,
                    baseTint.green,
                    baseTint.blue,
                    baseTint.alpha,
                )
                runtimeShader.setFloatUniform("tintAlpha", baseTintAlpha)

                onDrawBehind {
                    val lightDir = state.lightDirectionState?.value ?: DefaultLightDir
                    val parallaxPx = state.parallaxOffsetPxState?.value ?: 0f
                    runtimeShader.setFloatUniform("boxOffset", posRef[0], posRef[1])
                    runtimeShader.setFloatUniform("parallaxPx", parallaxPx)
                    runtimeShader.setFloatUniform("lightDir", lightDir.x, lightDir.y)

                    drawRoundRect(brush = brush, cornerRadius = cr)
                    drawRoundRect(
                        brush = borderBrush,
                        cornerRadius = cr,
                        style = Stroke(width = strokePx),
                    )
                }
            } else {
                val fillAlpha = when {
                    fastGlass && enabled -> (baseTintAlpha + 0.14f).coerceIn(0.24f, 0.52f)
                    enabled -> (baseTintAlpha + 0.28f).coerceIn(0.35f, 0.78f)
                    else -> 0.72f
                }
                val fillColor = if (tintOverride != null && fastGlass) {
                    tintOverride
                } else if (enabled) {
                    if (state.isLightBackdrop) Color(0xCCFFFFFF) else Color(0xB80E1629)
                } else {
                    if (state.isLightBackdrop) Color(0xE8F1F5F9) else Color(0xE0111827)
                }
                val highlightBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) 0.26f else 0.08f),
                        Color.Transparent,
                        Color(0xFF7DD3FC).copy(alpha = if (enabled) 0.08f else 0f),
                    ),
                )
                val borderBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) strokeAlpha else 0.16f),
                        Color.White.copy(alpha = if (enabled) 0.10f else 0.05f),
                        Color(0xFF7DD3FC).copy(alpha = if (enabled) strokeAlpha * 0.65f else 0.08f),
                    ),
                )
                onDrawBehind {
                    drawRoundRect(color = fillColor.copy(alpha = fillAlpha), cornerRadius = cr)
                    drawRoundRect(brush = highlightBrush, cornerRadius = cr)
                    drawRoundRect(
                        brush = borderBrush,
                        cornerRadius = cr,
                        style = Stroke(width = strokePx),
                    )
                }
            }
        }
}

/**
 * Generates a compact downscaled multi-pass box-blur bitmap once per wallpaper load
 * so runtime Liquid Glass shader evaluation runs silky smooth with minimal RAM.
 */
fun createBlurredBackdropBitmap(source: Bitmap, scaleFactor: Float = 0.16f, radius: Int = 10): Bitmap {
    val w = (source.width * scaleFactor).toInt().coerceAtLeast(28)
    val h = (source.height * scaleFactor).toInt().coerceAtLeast(28)
    val small = Bitmap.createScaledBitmap(source, w, h, true)
    val copy = small.copy(Bitmap.Config.ARGB_8888, true)
    if (small != copy) small.recycle()
    return fastBoxBlur(copy, radius)
}

private fun fastBoxBlur(bitmap: Bitmap, radius: Int): Bitmap {
    if (radius < 1) return bitmap
    val w = bitmap.width
    val h = bitmap.height
    val pixels = IntArray(w * h)
    val temp = IntArray(w * h)
    bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

    repeat(3) {
        for (y in 0 until h) {
            val rowOffset = y * w
            var rSum = 0
            var gSum = 0
            var bSum = 0
            val count = radius * 2 + 1
            for (i in -radius..radius) {
                val p = pixels[rowOffset + i.coerceIn(0, w - 1)]
                rSum += (p shr 16) and 0xFF
                gSum += (p shr 8) and 0xFF
                bSum += p and 0xFF
            }
            for (x in 0 until w) {
                temp[rowOffset + x] = (0xFF shl 24) or
                    ((rSum / count) shl 16) or
                    ((gSum / count) shl 8) or
                    (bSum / count)
                val addIdx = rowOffset + (x + radius + 1).coerceIn(0, w - 1)
                val subIdx = rowOffset + (x - radius).coerceIn(0, w - 1)
                val addP = pixels[addIdx]
                val subP = pixels[subIdx]
                rSum += ((addP shr 16) and 0xFF) - ((subP shr 16) and 0xFF)
                gSum += ((addP shr 8) and 0xFF) - ((subP shr 8) and 0xFF)
                bSum += (addP and 0xFF) - (subP and 0xFF)
            }
        }
        for (x in 0 until w) {
            var rSum = 0
            var gSum = 0
            var bSum = 0
            val count = radius * 2 + 1
            for (i in -radius..radius) {
                val p = temp[i.coerceIn(0, h - 1) * w + x]
                rSum += (p shr 16) and 0xFF
                gSum += (p shr 8) and 0xFF
                bSum += p and 0xFF
            }
            for (y in 0 until h) {
                pixels[y * w + x] = (0xFF shl 24) or
                    ((rSum / count) shl 16) or
                    ((gSum / count) shl 8) or
                    (bSum / count)
                val addIdx = (y + radius + 1).coerceIn(0, h - 1) * w + x
                val subIdx = (y - radius).coerceIn(0, h - 1) * w + x
                val addP = temp[addIdx]
                val subP = temp[subIdx]
                rSum += ((addP shr 16) and 0xFF) - ((subP shr 16) and 0xFF)
                gSum += ((addP shr 8) and 0xFF) - ((subP shr 8) and 0xFF)
                bSum += (addP and 0xFF) - (subP and 0xFF)
            }
        }
    }

    bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    return bitmap
}
