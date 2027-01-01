package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InstalledAppInfo
import com.example.data.LauncherSettings
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MintSignal
import com.example.ui.theme.PrismViolet
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AppLibraryOverlay(
    visible: Boolean,
    apps: List<InstalledAppInfo>,
    settings: LauncherSettings,
    searchQuery: String,
    isLightWallpaper: Boolean,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (InstalledAppInfo, android.view.View, Rect) -> Unit,
    onLongPressApp: (InstalledAppInfo) -> Unit,
    onRefresh: () -> Unit,
    onClose: () -> Unit,
) {
    if (visible) {
        BackHandler { onClose() }
    }

    val scope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }

    val filtered = remember(apps, searchQuery, settings.hiddenPackages) {
        val visibleApps = apps.filter { !settings.hiddenPackages.contains(it.packageName) || searchQuery.isNotBlank() }
        if (searchQuery.isBlank()) visibleApps
        else visibleApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val inkSub = if (isLightWallpaper) Color(0x990F172A) else Color(0x99E2E8F0)

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = ElecMotion.iOSOffsetSpring,
            initialOffsetY = { it / 3 },
        ) + fadeIn(animationSpec = ElecMotion.iOSSnappy),
        exit = slideOutVertically(
            animationSpec = ElecMotion.iOSOffsetSpring,
            targetOffsetY = { it / 2 },
        ) + fadeOut(animationSpec = ElecMotion.iOSSnappy),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isLightWallpaper) Color(0x45F8FAFC) else Color(0x66050812)
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .liquidGlassSurface(
                        cornerRadius = 34.dp,
                        blurMixOverride = 0.88f,
                        tintAlphaOverride = if (isLightWallpaper) 0.42f else 0.52f,
                        refractionMultiplier = 0.9f,
                        strokeAlpha = 0.52f,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                // Interruption-capable drag-to-dismiss handle zone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, drag ->
                                    scope.launch {
                                        val next = (dragOffsetY.value + drag).coerceAtLeast(-24f)
                                        dragOffsetY.snapTo(next)
                                    }
                                },
                                onDragEnd = {
                                    if (dragOffsetY.value > 110f) {
                                        onClose()
                                    }
                                    scope.launch {
                                        dragOffsetY.animateTo(0f, ElecMotion.iOSBalanced)
                                    }
                                },
                                onDragCancel = {
                                    scope.launch { dragOffsetY.animateTo(0f, ElecMotion.iOSBalanced) }
                                },
                            )
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(ink.copy(alpha = 0.30f)),
                    )
                }

                // Minimal header (no noisy subtitle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Library",
                        style = MaterialTheme.typography.headlineMedium.copy(color = ink),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("drawer_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh",
                                tint = ink,
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("drawer_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = ink,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                GlassSearchField(
                    query = searchQuery,
                    onQueryChange = onSearchChange,
                    isLight = isLightWallpaper,
                    autoFocus = false,
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = inkSub,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(settings.gridColumns),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(filtered, key = { it.componentKey }) { app ->
                            AppIconTile(
                                app = app,
                                iconSize = (56 * settings.iconScale).dp,
                                iconPackStyle = settings.iconPackStyle,
                                maskShape = settings.iconMaskShape,
                                showLabel = true,
                                isLightWallpaper = isLightWallpaper,
                                hapticsEnabled = settings.hapticsEnabled,
                                onClick = { view, bounds -> onLaunchApp(app, view, bounds) },
                                onLongClick = { onLongPressApp(app) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpotlightSearchOverlay(
    visible: Boolean,
    apps: List<InstalledAppInfo>,
    settings: LauncherSettings,
    searchQuery: String,
    isLightWallpaper: Boolean,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (InstalledAppInfo, android.view.View, Rect) -> Unit,
    onToggleGlass: () -> Unit,
    onOpenVolume: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
) {
    if (visible) {
        BackHandler { onClose() }
    }

    val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)

    val matches = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) apps.take(8)
        else apps.filter { it.label.contains(searchQuery, ignoreCase = true) }.take(12)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = ElecMotion.iOSSnappy) +
            scaleIn(initialScale = 0.92f, animationSpec = ElecMotion.iOSBouncy),
        exit = fadeOut(animationSpec = ElecMotion.iOSSnappy) +
            scaleOut(targetScale = 0.94f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(onClick = onClose)
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .liquidGlassSurface(
                        cornerRadius = 32.dp,
                        blurMixOverride = 0.92f,
                        tintAlphaOverride = if (isLightWallpaper) 0.50f else 0.58f,
                        strokeAlpha = 0.54f,
                    )
                    .clickable(enabled = false) { }
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        GlassSearchField(
                            query = searchQuery,
                            onQueryChange = onSearchChange,
                            isLight = isLightWallpaper,
                            autoFocus = true,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("spotlight_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = ink,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Icon-first quick actions row (no noisy text!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionIconPill(
                        icon = ElecIcons.AutoAwesome,
                        active = settings.liquidGlassEnabled,
                        accent = ElectricCyan,
                        ink = ink,
                        contentDesc = "Toggle Liquid Glass",
                        onClick = onToggleGlass,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("spotlight_toggle_glass"),
                    )
                    QuickActionIconPill(
                        icon = ElecIcons.VolumeUp,
                        active = false,
                        accent = MintSignal,
                        ink = ink,
                        contentDesc = "Volume",
                        onClick = {
                            onClose()
                            onOpenVolume()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("spotlight_open_volume"),
                    )
                    QuickActionIconPill(
                        icon = ElecIcons.Tune,
                        active = false,
                        accent = PrismViolet,
                        ink = ink,
                        contentDesc = "Studio",
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("spotlight_open_studio"),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                ) {
                    items(matches, key = { it.componentKey }) { app ->
                        AppIconTile(
                            app = app,
                            iconSize = 54.dp,
                            iconPackStyle = settings.iconPackStyle,
                            maskShape = settings.iconMaskShape,
                            showLabel = false,
                            isLightWallpaper = isLightWallpaper,
                            hapticsEnabled = settings.hapticsEnabled,
                            onClick = { view, bounds ->
                                onClose()
                                onLaunchApp(app, view, bounds)
                            },
                            onLongClick = {},
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionIconPill(
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    ink: Color,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (active) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (active) accent else ink,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun GlassSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    isLight: Boolean,
    autoFocus: Boolean,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val ink = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val inkHint = if (isLight) Color(0x700F172A) else Color(0x70E2E8F0)

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (isLight) Color(0x220F172A) else Color(0x22FFFFFF))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = inkHint,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.bodyLarge.copy(color = inkHint),
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = ink),
                cursorBrush = SolidColor(ElectricCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
                    .focusRequester(focusRequester),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = inkHint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun AppContextMenuOverlay(
    app: InstalledAppInfo?,
    isPinnedInDock: Boolean,
    isLightWallpaper: Boolean,
    onPinToggle: (InstalledAppInfo) -> Unit,
    onAppInfo: (InstalledAppInfo) -> Unit,
    onHide: (InstalledAppInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = app != null,
        enter = fadeIn(animationSpec = ElecMotion.iOSSnappy) +
            scaleIn(initialScale = 0.86f, animationSpec = ElecMotion.iOSBouncy),
        exit = fadeOut(animationSpec = ElecMotion.iOSSnappy) +
            scaleOut(targetScale = 0.90f),
    ) {
        val current = app ?: return@AnimatedVisibility
        val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.34f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .width(236.dp)
                    .liquidGlassSurface(
                        cornerRadius = 28.dp,
                        blurMixOverride = 0.92f,
                        tintAlphaOverride = if (isLightWallpaper) 0.56f else 0.62f,
                        strokeAlpha = 0.52f,
                    )
                    .clickable(enabled = false) { }
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = current.label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = ink,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
                ContextMenuRow(
                    label = if (isPinnedInDock) "Unpin" else "Pin to Dock",
                    icon = ElecIcons.PushPin,
                    tint = ElectricCyan,
                    ink = ink,
                    onClick = { onPinToggle(current) },
                )
                ContextMenuRow(
                    label = "Info",
                    icon = Icons.Rounded.Info,
                    tint = ink,
                    ink = ink,
                    onClick = { onAppInfo(current) },
                )
                if (!current.isElecLauch) {
                    ContextMenuRow(
                        label = "Hide",
                        icon = ElecIcons.VisibilityOff,
                        tint = Color(0xFFFB7185),
                        ink = ink,
                        onClick = { onHide(current) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    ink: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge.copy(color = ink))
    }
}
