package com.example

import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DefaultLauncherHelper
import com.example.data.IconLaunchAnimation
import com.example.data.InstalledAppInfo
import com.example.ui.ActiveOverlay
import com.example.ui.ElecLauncherViewModel
import com.example.ui.components.AppLibraryOverlay
import com.example.ui.components.ControlCenterOverlay
import com.example.ui.components.CustomizeBottomSheet
import com.example.ui.components.ElecIcons
import com.example.ui.components.SpotlightSearchOverlay
import com.example.ui.components.VolumeHudOverlay
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.FluidAppTransitionState
import com.example.ui.glass.LiquidGlassState
import com.example.ui.glass.ProvideLiquidGlassState
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.glass.rememberGlassLightDirection
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StudioSettingsScreen
import com.example.ui.theme.ElecLauchTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ElecLauncherViewModel by viewModels()
    private var onResumeSignal by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            ElecLauchApp(
                viewModel = viewModel,
                resumeSignal = onResumeSignal,
                onUpdateSystemBars = { isLight ->
                    val style = if (isLight) {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    } else {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                },
            )
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onHostPaused()
    }

    override fun onResume() {
        super.onResume()
        onResumeSignal++
        viewModel.refreshDefaultHomeStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.closeOverlay()
            viewModel.dismissMenus()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (viewModel.onHardwareVolumeKey(AudioManager.ADJUST_RAISE)) true
                else super.onKeyDown(keyCode, event)
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (viewModel.onHardwareVolumeKey(AudioManager.ADJUST_LOWER)) true
                else super.onKeyDown(keyCode, event)
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}

