package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.elecDataStore by preferencesDataStore(name = "eleclauch_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val GLASS_ENABLED = booleanPreferencesKey("glass_enabled")
        val REFRACTION = floatPreferencesKey("refraction")
        val DISPERSION = floatPreferencesKey("dispersion")
        val BLUR_RADIUS = floatPreferencesKey("blur_radius")
        val TILT_HIGHLIGHTS = booleanPreferencesKey("tilt_highlights")
        val CLOCK_STRETCH = floatPreferencesKey("clock_stretch")
        val WALLPAPER = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val DIM_WALLPAPER = booleanPreferencesKey("dim_wallpaper")
        val TABLET_MODE = stringPreferencesKey("tablet_layout_mode")
        val VOLUME_ENABLED = booleanPreferencesKey("volume_enabled")
        val VOLUME_POS = stringPreferencesKey("volume_pos")
        val ICON_PACK_STYLE = stringPreferencesKey("icon_pack_style")
        val ICON_TONE_MODE = stringPreferencesKey("icon_tone_mode")
        val TINT_HUE = floatPreferencesKey("tint_hue")
        val LARGE_ICONS = booleanPreferencesKey("large_icons")
        val EXTERNAL_ICON_PACK = stringPreferencesKey("external_icon_pack")
        val ICON_MASK = stringPreferencesKey("icon_mask")
        val ICON_LOOP_ANIM = stringPreferencesKey("icon_loop_anim")
        val ICON_LOOP_SPEED = floatPreferencesKey("icon_loop_speed")
        val ICON_LAUNCH_ANIM = stringPreferencesKey("icon_launch_anim")
        val ICON_TOUCH_EFFECT = stringPreferencesKey("icon_touch_effect")
        val ICON_JIGGLE = booleanPreferencesKey("icon_jiggle")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val ICON_SCALE = floatPreferencesKey("icon_scale")
        val HAPTICS = booleanPreferencesKey("haptics")
        val SHOW_WIDGETS = booleanPreferencesKey("show_widgets")
        val CLOCK_TIMEZONE = stringPreferencesKey("clock_timezone")
        val SHOW_CLOCK_SECONDS = booleanPreferencesKey("show_clock_seconds")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val TIMER_DURATION_MS = longPreferencesKey("timer_duration_ms")
        val TIMER_TARGET_EPOCH_MS = longPreferencesKey("timer_target_epoch_ms")
        val TIMER_PAUSED_MS = longPreferencesKey("timer_paused_remaining_ms")
        val TIMER_RUNNING = booleanPreferencesKey("timer_is_running")
        val GESTURE_UP = stringPreferencesKey("gesture_up")
        val GESTURE_DOWN = stringPreferencesKey("gesture_down")
        val GESTURE_DOUBLE_TAP = stringPreferencesKey("gesture_double_tap")
        val DOCK_PACKAGES = stringPreferencesKey("dock_packages")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val DONE_REMINDERS = stringSetPreferencesKey("done_reminders")
    }

    val settingsFlow: Flow<LauncherSettings> = context.elecDataStore.data.map { mapPrefs(it) }

    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        context.elecDataStore.edit { prefs ->
            val current = mapPrefs(prefs)
            val next = transform(current)
            prefs[Keys.GLASS_ENABLED] = next.liquidGlassEnabled
            prefs[Keys.REFRACTION] = next.refraction
            prefs[Keys.DISPERSION] = next.dispersion
            prefs[Keys.BLUR_RADIUS] = next.blurRadius
            prefs[Keys.TILT_HIGHLIGHTS] = next.tiltHighlights
            prefs[Keys.CLOCK_STRETCH] = next.clockStretchFactor
            prefs[Keys.WALLPAPER] = next.wallpaperPreset.id
            if (next.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.DIM_WALLPAPER] = next.dimWallpaper
            prefs[Keys.TABLET_MODE] = next.tabletLayoutMode.id
            prefs[Keys.VOLUME_ENABLED] = next.volumeBarEnabled
            prefs[Keys.VOLUME_POS] = next.volumePosition.id
            prefs[Keys.ICON_PACK_STYLE] = next.iconPackStyle.id
            prefs[Keys.ICON_TONE_MODE] = next.iconToneMode.id
            prefs[Keys.TINT_HUE] = next.tintHue
            prefs[Keys.LARGE_ICONS] = next.largeIcons
            if (next.externalIconPackPackage != null) {
                prefs[Keys.EXTERNAL_ICON_PACK] = next.externalIconPackPackage
            } else {
                prefs.remove(Keys.EXTERNAL_ICON_PACK)
            }
            prefs[Keys.ICON_MASK] = next.iconMaskShape.id
            prefs[Keys.ICON_LOOP_ANIM] = next.iconLoopAnimation.id
            prefs[Keys.ICON_LOOP_SPEED] = next.iconLoopSpeed
            prefs[Keys.ICON_LAUNCH_ANIM] = next.iconLaunchAnimation.id
            prefs[Keys.ICON_TOUCH_EFFECT] = next.iconTouchEffect.id
            prefs[Keys.ICON_JIGGLE] = next.iconJiggleEnabled
            prefs[Keys.GRID_COLUMNS] = next.gridColumns
            prefs[Keys.SHOW_LABELS] = next.showLabels
            prefs[Keys.ICON_SCALE] = next.iconScale
            prefs[Keys.HAPTICS] = next.hapticsEnabled
            prefs[Keys.SHOW_WIDGETS] = next.showWidgets
            prefs[Keys.CLOCK_TIMEZONE] = next.clockTimeZone.id
            prefs[Keys.SHOW_CLOCK_SECONDS] = next.showClockSeconds
            prefs[Keys.USE_24H_CLOCK] = next.use24HourClock
            prefs[Keys.TIMER_DURATION_MS] = next.timerDurationMs
            prefs[Keys.TIMER_TARGET_EPOCH_MS] = next.timerTargetEpochMs
            prefs[Keys.TIMER_PAUSED_MS] = next.timerPausedRemainingMs
            prefs[Keys.TIMER_RUNNING] = next.timerIsRunning
            prefs[Keys.GESTURE_UP] = next.gestureSwipeUp.id
            prefs[Keys.GESTURE_DOWN] = next.gestureSwipeDown.id
            prefs[Keys.GESTURE_DOUBLE_TAP] = next.gestureDoubleTap.id
            prefs[Keys.DOCK_PACKAGES] = next.pinnedDockPackages.joinToString(",")
            prefs[Keys.HIDDEN_PACKAGES] = next.hiddenPackages
            prefs[Keys.DONE_REMINDERS] = next.doneReminderIds
        }
    }

    private fun mapPrefs(prefs: Preferences): LauncherSettings = LauncherSettings(
        liquidGlassEnabled = prefs[Keys.GLASS_ENABLED] ?: true,
        refraction = prefs[Keys.REFRACTION] ?: 0.80f,
        dispersion = prefs[Keys.DISPERSION] ?: 0.66f,
        blurRadius = prefs[Keys.BLUR_RADIUS] ?: 0.54f,
        tiltHighlights = prefs[Keys.TILT_HIGHLIGHTS] ?: true,
        clockStretchFactor = (prefs[Keys.CLOCK_STRETCH] ?: 1.62f).coerceIn(1.0f, 1.95f),
        wallpaperPreset = WallpaperPreset.fromId(prefs[Keys.WALLPAPER]),
        customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
        dimWallpaper = prefs[Keys.DIM_WALLPAPER] ?: false,
        tabletLayoutMode = TabletLayoutMode.fromId(prefs[Keys.TABLET_MODE]),
        volumeBarEnabled = prefs[Keys.VOLUME_ENABLED] ?: true,
        volumeBarStyle = VolumeBarStyle.LIQUID_PILL,
        volumePosition = VolumePosition.fromId(prefs[Keys.VOLUME_POS]),
        iconPackStyle = prefs[Keys.ICON_PACK_STYLE]?.let { IconPackStyle.fromId(it) }
            ?: IconPackStyle.SYSTEM,
        iconToneMode = IconToneMode.fromId(prefs[Keys.ICON_TONE_MODE]),
        tintHue = prefs[Keys.TINT_HUE] ?: 205f,
        largeIcons = prefs[Keys.LARGE_ICONS] ?: false,
        externalIconPackPackage = prefs[Keys.EXTERNAL_ICON_PACK],
        iconMaskShape = IconMaskShape.fromId(prefs[Keys.ICON_MASK]),
        iconLoopAnimation = IconLoopAnimation.fromId(prefs[Keys.ICON_LOOP_ANIM]),
        iconLoopSpeed = (prefs[Keys.ICON_LOOP_SPEED] ?: 1.0f).coerceIn(0.4f, 2.2f),
        iconLaunchAnimation = IconLaunchAnimation.fromId(prefs[Keys.ICON_LAUNCH_ANIM]),
        iconTouchEffect = IconTouchEffect.fromId(prefs[Keys.ICON_TOUCH_EFFECT]),
        iconJiggleEnabled = prefs[Keys.ICON_JIGGLE] ?: false,
        gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 6),
        showLabels = prefs[Keys.SHOW_LABELS] ?: true,
        iconScale = (prefs[Keys.ICON_SCALE] ?: 1.0f).coerceIn(0.80f, 1.20f),
        hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
        showWidgets = prefs[Keys.SHOW_WIDGETS] ?: true,
        clockTimeZone = ClockTimeZoneOption.fromId(prefs[Keys.CLOCK_TIMEZONE]),
        showClockSeconds = prefs[Keys.SHOW_CLOCK_SECONDS] ?: true,
        use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
        timerDurationMs = (prefs[Keys.TIMER_DURATION_MS] ?: 0L).coerceAtLeast(0L),
        timerTargetEpochMs = (prefs[Keys.TIMER_TARGET_EPOCH_MS] ?: 0L).coerceAtLeast(0L),
        timerPausedRemainingMs = (prefs[Keys.TIMER_PAUSED_MS] ?: 0L).coerceAtLeast(0L),
        timerIsRunning = prefs[Keys.TIMER_RUNNING] ?: false,
        gestureSwipeUp = GestureAction.fromId(prefs[Keys.GESTURE_UP], GestureAction.APP_DRAWER),
        gestureSwipeDown = GestureAction.fromId(prefs[Keys.GESTURE_DOWN], GestureAction.SPOTLIGHT),
        gestureDoubleTap = GestureAction.fromId(prefs[Keys.GESTURE_DOUBLE_TAP], GestureAction.SPOTLIGHT),
        pinnedDockPackages = prefs[Keys.DOCK_PACKAGES]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            .orEmpty(),
        hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
        doneReminderIds = prefs[Keys.DONE_REMINDERS] ?: emptySet(),
    )
}
