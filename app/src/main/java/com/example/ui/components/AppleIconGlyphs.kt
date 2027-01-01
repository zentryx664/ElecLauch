package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IconPackStyle
import com.example.ui.theme.DisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AppleGlyphKind {
    FACETIME,
    CALENDAR,
    PHOTOS,
    CAMERA,
    PHONE,
    MESSAGES,
    MAIL,
    CLOCK,
    SAFARI,
    MAPS,
    MUSIC,
    NOTES,
    SETTINGS,
    CALCULATOR,
    FILES,
    CONTACTS,
    STORE,
    WEATHER,
    VIDEO,
    NONE,
}

/**
 * Matches real installed Android apps to crisp Apple-style Liquid Glass glyph art
 * (FaceTime, live Calendar, 8-petal Photos flower, concentric glass Camera lens, etc.).
 */
fun detectAppleGlyph(packageName: String, label: String): AppleGlyphKind {
    val key = "${packageName.lowercase(Locale.ROOT)} ${label.lowercase(Locale.ROOT)}"
    return when {
        key.contains("facetime") || key.contains("meet") || key.contains("duo") -> AppleGlyphKind.FACETIME
        key.contains("calendar") -> AppleGlyphKind.CALENDAR
        key.contains("photo") || key.contains("gallery") || key.contains("album") -> AppleGlyphKind.PHOTOS
        key.contains("camera") || key.contains("cam") -> AppleGlyphKind.CAMERA
        key.contains("dialer") || key.contains("telecom") || key.contains("phone") -> AppleGlyphKind.PHONE
        key.contains("messaging") || key.contains("messages") || key.contains("sms") ||
            key.contains("whatsapp") || key.contains("telegram") -> AppleGlyphKind.MESSAGES
        key.contains("mail") || key.contains("gmail") || key.contains("outlook") -> AppleGlyphKind.MAIL
        key.contains("clock") || key.contains("deskclock") || key.contains("alarm") -> AppleGlyphKind.CLOCK
        key.contains("chrome") || key.contains("browser") || key.contains("safari") ||
            key.contains("firefox") || key.contains("webview") -> AppleGlyphKind.SAFARI
        key.contains("maps") || key.contains("navigation") -> AppleGlyphKind.MAPS
        key.contains("music") || key.contains("spotify") || key.contains("audio") -> AppleGlyphKind.MUSIC
        key.contains("notes") || key.contains("keep") || key.contains("memo") -> AppleGlyphKind.NOTES
        key.contains("settings") -> AppleGlyphKind.SETTINGS
        key.contains("calculator") || key.contains("calc") -> AppleGlyphKind.CALCULATOR
        key.contains("files") || key.contains("documents") || key.contains("explorer") -> AppleGlyphKind.FILES
        key.contains("contacts") -> AppleGlyphKind.CONTACTS
        key.contains("vending") || key.contains("play store") || key.contains("store") -> AppleGlyphKind.STORE
        key.contains("weather") -> AppleGlyphKind.WEATHER
        key.contains("youtube") || key.contains("video") -> AppleGlyphKind.VIDEO
        else -> AppleGlyphKind.NONE
    }
}

