package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockTimeZoneOption
import com.example.data.GestureAction
import com.example.data.IconLaunchAnimation
import com.example.data.IconLoopAnimation
import com.example.data.IconMaskShape
import com.example.data.IconPackInfo
import com.example.data.IconPackStyle
import com.example.data.IconTouchEffect
import com.example.data.LauncherSettings
import com.example.data.TabletLayoutMode
import com.example.data.VolumePosition
import com.example.data.WallpaperPreset
import com.example.ui.components.ElecIcons
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Simple, clean, lightweight Settings screen styled as a classic grouped list.
 * Zero heavy per-card AGSL shaders — scrolls effortlessly at 120 FPS with minimal memory.
 */
@Composable
fun StudioSettingsScreen(
    settings: LauncherSettings,
    iconPacks: List<IconPackInfo>,
    isDefaultHome: Boolean,
    isLightWallpaper: Boolean,
    isResumed: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onStartTimer: (Int, Int, Int, Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val screenBg = if (isLightWallpaper) Color(0xFFF2F2F7) else Color(0xFF0B0C10)
    val cardBg = if (isLightWallpaper) Color.White else Color(0xFF171920)
    val ink = if (isLightWallpaper) Color(0xFF111827) else Color(0xFFF3F4F6)
    val inkSub = if (isLightWallpaper) Color(0xFF6B7280) else Color(0xFF9CA3AF)
    val dividerColor = if (isLightWallpaper) Color(0x18000000) else Color(0x1CFFFFFF)
    val accent = Color(0xFF0A84FF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            // Simple Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.eleclauch_logo),
                        contentDescription = stringResource(R.string.cd_eleclauch_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp)),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = ink,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("studio_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = ink,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Default Home Banner
                item {
                    SimpleGroup(cardBg = cardBg) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onRequestDefaultHome)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("set_default_launcher_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = null,
                                    tint = if (isDefaultHome) Color(0xFF34C759) else accent,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isDefaultHome) stringResource(R.string.already_default_launcher)
                                    else stringResource(R.string.set_default_launcher),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = ink,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                )
                            }
                            if (isDefaultHome) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF34C759),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Liquid Glass
                item {
                    SectionLabel("LIQUID GLASS", inkSub)
                    SimpleGroup(cardBg = cardBg) {
                        SimpleToggleRow(
                            label = "Enable Liquid Glass",
                            checked = settings.liquidGlassEnabled,
                            ink = ink,
                            accent = accent,
                            modifier = Modifier.testTag("master_liquid_glass_switch"),
                            onToggle = { on -> onUpdateSettings { it.copy(liquidGlassEnabled = on) } },
                        )
                        RowDivider(dividerColor)
                        SimpleSliderRow(
                            label = "Refraction",
                            value = settings.refraction,
                            valueText = "${(settings.refraction * 100).toInt()}%",
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onChange = { v -> onUpdateSettings { it.copy(refraction = v) } },
                        )
                        RowDivider(dividerColor)
                        SimpleSliderRow(
                            label = "Dispersion",
                            value = settings.dispersion,
                            valueText = "${(settings.dispersion * 100).toInt()}%",
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onChange = { v -> onUpdateSettings { it.copy(dispersion = v) } },
                        )
                        RowDivider(dividerColor)
                        SimpleSliderRow(
                            label = "Blur",
                            value = settings.blurRadius,
                            valueText = "${(settings.blurRadius * 100).toInt()}%",
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onChange = { v -> onUpdateSettings { it.copy(blurRadius = v) } },
                        )
                        RowDivider(dividerColor)
                        SimpleToggleRow(
                            label = "Tilt Highlight",
                            checked = settings.tiltHighlights,
                            ink = ink,
                            accent = accent,
                            onToggle = { on -> onUpdateSettings { it.copy(tiltHighlights = on) } },
                        )
                    }
                }

                // Wallpaper
                item {
                    val presets = remember {
                        listOf(
                            WallpaperPreset.IOS26_OCEAN to R.drawable.img_wp_ios26_ocean,
                            WallpaperPreset.IOS26_SUNSET to R.drawable.img_wp_ios26_sunset,
                            WallpaperPreset.LIQUID_BLUE to R.drawable.img_wp_apple_wave,
                            WallpaperPreset.TITANIUM to R.drawable.img_wp_apple_titanium,
                            WallpaperPreset.GLASS_BLOOM to R.drawable.img_wp_apple_bloom,
                        )
                    }
                    SectionLabel("WALLPAPER", inkSub)
                    SimpleGroup(cardBg = cardBg) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            presets.forEach { (preset, resId) ->
                                val active = settings.wallpaperPreset == preset
                                Column(
                                    modifier = Modifier
                                        .width(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (active) 2.dp else 1.dp,
                                            color = if (active) accent else dividerColor,
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable { onUpdateSettings { it.copy(wallpaperPreset = preset) } },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Image(
                                        painter = painterResource(resId),
                                        contentDescription = preset.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.70f),
                                    )
                                    Text(
                                        text = preset.label,
                                        fontSize = 11.sp,
                                        color = if (active) accent else inkSub,
                                        maxLines = 1,
                                        modifier = Modifier.padding(vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        RowDivider(dividerColor)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onPickCustomWallpaper)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("pick_wallpaper_button"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = ElecIcons.PhotoLibrary,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Choose from Photos",
                                style = MaterialTheme.typography.bodyLarge.copy(color = accent),
                            )
                        }
                        RowDivider(dividerColor)
                        SimpleToggleRow(
                            label = "Dim Wallpaper",
                            checked = settings.dimWallpaper,
                            ink = ink,
                            accent = accent,
                            onToggle = { on -> onUpdateSettings { it.copy(dimWallpaper = on) } },
                        )
                    }
                }

                // Icons & Animations
                item {
                    SectionLabel("ICONS & ANIMATIONS", inkSub)
                    SimpleGroup(cardBg = cardBg) {
                        ChipRow(
                            label = "Style",
                            options = IconPackStyle.entries.map { it.label to (settings.iconPackStyle == it && settings.externalIconPackPackage == null) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val picked = IconPackStyle.entries[idx]
                                onUpdateSettings {
                                    it.copy(iconPackStyle = picked, externalIconPackPackage = null)
                                }
                            },
                        )
                        if (iconPacks.isNotEmpty()) {
                            RowDivider(dividerColor)
                            ChipRow(
                                label = "Icon Pack",
                                options = iconPacks.map { it.label to (settings.externalIconPackPackage == it.packageName) },
                                ink = ink,
                                inkSub = inkSub,
                                accent = accent,
                                onSelect = { idx ->
                                    val picked = iconPacks[idx]
                                    onUpdateSettings { it.copy(externalIconPackPackage = picked.packageName) }
                                },
                            )
                        }
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Shape",
                            options = IconMaskShape.entries.map { it.label to (settings.iconMaskShape == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val picked = IconMaskShape.entries[idx]
                                onUpdateSettings { it.copy(iconMaskShape = picked) }
                            },
                        )
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Columns",
                            options = listOf(4, 5).map { "$it" to (settings.gridColumns == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val cols = if (idx == 0) 4 else 5
                                onUpdateSettings { it.copy(gridColumns = cols) }
                            },
                        )
                        RowDivider(dividerColor)
                        SimpleSliderRow(
                            label = "Icon Size",
                            value = (settings.iconScale - 0.80f) / 0.40f,
                            valueText = "${(settings.iconScale * 100).toInt()}%",
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onChange = { v -> onUpdateSettings { it.copy(iconScale = 0.80f + v * 0.40f) } },
                        )
                        RowDivider(dividerColor)
                        SimpleToggleRow(
                            label = "Show Labels",
                            checked = settings.showLabels,
                            ink = ink,
                            accent = accent,
                            onToggle = { on -> onUpdateSettings { it.copy(showLabels = on) } },
                        )
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Loop Animation",
                            options = IconLoopAnimation.entries.map { it.label to (settings.iconLoopAnimation == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val picked = IconLoopAnimation.entries[idx]
                                onUpdateSettings { it.copy(iconLoopAnimation = picked) }
                            },
                        )
                        if (settings.iconLoopAnimation != IconLoopAnimation.NONE || settings.iconJiggleEnabled) {
                            RowDivider(dividerColor)
                            SimpleSliderRow(
                                label = "Loop Speed",
                                value = (settings.iconLoopSpeed - 0.4f) / 1.8f,
                                valueText = String.format(Locale.US, "%.1fx", settings.iconLoopSpeed),
                                ink = ink,
                                inkSub = inkSub,
                                accent = accent,
                                onChange = { v -> onUpdateSettings { it.copy(iconLoopSpeed = 0.4f + v * 1.8f) } },
                            )
                        }
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Open Animation",
                            options = IconLaunchAnimation.entries.map { it.label to (settings.iconLaunchAnimation == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val picked = IconLaunchAnimation.entries[idx]
                                onUpdateSettings { it.copy(iconLaunchAnimation = picked) }
                            },
                        )
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Touch Effect",
                            options = IconTouchEffect.entries.map { it.label to (settings.iconTouchEffect == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val picked = IconTouchEffect.entries[idx]
                                onUpdateSettings { it.copy(iconTouchEffect = picked) }
                            },
                        )
                        RowDivider(dividerColor)
                        SimpleToggleRow(
                            label = "Edit Jiggle Motion",
                            checked = settings.iconJiggleEnabled,
                            ink = ink,
                            accent = accent,
                            onToggle = { on -> onUpdateSettings { it.copy(iconJiggleEnabled = on) } },
                        )
                    }
                }

                // Clock & Timer
                item {
                    SectionLabel("CLOCK & TIMER", inkSub)
                    SimpleClockTimerGroup(
                        settings = settings,
                        cardBg = cardBg,
                        ink = ink,
                        inkSub = inkSub,
                        dividerColor = dividerColor,
                        accent = accent,
                        isResumed = isResumed,
                        onUpdateSettings = onUpdateSettings,
                        onStartTimer = onStartTimer,
                        onPauseTimer = onPauseTimer,
                        onResumeTimer = onResumeTimer,
                        onResetTimer = onResetTimer,
                    )
                }

                // Layout & Gestures
                item {
                    SectionLabel("LAYOUT & GESTURES", inkSub)
                    SimpleGroup(cardBg = cardBg) {
                        ChipRow(
                            label = "Device Mode",
                            options = TabletLayoutMode.entries.map { it.label to (settings.tabletLayoutMode == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val picked = TabletLayoutMode.entries[idx]
                                onUpdateSettings { it.copy(tabletLayoutMode = picked) }
                            },
                        )
                        RowDivider(dividerColor)
                        SimpleToggleRow(
                            label = "Show Widgets",
                            checked = settings.showWidgets,
                            ink = ink,
                            accent = accent,
                            onToggle = { on -> onUpdateSettings { it.copy(showWidgets = on) } },
                        )
                        RowDivider(dividerColor)
                        SimpleToggleRow(
                            label = "Liquid Pill Volume",
                            checked = settings.volumeBarEnabled,
                            ink = ink,
                            accent = accent,
                            onToggle = { on -> onUpdateSettings { it.copy(volumeBarEnabled = on) } },
                        )
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Volume Side",
                            options = listOf(VolumePosition.RIGHT, VolumePosition.LEFT).map {
                                it.label to (settings.volumePosition == it)
                            },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val pos = if (idx == 0) VolumePosition.RIGHT else VolumePosition.LEFT
                                onUpdateSettings { it.copy(volumePosition = pos) }
                            },
                        )
                        RowDivider(dividerColor)
                        SimpleToggleRow(
                            label = "Haptics",
                            checked = settings.hapticsEnabled,
                            ink = ink,
                            accent = accent,
                            onToggle = { on -> onUpdateSettings { it.copy(hapticsEnabled = on) } },
                        )
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Swipe Up",
                            options = GestureAction.entries.map { it.label to (settings.gestureSwipeUp == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val act = GestureAction.entries[idx]
                                onUpdateSettings { it.copy(gestureSwipeUp = act) }
                            },
                        )
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Swipe Down",
                            options = GestureAction.entries.map { it.label to (settings.gestureSwipeDown == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val act = GestureAction.entries[idx]
                                onUpdateSettings { it.copy(gestureSwipeDown = act) }
                            },
                        )
                        RowDivider(dividerColor)
                        ChipRow(
                            label = "Double Tap",
                            options = GestureAction.entries.map { it.label to (settings.gestureDoubleTap == it) },
                            ink = ink,
                            inkSub = inkSub,
                            accent = accent,
                            onSelect = { idx ->
                                val act = GestureAction.entries[idx]
                                onUpdateSettings { it.copy(gestureDoubleTap = act) }
                            },
                        )
                        if (settings.hiddenPackages.isNotEmpty()) {
                            RowDivider(dividerColor)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateSettings { it.copy(hiddenPackages = emptySet()) }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Restore Hidden Apps",
                                    style = MaterialTheme.typography.bodyLarge.copy(color = accent),
                                )
                                Text(
                                    text = "${settings.hiddenPackages.size}",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = inkSub),
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SimpleClockTimerGroup(
    settings: LauncherSettings,
    cardBg: Color,
    ink: Color,
    inkSub: Color,
    dividerColor: Color,
    accent: Color,
    isResumed: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onStartTimer: (Int, Int, Int, Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
) {
    val timeZone = remember(settings.clockTimeZone) { settings.clockTimeZone.resolveTimeZone() }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(isResumed) {
        if (!isResumed) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay((1000L - (nowMs % 1000L)).coerceAtLeast(150L))
        }
    }
    val nowDate = remember(nowMs) { Date(nowMs) }
    val liveClockText = remember(nowDate, timeZone, settings.use24HourClock) {
        val pattern = if (settings.use24HourClock) "HH:mm:ss" else "hh:mm:ss a"
        SimpleDateFormat(pattern, Locale.getDefault()).apply {
            this.timeZone = timeZone
        }.format(nowDate)
    }

    var pickDays by remember { mutableIntStateOf(0) }
    var pickHours by remember { mutableIntStateOf(0) }
    var pickMinutes by remember { mutableIntStateOf(5) }
    var pickSeconds by remember { mutableIntStateOf(0) }

    val remainingMs = when {
        settings.timerIsRunning && settings.timerTargetEpochMs > 0L ->
            (settings.timerTargetEpochMs - nowMs).coerceAtLeast(0L)
        settings.timerPausedRemainingMs > 0L -> settings.timerPausedRemainingMs
        else -> 0L
    }
    val hasTimer = remainingMs > 0L || settings.timerIsRunning

    SimpleGroup(cardBg = cardBg) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Live Time", style = MaterialTheme.typography.bodyLarge.copy(color = ink))
            Text(
                text = liveClockText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
        RowDivider(dividerColor)
        ChipRow(
            label = "Timezone",
            options = ClockTimeZoneOption.entries.map { it.label to (settings.clockTimeZone == it) },
            ink = ink,
            inkSub = inkSub,
            accent = accent,
            onSelect = { idx ->
                val tz = ClockTimeZoneOption.entries[idx]
                onUpdateSettings { it.copy(clockTimeZone = tz) }
            },
        )
        RowDivider(dividerColor)
        SimpleToggleRow(
            label = "Show Seconds",
            checked = settings.showClockSeconds,
            ink = ink,
            accent = accent,
            onToggle = { on -> onUpdateSettings { it.copy(showClockSeconds = on) } },
        )
        RowDivider(dividerColor)
        SimpleToggleRow(
            label = "24-Hour Format",
            checked = settings.use24HourClock,
            ink = ink,
            accent = accent,
            onToggle = { on -> onUpdateSettings { it.copy(use24HourClock = on) } },
        )
        RowDivider(dividerColor)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Countdown Timer",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = ink,
                    fontWeight = FontWeight.Medium,
                ),
            )
            if (hasTimer) {
                val totalSec = remainingMs / 1000L
                val d = totalSec / 86_400L
                val h = (totalSec % 86_400L) / 3600L
                val m = (totalSec % 3600L) / 60L
                val s = totalSec % 60L
                Text(
                    text = String.format(Locale.US, "%02dd : %02dh : %02dm : %02ds", d, h, m, s),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = MonoFontFamily,
                        color = ink,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { if (settings.timerIsRunning) onPauseTimer() else onResumeTimer() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = if (settings.timerIsRunning) ElecIcons.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (settings.timerIsRunning) "Pause" else "Resume")
                    }
                    Button(
                        onClick = onResetTimer,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = inkSub.copy(alpha = 0.2f),
                            contentColor = ink,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset")
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SimpleStepper("Days", pickDays, 0..365, ink, inkSub, Modifier.weight(1f)) { pickDays = it }
                    SimpleStepper("Hrs", pickHours, 0..23, ink, inkSub, Modifier.weight(1f)) { pickHours = it }
                    SimpleStepper("Min", pickMinutes, 0..59, ink, inkSub, Modifier.weight(1f)) { pickMinutes = it }
                    SimpleStepper("Sec", pickSeconds, 0..59, ink, inkSub, Modifier.weight(1f)) { pickSeconds = it }
                }
                Button(
                    onClick = { onStartTimer(pickDays, pickHours, pickMinutes, pickSeconds) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_timer_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start Timer")
                }
            }
        }
    }
}

