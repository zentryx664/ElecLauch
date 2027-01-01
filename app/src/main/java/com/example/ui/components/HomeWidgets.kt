package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClockTimeZoneOption
import com.example.data.IconPackStyle
import com.example.data.ReminderItem
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Exact iOS 26 Home Screen Liquid Glass Widgets Row:
 * - Phone mode: crisp 2-column side-by-side square glass widgets matching reference phones 4 & 5:
 *     Left: Sky / Live World Clock widget (shows real time with timezone + seconds + sky phase icon)
 *     Right: Live Calendar & Agenda glass card
 * - iPad / Tablet mode: balanced 3-column row adding Interactive Reminders card!
 */
@Composable
fun HomeWidgetsStack(
    reminders: List<ReminderItem>,
    iconPackStyle: IconPackStyle,
    tintColor: Color,
    isLightGlass: Boolean,
    showLabels: Boolean,
    isLightWallpaper: Boolean,
    isTabletMode: Boolean,
    clockTimeZone: ClockTimeZoneOption,
    use24HourClock: Boolean,
    showClockSeconds: Boolean,
    isResumed: Boolean = true,
    onToggleReminder: (String) -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val widgetInk = if (isLightWallpaper) Color(0xFF0F172A) else Color.White
    val labelColor = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val timeZone = remember(clockTimeZone) { clockTimeZone.resolveTimeZone() }

    val glassTint = when (iconPackStyle) {
        IconPackStyle.ELECTRIC_TINT -> tintColor
        IconPackStyle.FROSTED_DARK -> Color(0xFF141822)
        IconPackStyle.LIQUID_GLASS -> if (isLightGlass) Color(0xFFDCEBFF) else Color(0xFF152542)
        IconPackStyle.SYSTEM -> Color(0xFF1C5BC9)
    }
    val glassAlpha = when (iconPackStyle) {
        IconPackStyle.FROSTED_DARK -> 0.56f
        IconPackStyle.ELECTRIC_TINT -> 0.36f
        IconPackStyle.LIQUID_GLASS -> if (isLightGlass) 0.24f else 0.38f
        IconPackStyle.SYSTEM -> 0.62f
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(isResumed, showClockSeconds) {
        if (!isResumed) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            val step = if (showClockSeconds) 1000L else 15000L
            val delayMs = (step - (nowMs % step)).coerceAtLeast(200L)
            delay(delayMs)
        }
    }
    val now = remember(nowMs) { Date(nowMs) }
    val cal = remember(nowMs, timeZone) { Calendar.getInstance(timeZone).apply { timeInMillis = nowMs } }
    val hourOfDay = cal.get(Calendar.HOUR_OF_DAY)

    val weekdayFull = remember(now, timeZone) {
        SimpleDateFormat("EEEE", Locale.getDefault()).apply { this.timeZone = timeZone }
            .format(now).uppercase(Locale.getDefault())
    }
    val dayNumber = remember(now, timeZone) {
        SimpleDateFormat("d", Locale.getDefault()).apply { this.timeZone = timeZone }.format(now)
    }
    val monthShort = remember(now, timeZone) {
        SimpleDateFormat("MMMM", Locale.getDefault()).apply { this.timeZone = timeZone }.format(now)
    }
    val clockPattern = if (use24HourClock) "HH:mm" else "h:mm"
    val timeText = remember(now, clockPattern, timeZone) {
        SimpleDateFormat(clockPattern, Locale.getDefault()).apply { this.timeZone = timeZone }.format(now)
    }
    val secText = remember(now, timeZone) {
        SimpleDateFormat("ss", Locale.getDefault()).apply { this.timeZone = timeZone }.format(now)
    }
    val skyLabel = when (hourOfDay) {
        in 5..11 -> "Morning"
        in 12..16 -> "Afternoon"
        in 17..19 -> "Evening"
        else -> "Night"
    }
    val skyIcon = when (hourOfDay) {
        in 6..16 -> ElecIcons.WbSunny
        in 17..19 -> ElecIcons.WbTwilight
        else -> ElecIcons.NightsStay
    }
    val skyIconTint = when (hourOfDay) {
        in 6..16 -> Color(0xFFFFD60A)
        in 17..19 -> Color(0xFFFFA04A)
        else -> Color(0xFFDDEEFF)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Left Square Card: Exact iOS 26 Blue Sky / Live World Clock Widget
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .then(
                        if (iconPackStyle == IconPackStyle.SYSTEM) {
                            Modifier
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    Brush.verticalGradient(
                                        when (hourOfDay) {
                                            in 6..16 -> listOf(Color(0xFF1D4F91), Color(0xFF4286D4), Color(0xFF7CB4ED))
                                            in 17..19 -> listOf(Color(0xFF2B3569), Color(0xFF7C4F7C), Color(0xFFD4886A))
                                            else -> listOf(Color(0xFF0A142E), Color(0xFF172B54), Color(0xFF243B6B))
                                        }
                                    )
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = Color.White.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(28.dp),
                                )
                        } else {
                            Modifier.liquidGlassSurface(
                                cornerRadius = 28.dp,
                                tintOverride = glassTint,
                                tintAlphaOverride = glassAlpha,
                                refractionMultiplier = 1.32f,
                                blurMixOverride = 0.44f,
                                strokeAlpha = 0.62f,
                            )
                        }
                    )
                    .clickable(onClick = onOpenClock)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        Text(
                            text = if (clockTimeZone == ClockTimeZoneOption.SYSTEM) "Local Time"
                            else clockTimeZone.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DisplayFontFamily,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = DisplayFontFamily,
                                color = Color.White,
                                fontSize = 36.sp,
                                lineHeight = 38.sp,
                                fontWeight = FontWeight.Light,
                            ),
                        )
                    }
                    Icon(
                        imageVector = skyIcon,
                        contentDescription = skyLabel,
                        tint = if (iconPackStyle == IconPackStyle.LIQUID_GLASS) Color.White else skyIconTint,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = skyLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = DisplayFontFamily,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                    if (showClockSeconds) {
                        Text(
                            text = ":$secText sec",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                            ),
                        )
                    } else {
                        Text(
                            text = monthShort,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DisplayFontFamily,
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                            ),
                        )
                    }
                }
            }
            if (showLabels) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "Clock",
                    style = TextStyle(
                        fontFamily = DisplayFontFamily,
                        color = labelColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = if (!isLightWallpaper) Shadow(Color.Black.copy(alpha = 0.45f), blurRadius = 6f) else null,
                    ),
                )
            }
        }

        // Middle/Right Square Card: Live Calendar Glass Widget
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .liquidGlassSurface(
                        cornerRadius = 28.dp,
                        tintOverride = if (iconPackStyle == IconPackStyle.SYSTEM) Color(0xFFF6F9FF) else glassTint,
                        tintAlphaOverride = if (iconPackStyle == IconPackStyle.SYSTEM) 0.88f else glassAlpha,
                        refractionMultiplier = 1.32f,
                        blurMixOverride = 0.44f,
                        strokeAlpha = 0.62f,
                    )
                    .clickable(onClick = onOpenCalendar)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                val calInk = if (iconPackStyle == IconPackStyle.SYSTEM) Color(0xFF0F172A) else widgetInk
                val calAccent = if (iconPackStyle == IconPackStyle.SYSTEM) Color(0xFFFF3B30) else widgetInk
                Column {
                    Text(
                        text = weekdayFull,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = DisplayFontFamily,
                            color = calAccent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                        ),
                    )
                    Text(
                        text = dayNumber,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = DisplayFontFamily,
                            color = calInk,
                            fontSize = 40.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.Light,
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(calInk.copy(alpha = 0.08f))
                        .padding(horizontal = 9.dp, vertical = 7.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(22.dp)
                                .clip(CircleShape)
                                .background(calAccent.copy(alpha = 0.88f)),
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Column {
                            Text(
                                text = monthShort,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = calInk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${reminders.count { !it.done }} tasks left",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = calInk.copy(alpha = 0.66f),
                                    fontSize = 10.sp,
                                ),
                            )
                        }
                    }
                }
            }
            if (showLabels) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "Calendar",
                    style = TextStyle(
                        fontFamily = DisplayFontFamily,
                        color = labelColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = if (!isLightWallpaper) Shadow(Color.Black.copy(alpha = 0.45f), blurRadius = 6f) else null,
                    ),
                )
            }
        }

        // Third Square Card on iPad / Tablet Mode: Interactive Reminders Checklist!
        if (isTabletMode) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val remaining = reminders.count { !it.done }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .liquidGlassSurface(
                            cornerRadius = 28.dp,
                            tintOverride = glassTint,
                            tintAlphaOverride = glassAlpha,
                            refractionMultiplier = 1.32f,
                            blurMixOverride = 0.44f,
                            strokeAlpha = 0.62f,
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Reminders",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = DisplayFontFamily,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        Text(
                            text = "$remaining",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = DisplayFontFamily,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        reminders.take(3).forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleReminder(item.id) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (item.done) Color.White else Color.Transparent)
                                        .border(
                                            width = 1.3.dp,
                                            color = Color.White.copy(alpha = 0.72f),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (item.done) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF0A0F1E),
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White.copy(alpha = if (item.done) 0.55f else 0.94f),
                                        fontSize = 12.sp,
                                        textDecoration = if (item.done) TextDecoration.LineThrough else null,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                if (showLabels) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Reminders",
                        style = TextStyle(
                            fontFamily = DisplayFontFamily,
                            color = labelColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            shadow = if (!isLightWallpaper) Shadow(Color.Black.copy(alpha = 0.45f), blurRadius = 6f) else null,
                        ),
                    )
                }
            }
        }
    }
}