@Composable
fun AppleGlassGlyph(
    kind: AppleGlyphKind,
    tint: Color,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    when (kind) {
        AppleGlyphKind.CALENDAR -> LiveCalendarGlyph(tint = tint, iconSize = iconSize, modifier = modifier)
        AppleGlyphKind.PHOTOS -> PhotosFlowerGlyph(tint = tint, modifier = modifier.size(iconSize * 0.78f))
        AppleGlyphKind.CAMERA -> CameraLensGlyph(tint = tint, modifier = modifier.size(iconSize * 0.80f))
        AppleGlyphKind.CLOCK -> LiveClockGlyph(tint = tint, modifier = modifier.size(iconSize * 0.74f))
        AppleGlyphKind.FACETIME -> Icon(
            imageVector = ElecIcons.Videocam,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.58f),
        )
        AppleGlyphKind.PHONE -> Icon(
            imageVector = Icons.Rounded.Call,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.52f),
        )
        AppleGlyphKind.MESSAGES -> Icon(
            imageVector = ElecIcons.ChatBubble,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.50f),
        )
        AppleGlyphKind.MAIL -> Icon(
            imageVector = ElecIcons.Mail,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.52f),
        )
        AppleGlyphKind.SAFARI -> Icon(
            imageVector = ElecIcons.Explore,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.56f),
        )
        AppleGlyphKind.MAPS -> Icon(
            imageVector = ElecIcons.Explore,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.54f),
        )
        AppleGlyphKind.MUSIC -> Icon(
            imageVector = ElecIcons.MusicNote,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.54f),
        )
        AppleGlyphKind.NOTES -> Icon(
            imageVector = ElecIcons.Description,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.50f),
        )
        AppleGlyphKind.SETTINGS -> Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.56f),
        )
        AppleGlyphKind.CALCULATOR -> Icon(
            imageVector = ElecIcons.Calculate,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.54f),
        )
        AppleGlyphKind.FILES -> Icon(
            imageVector = ElecIcons.Folder,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.54f),
        )
        AppleGlyphKind.CONTACTS -> Icon(
            imageVector = ElecIcons.Contacts,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.52f),
        )
        AppleGlyphKind.STORE -> Icon(
            imageVector = ElecIcons.ShoppingBag,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.52f),
        )
        AppleGlyphKind.WEATHER -> Icon(
            imageVector = ElecIcons.WbSunny,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.54f),
        )
        AppleGlyphKind.VIDEO -> Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(iconSize * 0.58f),
        )
        AppleGlyphKind.NONE -> Unit
    }
}

/**
 * Live Calendar squircle glyph showing exact real weekday & day number (matches iOS 26 screenshot).
 */
@Composable
private fun LiveCalendarGlyph(
    tint: Color,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    val now = remember { Date() }
    val dayShort = remember(now) { SimpleDateFormat("EEE", Locale.getDefault()).format(now) }
    val dayNum = remember(now) { SimpleDateFormat("d", Locale.getDefault()).format(now) }
    val numSize = (iconSize.value * 0.44f).sp
    val wkSize = (iconSize.value * 0.17f).sp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = dayShort,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = wkSize,
            lineHeight = wkSize,
            color = tint.copy(alpha = 0.85f),
        )
        Text(
            text = dayNum,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = numSize,
            lineHeight = numSize,
            color = tint,
        )
    }
}

/**
 * Iconic 8-petal frosted Liquid Glass Photos flower matching the user's screenshot.
 */
@Composable
private fun PhotosFlowerGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val petalW = size.width * 0.25f
        val petalH = size.height * 0.41f
        val offset = size.height * 0.23f

        for (i in 0 until 8) {
            rotate(degrees = i * 45f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = tint.copy(alpha = if (i % 2 == 0) 0.86f else 0.56f),
                    topLeft = Offset(cx - petalW / 2f, cy - offset - petalH / 2f),
                    size = Size(petalW, petalH),
                    cornerRadius = CornerRadius(petalW / 2f, petalW / 2f),
                )
            }
        }
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = size.minDimension * 0.08f,
            center = Offset(cx, cy),
        )
    }
}

/**
 * Iconic translucent concentric Liquid Glass Camera lens matching the user's screenshot.
 */
@Composable
private fun CameraLensGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        // Outer glass lens ring
        drawCircle(
            brush = Brush.linearGradient(
                listOf(tint.copy(alpha = 0.72f), tint.copy(alpha = 0.18f), tint.copy(alpha = 0.65f))
            ),
            radius = r * 0.88f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.14f),
        )
        // Mid frosted aperture ring
        drawCircle(
            color = tint.copy(alpha = 0.30f),
            radius = r * 0.64f,
            center = Offset(cx, cy),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.85f), tint.copy(alpha = 0.20f)),
                center = Offset(cx - r * 0.18f, cy - r * 0.18f),
                radius = r * 0.65f,
            ),
            radius = r * 0.50f,
            center = Offset(cx, cy),
        )
        // Specular catchlight dot
        drawCircle(
            color = Color.White.copy(alpha = 0.92f),
            radius = r * 0.12f,
            center = Offset(cx - r * 0.18f, cy - r * 0.18f),
        )
    }
}

/**
 * Live analog clock icon glyph reflecting exact device hour & minute.
 */