@Composable
private fun ElecLauchApp(
    viewModel: ElecLauncherViewModel,
    resumeSignal: Int,
    onUpdateSystemBars: (Boolean) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Strict foreground gate: pauses ALL loops, tickers, and sensors when another app opens.
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var rootSize by remember { mutableStateOf(Size.Zero) }
    // Stored as State<Float> so horizontal paging updates graphicsLayer & AGSL draw pass directly
    // with ZERO root recomposition!
    val parallaxOffsetPxState = remember { mutableFloatStateOf(0f) }

    val fluidTransition = remember(scope) { FluidAppTransitionState(scope) }

    LaunchedEffect(resumeSignal) {
        fluidTransition.settleOnResume()
    }

    LaunchedEffect(state.activeOverlay) {
        if (state.activeOverlay == ActiveOverlay.STUDIO_SETTINGS) {
            fluidTransition.launchInternal(fluidTransition.originRect)
        } else if (!fluidTransition.isAnimatingExternal && fluidTransition.progress.value > 0f) {
            fluidTransition.closeInternal()
        }
    }

    val overlayRecessionTarget = when {
        state.activeOverlay != ActiveOverlay.NONE &&
            state.activeOverlay != ActiveOverlay.CUSTOMIZE -> 1f
        else -> 0f
    }
    val overlayRecession by animateFloatAsState(
        targetValue = overlayRecessionTarget,
        animationSpec = ElecMotion.iOSFluid,
        label = "home_recession",
    )
    val effectiveRecession = maxOf(overlayRecession, fluidTransition.progress.value)

    // Keep as State<Offset> — NEVER read `.value` here so tilt never triggers tree recomposition!
    val lightDirState = rememberGlassLightDirection(
        enabled = isResumed && state.settings.liquidGlassEnabled && state.settings.tiltHighlights,
    )

    val tintColor = remember(state.settings.tintHue) {
        Color.hsv(state.settings.tintHue.coerceIn(0f, 360f), 0.56f, 0.78f)
    }

    LaunchedEffect(state.isLightWallpaper) {
        onUpdateSystemBars(state.isLightWallpaper)
    }

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.setCustomWallpaper(uri)
        }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshDefaultHomeStatus()
    }

    val maxParallaxPx = remember(rootSize.width) {
        (rootSize.width * 0.04f).coerceAtLeast(0f)
    }

    val glassState = remember(
        state.settings.liquidGlassEnabled,
        state.settings.refraction,
        state.settings.dispersion,
        state.settings.blurRadius,
        state.settings.tiltHighlights,
        state.isLightWallpaper,
        state.sharpWallpaper,
        state.blurredWallpaper,
        rootSize,
    ) {
        LiquidGlassState(
            enabled = state.settings.liquidGlassEnabled,
            refraction = state.settings.refraction,
            dispersion = state.settings.dispersion,
            blurRadius = state.settings.blurRadius,
            tiltHighlights = state.settings.tiltHighlights,
            isLightBackdrop = state.isLightWallpaper,
            sharpBitmap = state.sharpWallpaper,
            blurredBitmap = state.blurredWallpaper,
            rootSize = rootSize,
            parallaxOffsetPxState = parallaxOffsetPxState,
            lightDirectionState = lightDirState,
        )
    }

    val launchWithFluidMorph: (InstalledAppInfo, android.view.View, Rect) -> Unit =
        { app, view, bounds ->
            if (app.isElecLauch) {
                fluidTransition.launchInternal(bounds)
                viewModel.openOverlay(ActiveOverlay.STUDIO_SETTINGS)
            } else {
                fluidTransition.playExternalLaunch(bounds) {
                    viewModel.launchApp(app, view)
                }
            }
        }

    ElecLauchTheme(darkTheme = !state.isLightWallpaper) {
        ProvideLiquidGlassState(state = glassState) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0908))
                    .onSizeChanged {
                        rootSize = Size(it.width.toFloat(), it.height.toFloat())
                    },
            ) {
                // Full-bleed Wallpaper with GPU-only depth & parallax transform
                val wp = state.sharpWallpaper
                if (wp != null) {
                    Image(
                        bitmap = wp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val depth = 1.08f + effectiveRecession * 0.04f
                                scaleX = depth
                                scaleY = depth
                                translationX = -parallaxOffsetPxState.floatValue
                            },
                    )
                }

                if (state.settings.dimWallpaper) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.36f)),
                    )
                }

                HomeScreen(
                    apps = state.installedApps,
                    reminders = state.reminders,
                    settings = state.settings,
                    tintColor = tintColor,
                    isLightWallpaper = state.isLightWallpaper,
                    statusToast = state.statusToast,
                    recessionProgress = effectiveRecession,
                    isCustomizing = state.activeOverlay == ActiveOverlay.CUSTOMIZE,
                    isResumed = isResumed,
                    onLaunchApp = launchWithFluidMorph,
                    onLongPressApp = viewModel::openAppContextMenu,
                    onToggleReminder = viewModel::toggleReminder,
                    onClockStretchCommit = viewModel::setClockStretch,
                    onGesture = viewModel::performGesture,
                    onOpenSearch = { viewModel.openOverlay(ActiveOverlay.SPOTLIGHT) },
                    onOpenControlCenter = { viewModel.openOverlay(ActiveOverlay.CONTROL_PANEL) },
                    onOpenStudio = {
                        fluidTransition.launchInternal(
                            Rect(
                                left = rootSize.width * 0.8f,
                                top = rootSize.height * 0.06f,
                                right = rootSize.width * 0.94f,
                                bottom = rootSize.height * 0.12f,
                            )
                        )
                        viewModel.openOverlay(ActiveOverlay.STUDIO_SETTINGS)
                    },
                    onParallaxChanged = { frac ->
                        parallaxOffsetPxState.floatValue = (frac - 0.5f) * 2f * maxParallaxPx
                    },
                )

                // Held App quick-action pill
                val heldApp = state.selectedAppForMenu
                AnimatedVisibility(
                    visible = state.activeOverlay == ActiveOverlay.CUSTOMIZE && heldApp != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    if (heldApp != null) {
                        val pinned = state.settings.pinnedDockPackages.contains(heldApp.packageName)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(top = 60.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Row(
                                modifier = Modifier
                                    .liquidGlassSurface(
                                        cornerRadius = 24.dp,
                                        strokeAlpha = 0.52f,
                                        blurMixOverride = 0.85f,
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = heldApp.label,
                                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .clickable { viewModel.togglePinToDock(heldApp) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = ElecIcons.PushPin,
                                        contentDescription = if (pinned) "Unpin" else "Pin",
                                        tint = if (pinned) Color(0xFF64D2FF) else Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .clickable { viewModel.openAppInfo(heldApp) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = "Info",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                if (!heldApp.isElecLauch) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable { viewModel.toggleHideApp(heldApp) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = ElecIcons.VisibilityOff,
                                            contentDescription = "Hide",
                                            tint = Color(0xFFFB7185),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                CustomizeBottomSheet(
                    visible = state.activeOverlay == ActiveOverlay.CUSTOMIZE,
                    settings = state.settings,
                    tintColor = tintColor,
                    isLightWallpaper = state.isLightWallpaper,
                    onToggleDim = {
                        viewModel.updateSettings { it.copy(dimWallpaper = !it.dimWallpaper) }
                    },
                    onToggleLargeIcons = {
                        viewModel.updateSettings { it.copy(largeIcons = !it.largeIcons) }
                    },
                    onSelectStyle = { style ->
                        viewModel.updateSettings {
                            it.copy(iconPackStyle = style, externalIconPackPackage = null)
                        }
                    },
                    onSelectTone = { tone ->
                        viewModel.updateSettings { it.copy(iconToneMode = tone) }
                    },
                    onChangeTintHue = { hue ->
                        viewModel.updateSettings { it.copy(tintHue = hue) }
                    },
                    onDismiss = viewModel::closeOverlay,
                )

                AppLibraryOverlay(
                    visible = state.activeOverlay == ActiveOverlay.APP_DRAWER,
                    apps = state.installedApps,
                    settings = state.settings,
                    searchQuery = state.searchQuery,
                    isLightWallpaper = state.isLightWallpaper,
                    onSearchChange = viewModel::setSearchQuery,
                    onLaunchApp = launchWithFluidMorph,
                    onLongPressApp = viewModel::openAppContextMenu,
                    onRefresh = { viewModel.refreshApps() },
                    onClose = viewModel::closeOverlay,
                )

                SpotlightSearchOverlay(
                    visible = state.activeOverlay == ActiveOverlay.SPOTLIGHT,
                    apps = state.installedApps,
                    settings = state.settings,
                    searchQuery = state.searchQuery,
                    isLightWallpaper = state.isLightWallpaper,
                    onSearchChange = viewModel::setSearchQuery,
                    onLaunchApp = launchWithFluidMorph,
                    onToggleGlass = {
                        viewModel.updateSettings {
                            it.copy(liquidGlassEnabled = !it.liquidGlassEnabled)
                        }
                    },
                    onOpenVolume = { viewModel.showVolumeHud(expanded = false) },
                    onOpenSettings = { viewModel.openOverlay(ActiveOverlay.STUDIO_SETTINGS) },
                    onClose = viewModel::closeOverlay,
                )

                ControlCenterOverlay(
                    visible = state.activeOverlay == ActiveOverlay.CONTROL_PANEL,
                    settings = state.settings,
                    volumeState = state.volumeState,
                    isLightWallpaper = state.isLightWallpaper,
                    onSetStreamVolume = viewModel::setStreamVolume,
                    onToggleMute = viewModel::toggleMediaMute,
                    onToggleGlass = {
                        viewModel.updateSettings {
                            it.copy(liquidGlassEnabled = !it.liquidGlassEnabled)
                        }
                    },
                    onToggleHaptics = {
                        viewModel.updateSettings {
                            it.copy(hapticsEnabled = !it.hapticsEnabled)
                        }
                    },
                    onOpenStudio = { viewModel.openOverlay(ActiveOverlay.STUDIO_SETTINGS) },
                    onOpenSearch = { viewModel.openOverlay(ActiveOverlay.SPOTLIGHT) },
                    onClose = viewModel::closeOverlay,
                )

                // Creamy Liquid Icon-Origin Zoom Container for Settings
                val studioProgress = fluidTransition.progress.value
                val showStudio = state.activeOverlay == ActiveOverlay.STUDIO_SETTINGS ||
                    (!fluidTransition.isAnimatingExternal && studioProgress > 0.01f)
                if (showStudio) {
                    val oRect = fluidTransition.originRect
                    val originX = if (rootSize.width > 1f && !oRect.isEmpty) {
                        (oRect.center.x / rootSize.width).coerceIn(0.05f, 0.95f)
                    } else 0.5f
                    val originY = if (rootSize.height > 1f && !oRect.isEmpty) {
                        (oRect.center.y / rootSize.height).coerceIn(0.05f, 0.95f)
                    } else 0.5f
                    val cornerDp = ((1f - studioProgress) * 44f).coerceAtLeast(0f).dp

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                when (state.settings.iconLaunchAnimation) {
                                    IconLaunchAnimation.SLIDE_FLOAT -> {
                                        translationY = (1f - studioProgress) * size.height * 0.14f
                                        scaleX = 0.95f + 0.05f * studioProgress
                                        scaleY = 0.95f + 0.05f * studioProgress
                                    }
                                    IconLaunchAnimation.SPRING_POP -> {
                                        val s = 0.78f + 0.22f * studioProgress.coerceIn(0f, 1.06f)
                                        scaleX = s
                                        scaleY = s
                                    }
                                    else -> {
                                        val s = 0.18f + 0.82f * studioProgress.coerceIn(0f, 1.06f)
                                        scaleX = s
                                        scaleY = s
                                        transformOrigin = TransformOrigin(originX, originY)
                                    }
                                }
                                alpha = (studioProgress * 1.35f).coerceIn(0f, 1f)
                                shape = RoundedCornerShape(cornerDp)
                                clip = cornerDp > 0.5.dp
                            },
                    ) {
                        StudioSettingsScreen(
                            settings = state.settings,
                            iconPacks = state.iconPacks,
                            isDefaultHome = state.isDefaultHome,
                            isLightWallpaper = state.isLightWallpaper,
                            isResumed = isResumed,
                            onUpdateSettings = viewModel::updateSettings,
                            onStartTimer = viewModel::startTimer,
                            onPauseTimer = viewModel::pauseTimer,
                            onResumeTimer = viewModel::resumeTimer,
                            onResetTimer = viewModel::resetTimer,
                            onPickCustomWallpaper = {
                                wallpaperPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRequestDefaultHome = {
                                val roleIntent = DefaultLauncherHelper.createRoleRequestIntent(context)
                                if (roleIntent != null) {
                                    roleLauncher.launch(roleIntent)
                                } else {
                                    DefaultLauncherHelper.openHomeSettings(context)
                                }
                            },
                            onClose = {
                                fluidTransition.closeInternal {
                                    viewModel.closeOverlay()
                                }
                            },
                        )
                    }
                }

                // External App Launch Liquid Glass Pulse
                if (fluidTransition.isAnimatingExternal && studioProgress > 0.02f) {
                    val oRect = fluidTransition.originRect
                    val originX = if (rootSize.width > 1f && !oRect.isEmpty) {
                        (oRect.center.x / rootSize.width).coerceIn(0.05f, 0.95f)
                    } else 0.5f
                    val originY = if (rootSize.height > 1f && !oRect.isEmpty) {
                        (oRect.center.y / rootSize.height).coerceIn(0.05f, 0.95f)
                    } else 0.5f
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val s = 0.22f + 0.80f * studioProgress
                                scaleX = s
                                scaleY = s
                                transformOrigin = TransformOrigin(originX, originY)
                                alpha = (studioProgress * 0.58f).coerceIn(0f, 0.58f)
                                shape = RoundedCornerShape(((1f - studioProgress) * 44f).coerceAtLeast(0f).dp)
                                clip = true
                            }
                            .background(
                                if (state.isLightWallpaper) Color.White.copy(alpha = 0.72f)
                                else Color(0xFF0A1020).copy(alpha = 0.78f)
                            ),
                    )
                }

                VolumeHudOverlay(
                    visible = state.isVolumeHudVisible,
                    expanded = state.isVolumeHudExpanded,
                    volumeState = state.volumeState,
                    settings = state.settings,
                    isLightWallpaper = state.isLightWallpaper,
                    onSetStreamVolume = viewModel::setStreamVolume,
                    onToggleMute = viewModel::toggleMediaMute,
                    onToggleExpanded = viewModel::toggleVolumeExpanded,
                    onDismiss = viewModel::hideVolumeHud,
                )
            }
        }
    }
}
