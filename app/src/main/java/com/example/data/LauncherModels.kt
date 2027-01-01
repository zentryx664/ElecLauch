package com.example.data

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import java.util.TimeZone

enum class WallpaperPreset(
    val id: String,
    val label: String,
    val isLight: Boolean,
) {
    IOS26_OCEAN("ios26_ocean", "Ocean", false),
    IOS26_SUNSET("ios26_sunset", "Sunset", false),
    TITANIUM("titanium", "Titanium", false),
    LIQUID_BLUE("liquid_blue", "Wave", false),
    GLASS_BLOOM("glass_bloom", "Bloom", true),
    CUSTOM("custom", "Photo", false);

    companion object {
        fun fromId(id: String?): WallpaperPreset = entries.firstOrNull { it.id == id } ?: IOS26_OCEAN
    }
}

enum class TabletLayoutMode(
    val id: String,
    val label: String,
) {
    AUTO("auto", "Auto"),
    PHONE("phone", "Phone"),
    IPAD("ipad", "iPad");

    companion object {
        fun fromId(id: String?): TabletLayoutMode = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class VolumeBarStyle(
    val id: String,
    val label: String,
) {
    LIQUID_PILL("liquid_pill", "Liquid Pill");

    companion object {
        fun fromId(id: String?): VolumeBarStyle = LIQUID_PILL
    }
}

enum class VolumePosition(val id: String, val label: String) {
    RIGHT("right", "Right"),
    LEFT("left", "Left"),
    TOP("top", "Top");

    companion object {
        fun fromId(id: String?): VolumePosition = entries.firstOrNull { it.id == id } ?: RIGHT
    }
}

enum class IconPackStyle(
    val id: String,
    val label: String,
) {
    SYSTEM("system", "Default"),
    FROSTED_DARK("frosted_dark", "Dark"),
    LIQUID_GLASS("liquid_glass", "Clear"),
    ELECTRIC_TINT("electric_tint", "Tinted");

    companion object {
        fun fromId(id: String?): IconPackStyle = entries.firstOrNull { it.id == id } ?: LIQUID_GLASS
    }
}

enum class IconToneMode(val id: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    AUTO("auto", "Auto");

    companion object {
        fun fromId(id: String?): IconToneMode = entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

enum class IconMaskShape(val id: String, val label: String) {
    SQUIRCLE("squircle", "Squircle"),
    CIRCLE("circle", "Circle"),
    ROUNDED("rounded", "Rounded"),
    TEARDROP("teardrop", "Drop");

    companion object {
        fun fromId(id: String?): IconMaskShape = entries.firstOrNull { it.id == id } ?: SQUIRCLE
    }
}

enum class IconLoopAnimation(val id: String, val label: String) {
    NONE("none", "None"),
    BREATHE("breathe", "Breathe"),
    SHIMMER("shimmer", "Shimmer"),
    FLOAT("float", "Float"),
    PULSE_GLOW("pulse_glow", "Pulse Glow");

    companion object {
        fun fromId(id: String?): IconLoopAnimation = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class IconLaunchAnimation(val id: String, val label: String) {
    IOS_ZOOM("ios_zoom", "iOS Zoom"),
    SPRING_POP("spring_pop", "Spring Pop"),
    FLUID_MORPH("fluid_morph", "Fluid Morph"),
    SLIDE_FLOAT("slide_float", "Slide Float");

    companion object {
        fun fromId(id: String?): IconLaunchAnimation = entries.firstOrNull { it.id == id } ?: IOS_ZOOM
    }
}

enum class IconTouchEffect(val id: String, val label: String) {
    SQUISH("squish", "Squish"),
    BOUNCE("bounce", "Bounce"),
    GLASS_RIPPLE("glass_ripple", "Ripple");

    companion object {
        fun fromId(id: String?): IconTouchEffect = entries.firstOrNull { it.id == id } ?: SQUISH
    }
}

enum class ClockTimeZoneOption(
    val id: String,
    val label: String,
    val zoneId: String?,
) {
    SYSTEM("system", "Auto", null),
    IST("ist", "IST", "Asia/Kolkata"),
    UTC("utc", "UTC", "UTC"),
    EST("est", "EST", "America/New_York"),
    PST("pst", "PST", "America/Los_Angeles"),
    GMT("gmt", "GMT", "Europe/London"),
    CET("cet", "CET", "Europe/Berlin"),
    GST("gst", "GST", "Asia/Dubai"),
    JST("jst", "JST", "Asia/Tokyo"),
    AEST("aest", "AEST", "Australia/Sydney");

    fun resolveTimeZone(): TimeZone =
        if (zoneId != null) TimeZone.getTimeZone(zoneId) else TimeZone.getDefault()

    companion object {
        fun fromId(id: String?): ClockTimeZoneOption = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class GestureAction(val id: String, val label: String) {
    APP_DRAWER("app_drawer", "App Library"),
    SPOTLIGHT("spotlight", "Spotlight"),
    CONTROL_PANEL("control_panel", "Control Center"),
    VOLUME_HUD("volume_hud", "Volume Bar"),
    CUSTOMIZE("customize", "Customize"),
    SETTINGS("settings", "Studio"),
    TOGGLE_GLASS("toggle_glass", "Toggle Glass"),
    NONE("none", "Off");

    companion object {
        fun fromId(id: String?, fallback: GestureAction): GestureAction =
            entries.firstOrNull { it.id == id } ?: fallback
    }
}

@Immutable
data class ReminderItem(
    val id: String,
    val title: String,
    val done: Boolean = false,
)

@Immutable
data class LauncherSettings(
    val liquidGlassEnabled: Boolean = true,
    val refraction: Float = 0.80f,
    val dispersion: Float = 0.66f,
    val blurRadius: Float = 0.54f,
    val tiltHighlights: Boolean = true,
    val clockStretchFactor: Float = 1.62f,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.IOS26_OCEAN,
    val customWallpaperUri: String? = null,
    val dimWallpaper: Boolean = false,
    val tabletLayoutMode: TabletLayoutMode = TabletLayoutMode.AUTO,
    val volumeBarEnabled: Boolean = true,
    val volumeBarStyle: VolumeBarStyle = VolumeBarStyle.LIQUID_PILL,
    val volumePosition: VolumePosition = VolumePosition.RIGHT,
    val iconPackStyle: IconPackStyle = IconPackStyle.SYSTEM,
    val iconToneMode: IconToneMode = IconToneMode.LIGHT,
    val tintHue: Float = 205f,
    val largeIcons: Boolean = false,
    val externalIconPackPackage: String? = null,
    val iconMaskShape: IconMaskShape = IconMaskShape.SQUIRCLE,
    val iconLoopAnimation: IconLoopAnimation = IconLoopAnimation.NONE,
    val iconLoopSpeed: Float = 1.0f,
    val iconLaunchAnimation: IconLaunchAnimation = IconLaunchAnimation.IOS_ZOOM,
    val iconTouchEffect: IconTouchEffect = IconTouchEffect.SQUISH,
    val iconJiggleEnabled: Boolean = false,
    val gridColumns: Int = 4,
    val showLabels: Boolean = true,
    val iconScale: Float = 1.0f,
    val hapticsEnabled: Boolean = true,
    val showWidgets: Boolean = true,
    val clockTimeZone: ClockTimeZoneOption = ClockTimeZoneOption.SYSTEM,
    val showClockSeconds: Boolean = true,
    val use24HourClock: Boolean = false,
    val timerDurationMs: Long = 0L,
    val timerTargetEpochMs: Long = 0L,
    val timerPausedRemainingMs: Long = 0L,
    val timerIsRunning: Boolean = false,
    val gestureSwipeUp: GestureAction = GestureAction.APP_DRAWER,
    val gestureSwipeDown: GestureAction = GestureAction.SPOTLIGHT,
    val gestureDoubleTap: GestureAction = GestureAction.SPOTLIGHT,
    val pinnedDockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val doneReminderIds: Set<String> = emptySet(),
)

@Immutable
data class InstalledAppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iconBitmap: Bitmap? = null,
    val isElecLauch: Boolean = false,
) {
    val componentKey: String get() = "$packageName/$activityName"
}

@Immutable
data class IconPackInfo(
    val packageName: String,
    val label: String,
    val previewBitmap: Bitmap? = null,
)

@Immutable
data class VolumeState(
    val media: Float = 0.6f,
    val ring: Float = 0.7f,
    val notification: Float = 0.5f,
    val alarm: Float = 0.8f,
    val mediaMuted: Boolean = false,
    val activeStreamLabel: String = "Media",
    val activeStreamIcon: String = "media",
)
