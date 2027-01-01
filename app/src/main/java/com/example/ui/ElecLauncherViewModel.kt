package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.net.Uri
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppRepository
import com.example.data.DefaultLauncherHelper
import com.example.data.GestureAction
import com.example.data.IconPackInfo
import com.example.data.InstalledAppInfo
import com.example.data.LauncherSettings
import com.example.data.ReminderItem
import com.example.data.SettingsRepository
import com.example.data.TabletLayoutMode
import com.example.data.VolumeController
import com.example.data.VolumeState
import com.example.data.WallpaperPreset
import com.example.ui.glass.createBlurredBackdropBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ActiveOverlay {
    NONE,
    APP_DRAWER,
    SPOTLIGHT,
    CONTROL_PANEL,
    CUSTOMIZE,
    STUDIO_SETTINGS,
}

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val settingsLoaded: Boolean = false,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val iconPacks: List<IconPackInfo> = emptyList(),
    val reminders: List<ReminderItem> = listOf(
        ReminderItem("1", "Sweep garage", false),
        ReminderItem("2", "Organize pantry", false),
        ReminderItem("3", "Plan dinner party", false),
    ),
    val isLoadingApps: Boolean = true,
    val sharpWallpaper: Bitmap? = null,
    val blurredWallpaper: Bitmap? = null,
    val isLightWallpaper: Boolean = false,
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val volumeState: VolumeState = VolumeState(),
    val isVolumeHudVisible: Boolean = false,
    val isVolumeHudExpanded: Boolean = false,
    val isDefaultHome: Boolean = false,
    val searchQuery: String = "",
    val selectedAppForMenu: InstalledAppInfo? = null,
    val statusToast: String? = null,
)

class ElecLauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val settingsRepository = SettingsRepository(appContext)
    private val appRepository = AppRepository(appContext)
    private val volumeController = VolumeController(appContext)

    private val baseReminders = listOf(
        ReminderItem("1", "Sweep garage", false),
        ReminderItem("2", "Organize pantry", false),
        ReminderItem("3", "Plan dinner party", false),
    )

    private val _uiState = MutableStateFlow(
        LauncherUiState(
            volumeState = volumeController.readState(),
            isDefaultHome = DefaultLauncherHelper.isDefaultHome(appContext),
        )
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var volumeHideJob: Job? = null
    private var toastJob: Job? = null
    private var lastLoadedIconPack: String? = "__init__"
    private var lastWallpaperKey: String = "__init__"

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                val updatedReminders = baseReminders.map { r ->
                    r.copy(done = settings.doneReminderIds.contains(r.id))
                }
                _uiState.update { state ->
                    state.copy(
                        settings = settings,
                        settingsLoaded = true,
                        reminders = updatedReminders,
                    )
                }

                val wpKey = "${settings.wallpaperPreset.id}:${settings.customWallpaperUri ?: ""}"
                if (wpKey != lastWallpaperKey) {
                    lastWallpaperKey = wpKey
                    loadWallpaperBitmaps(settings.wallpaperPreset, settings.customWallpaperUri)
                }

                if (settings.externalIconPackPackage != lastLoadedIconPack) {
                    lastLoadedIconPack = settings.externalIconPackPackage
                    refreshApps(settings.externalIconPackPackage)
                }
            }
        }

        viewModelScope.launch {
            val packs = appRepository.loadInstalledIconPacks()
            _uiState.update { it.copy(iconPacks = packs) }
        }
    }

    /**
     * Cancels transient UI timers when user leaves ElecLauch to open another app,
     * keeping background CPU usage at zero.
     */
    fun onHostPaused() {
        volumeHideJob?.cancel()
        toastJob?.cancel()
    }

    fun refreshDefaultHomeStatus() {
        _uiState.update {
            it.copy(
                isDefaultHome = DefaultLauncherHelper.isDefaultHome(appContext),
                volumeState = volumeController.readState(),
            )
        }
    }

    fun refreshApps(externalPack: String? = _uiState.value.settings.externalIconPackPackage) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = appRepository.loadInstalledApps(externalPack)
            _uiState.update {
                it.copy(
                    installedApps = apps,
                    isLoadingApps = false,
                )
            }
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }

    fun toggleReminder(id: String) {
        updateSettings { current ->
            val next = current.doneReminderIds.toMutableSet()
            if (next.contains(id)) next.remove(id) else next.add(id)
            current.copy(doneReminderIds = next)
        }
    }

    fun startTimer(days: Int, hours: Int, minutes: Int, seconds: Int) {
        val totalMs = (days.coerceAtLeast(0).toLong() * 86_400_000L) +
            (hours.coerceAtLeast(0).toLong() * 3_600_000L) +
            (minutes.coerceAtLeast(0).toLong() * 60_000L) +
            (seconds.coerceAtLeast(0).toLong() * 1_000L)
        if (totalMs <= 0L) return
        val target = System.currentTimeMillis() + totalMs
        updateSettings {
            it.copy(
                timerDurationMs = totalMs,
                timerTargetEpochMs = target,
                timerPausedRemainingMs = 0L,
                timerIsRunning = true,
            )
        }
        showToast("Timer started")
    }

    fun pauseTimer() {
        val s = _uiState.value.settings
        if (!s.timerIsRunning) return
        val rem = (s.timerTargetEpochMs - System.currentTimeMillis()).coerceAtLeast(0L)
        updateSettings {
            it.copy(
                timerPausedRemainingMs = rem,
                timerTargetEpochMs = 0L,
                timerIsRunning = false,
            )
        }
    }

    fun resumeTimer() {
        val s = _uiState.value.settings
        if (s.timerIsRunning || s.timerPausedRemainingMs <= 0L) return
        val target = System.currentTimeMillis() + s.timerPausedRemainingMs
        updateSettings {
            it.copy(
                timerTargetEpochMs = target,
                timerPausedRemainingMs = 0L,
                timerIsRunning = true,
            )
        }
    }

    fun resetTimer() {
        updateSettings {
            it.copy(
                timerDurationMs = 0L,
                timerTargetEpochMs = 0L,
                timerPausedRemainingMs = 0L,
                timerIsRunning = false,
            )
        }
    }

    fun setClockStretch(factor: Float) {
        updateSettings { it.copy(clockStretchFactor = factor.coerceIn(1.0f, 1.95f)) }
    }

    fun launchApp(app: InstalledAppInfo, sourceView: View? = null) {
        if (app.isElecLauch) {
            openOverlay(ActiveOverlay.STUDIO_SETTINGS)
            return
        }
        dismissMenus()
        appRepository.launchApp(app, sourceView)
    }

    fun openAppInfo(app: InstalledAppInfo) {
        dismissMenus()
        appRepository.openAppInfo(app.packageName)
    }

    fun togglePinToDock(app: InstalledAppInfo) {
        val pkg = app.packageName
        updateSettings { current ->
            val list = current.pinnedDockPackages.toMutableList()
            if (list.contains(pkg)) {
                list.remove(pkg)
                showToast("Unpinned")
            } else {
                val maxPins = if (current.tabletLayoutMode == TabletLayoutMode.IPAD) 6 else 4
                if (list.size >= maxPins) list.removeAt(0)
                list.add(pkg)
                showToast("Pinned")
            }
            current.copy(pinnedDockPackages = list)
        }
        _uiState.update { it.copy(selectedAppForMenu = null) }
    }

    fun toggleHideApp(app: InstalledAppInfo) {
        if (app.isElecLauch) return
        val pkg = app.packageName
        updateSettings { current ->
            val next = current.hiddenPackages.toMutableSet()
            if (next.contains(pkg)) next.remove(pkg) else next.add(pkg)
            current.copy(hiddenPackages = next)
        }
        _uiState.update { it.copy(selectedAppForMenu = null) }
    }

    fun openAppContextMenu(app: InstalledAppInfo) {
        _uiState.update {
            it.copy(
                selectedAppForMenu = app,
                activeOverlay = ActiveOverlay.CUSTOMIZE,
            )
        }
    }

    fun dismissMenus() {
        _uiState.update { it.copy(selectedAppForMenu = null) }
    }

    fun openOverlay(overlay: ActiveOverlay) {
        _uiState.update {
            it.copy(
                activeOverlay = overlay,
                searchQuery = if (overlay == ActiveOverlay.NONE) "" else it.searchQuery,
                selectedAppForMenu = if (overlay == ActiveOverlay.CUSTOMIZE) it.selectedAppForMenu else null,
            )
        }
    }

    fun closeOverlay() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.NONE,
                searchQuery = "",
                selectedAppForMenu = null,
            )
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun performGesture(action: GestureAction) {
        when (action) {
            GestureAction.APP_DRAWER -> openOverlay(ActiveOverlay.APP_DRAWER)
            GestureAction.SPOTLIGHT -> openOverlay(ActiveOverlay.SPOTLIGHT)
            GestureAction.CONTROL_PANEL -> openOverlay(ActiveOverlay.CONTROL_PANEL)
            GestureAction.VOLUME_HUD -> showVolumeHud(expanded = false)
            GestureAction.CUSTOMIZE -> openOverlay(ActiveOverlay.CUSTOMIZE)
            GestureAction.SETTINGS -> openOverlay(ActiveOverlay.STUDIO_SETTINGS)
            GestureAction.TOGGLE_GLASS -> {
                val next = !_uiState.value.settings.liquidGlassEnabled
                updateSettings { it.copy(liquidGlassEnabled = next) }
            }
            GestureAction.NONE -> Unit
        }
    }

    fun onHardwareVolumeKey(direction: Int): Boolean {
        if (!_uiState.value.settings.volumeBarEnabled) return false
        val updated = volumeController.adjustStream(AudioManager.STREAM_MUSIC, direction)
        _uiState.update {
            it.copy(
                volumeState = updated,
                isVolumeHudVisible = true,
            )
        }
        scheduleVolumeAutoHide()
        return true
    }

    fun showVolumeHud(expanded: Boolean = false) {
        val fresh = volumeController.readState()
        _uiState.update {
            it.copy(
                volumeState = fresh,
                isVolumeHudVisible = true,
                isVolumeHudExpanded = expanded,
            )
        }
        scheduleVolumeAutoHide(if (expanded) 6500L else 3600L)
    }

    fun toggleVolumeExpanded() {
        val next = !_uiState.value.isVolumeHudExpanded
        _uiState.update { it.copy(isVolumeHudExpanded = next) }
        scheduleVolumeAutoHide(if (next) 7500L else 3600L)
    }

    fun hideVolumeHud() {
        volumeHideJob?.cancel()
        _uiState.update { it.copy(isVolumeHudVisible = false, isVolumeHudExpanded = false) }
    }

    fun setStreamVolume(streamType: Int, fraction: Float) {
        val updated = volumeController.setStreamFraction(streamType, fraction)
        _uiState.update { it.copy(volumeState = updated) }
        scheduleVolumeAutoHide(if (_uiState.value.isVolumeHudExpanded) 7500L else 3800L)
    }

    fun toggleMediaMute() {
        val updated = volumeController.toggleMediaMute()
        _uiState.update { it.copy(volumeState = updated) }
        scheduleVolumeAutoHide()
    }

    fun setCustomWallpaper(uri: Uri) {
        updateSettings {
            it.copy(
                wallpaperPreset = WallpaperPreset.CUSTOM,
                customWallpaperUri = uri.toString(),
            )
        }
        showToast("Wallpaper saved")
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(statusToast = message) }
        toastJob = viewModelScope.launch {
            delay(1800L)
            _uiState.update { it.copy(statusToast = null) }
        }
    }

    private fun scheduleVolumeAutoHide(durationMs: Long = 3600L) {
        volumeHideJob?.cancel()
        volumeHideJob = viewModelScope.launch {
            delay(durationMs)
            _uiState.update { it.copy(isVolumeHudVisible = false, isVolumeHudExpanded = false) }
        }
    }

    private fun loadWallpaperBitmaps(preset: WallpaperPreset, customUri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val decoded = loadPresetBitmap(preset, customUri)
            if (decoded != null) {
                val blurred = createBlurredBackdropBitmap(decoded, scaleFactor = 0.16f, radius = 10)
                val isLight = if (preset == WallpaperPreset.CUSTOM) {
                    estimateIsLightBitmap(decoded)
                } else {
                    preset.isLight
                }
                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            sharpWallpaper = decoded,
                            blurredWallpaper = blurred,
                            isLightWallpaper = isLight,
                        )
                    }
                }
            }
        }
    }

    private fun loadPresetBitmap(preset: WallpaperPreset, customUri: String?): Bitmap? {
        return if (preset == WallpaperPreset.CUSTOM && !customUri.isNullOrBlank()) {
            decodeSampledFromUri(Uri.parse(customUri))
        } else {
            val resId = when (preset) {
                WallpaperPreset.IOS26_OCEAN -> R.drawable.img_wp_ios26_ocean
                WallpaperPreset.IOS26_SUNSET -> R.drawable.img_wp_ios26_sunset
                WallpaperPreset.TITANIUM -> R.drawable.img_wp_apple_titanium
                WallpaperPreset.GLASS_BLOOM -> R.drawable.img_wp_apple_bloom
                else -> R.drawable.img_wp_apple_wave
            }
            decodeSampledFromRes(resId)
        }
    }

    private fun decodeSampledFromRes(resId: Int): Bitmap? = runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(appContext.resources, resId, opts)
        opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, 1080, 1920)
        opts.inJustDecodeBounds = false
        // RGB_565 cuts wallpaper RAM in half with zero alpha needed
        opts.inPreferredConfig = Bitmap.Config.RGB_565
        BitmapFactory.decodeResource(appContext.resources, resId, opts)
    }.getOrNull()

    private fun decodeSampledFromUri(uri: Uri): Bitmap? = runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOpts)
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, 1080, 1920)
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        appContext.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }.getOrNull()

    private fun calculateInSampleSize(w: Int, h: Int, reqW: Int, reqH: Int): Int {
        var inSampleSize = 1
        if (h > reqH || w > reqW) {
            val halfH = h / 2
            val halfW = w / 2
            while (halfH / inSampleSize >= reqH && halfW / inSampleSize >= reqW) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun estimateIsLightBitmap(bitmap: Bitmap): Boolean {
        val sampleW = 12
        val sampleH = 12
        val small = Bitmap.createScaledBitmap(bitmap, sampleW, sampleH, true)
        var totalLuma = 0f
        var count = 0
        for (y in 0 until sampleH) {
            for (x in 0 until sampleW) {
                val p = small.getPixel(x, y)
                val r = ((p shr 16) and 0xFF) / 255f
                val g = ((p shr 8) and 0xFF) / 255f
                val b = (p and 0xFF) / 255f
                totalLuma += 0.2126f * r + 0.7152f * g + 0.0722f * b
                count++
            }
        }
        if (small != bitmap) small.recycle()
        return (totalLuma / count.coerceAtLeast(1)) > 0.62f
    }
}