@Composable
private fun SimpleStepper(
    label: String,
    value: Int,
    range: IntRange,
    ink: Color,
    inkSub: Color,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(inkSub.copy(alpha = 0.12f))
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconButton(onClick = { onChange((value + 1).coerceIn(range)) }) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = ink, modifier = Modifier.size(18.dp))
        }
        Text(
            text = String.format(Locale.US, "%02d", value),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                color = ink,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        Text(text = label, fontSize = 11.sp, color = inkSub)
        IconButton(onClick = { onChange((value - 1).coerceIn(range)) }) {
            Icon(ElecIcons.Remove, contentDescription = "Decrease $label", tint = ink, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SectionLabel(title: String, color: Color) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            color = color,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
        ),
        modifier = Modifier.padding(start = 16.dp, bottom = 6.dp),
    )
}

@Composable
private fun SimpleGroup(
    cardBg: Color,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg),
    ) {
        content()
    }
}

@Composable
private fun RowDivider(color: Color) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 16.dp),
        thickness = 0.7.dp,
        color = color,
    )
}

@Composable
private fun SimpleToggleRow(
    label: String,
    checked: Boolean,
    ink: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(color = ink),
        )
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            modifier = modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent,
            ),
        )
    }
}

@Composable
private fun SimpleSliderRow(
    label: String,
    value: Float,
    valueText: String,
    ink: Color,
    inkSub: Color,
    accent: Color,
    onChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(color = ink))
            Text(text = valueText, style = MaterialTheme.typography.bodyMedium.copy(color = inkSub))
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = inkSub.copy(alpha = 0.25f),
            ),
        )
    }
}

@Composable
private fun ChipRow(
    label: String,
    options: List<Pair<String, Boolean>>,
    ink: Color,
    inkSub: Color,
    accent: Color,
    onSelect: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = ink),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEachIndexed { idx, (text, active) ->
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (active) accent else inkSub.copy(alpha = 0.14f)
                        )
                        .clickable { onSelect(idx) }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (active) Color.White else ink,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