@Composable
private fun LiveClockGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val cal = remember { Calendar.getInstance() }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        drawCircle(
            color = tint.copy(alpha = 0.22f),
            radius = r * 0.95f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = tint.copy(alpha = 0.85f),
            radius = r * 0.95f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.08f),
        )

        val hourRad = ((hour + minute / 60f) * 30f - 90f) * PI / 180.0
        val minRad = (minute * 6f - 90f) * PI / 180.0

        drawLine(
            color = tint,
            start = Offset(cx, cy),
            end = Offset(
                cx + (r * 0.48f * cos(hourRad)).toFloat(),
                cy + (r * 0.48f * sin(hourRad)).toFloat(),
            ),
            strokeWidth = r * 0.10f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(cx, cy),
            end = Offset(
                cx + (r * 0.72f * cos(minRad)).toFloat(),
                cy + (r * 0.72f * sin(minRad)).toFloat(),
            ),
            strokeWidth = r * 0.07f,
            cap = StrokeCap.Round,
        )
        drawCircle(color = tint, radius = r * 0.08f, center = Offset(cx, cy))
    }
}

/**
 * Iconic Apple Weather cloud-and-sun preview tile rendered inside the bottom "Customize" sheet
 * for Default / Dark / Clear / Tinted live comparison.
 */
@Composable
fun CustomizeStylePreviewTile(
    style: IconPackStyle,
    tintColor: Color,
    modifier: Modifier = Modifier,
) {
    val bgBrush = when (style) {
        IconPackStyle.SYSTEM -> Brush.verticalGradient(listOf(Color(0xFF0A84FF), Color(0xFF5AC8FA)))
        IconPackStyle.FROSTED_DARK -> Brush.verticalGradient(listOf(Color(0xFF1F2329), Color(0xFF0E1014)))
        IconPackStyle.LIQUID_GLASS -> Brush.linearGradient(
            listOf(Color(0x66FFFFFF), Color(0x30D8CFC4), Color(0x458E7F70))
        )
        IconPackStyle.ELECTRIC_TINT -> Brush.verticalGradient(
            listOf(tintColor.copy(alpha = 0.85f), tintColor.copy(alpha = 0.45f))
        )
    }

    val sunColor = when (style) {
        IconPackStyle.SYSTEM, IconPackStyle.FROSTED_DARK -> Color(0xFFFFCC00)
        IconPackStyle.LIQUID_GLASS -> Color(0xCCFFFFFF)
        IconPackStyle.ELECTRIC_TINT -> Color.White.copy(alpha = 0.90f)
    }

    val cloudBrush = when (style) {
        IconPackStyle.SYSTEM -> Brush.verticalGradient(listOf(Color.White, Color(0xFFE5F0FF)))
        IconPackStyle.FROSTED_DARK -> Brush.verticalGradient(listOf(Color(0xFFD1D5DB), Color(0xFF6B7280)))
        IconPackStyle.LIQUID_GLASS -> Brush.verticalGradient(listOf(Color(0xEEFFFFFF), Color(0x99CFC9C2)))
        IconPackStyle.ELECTRIC_TINT -> Brush.verticalGradient(listOf(Color.White, tintColor.copy(alpha = 0.55f)))
    }

    Box(
        modifier = modifier
            .size(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (style == IconPackStyle.LIQUID_GLASS) Color.White.copy(alpha = 0.65f)
                else Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(14.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Sun orb top-right
            drawCircle(
                color = sunColor,
                radius = w * 0.16f,
                center = Offset(w * 0.62f, h * 0.36f),
            )

            // Crisp soft cloud silhouette
            val cloud = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = w * 0.18f,
                        top = h * 0.44f,
                        right = w * 0.56f,
                        bottom = h * 0.72f,
                    )
                )
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = w * 0.32f,
                        top = h * 0.34f,
                        right = w * 0.72f,
                        bottom = h * 0.72f,
                    )
                )
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = w * 0.48f,
                        top = h * 0.44f,
                        right = w * 0.82f,
                        bottom = h * 0.72f,
                    )
                )
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = w * 0.22f,
                        top = h * 0.52f,
                        right = w * 0.78f,
                        bottom = h * 0.72f,
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    )
                )
            }
            drawPath(path = cloud, brush = cloudBrush)
        }
    }
}
