package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GestureAction
import com.example.data.IconToneMode
import com.example.data.InstalledAppInfo
import com.example.data.LauncherSettings
import com.example.data.ReminderItem
import com.example.data.TabletLayoutMode
import com.example.ui.components.AppIconTile
import com.example.ui.components.HomeWidgetsStack
import com.example.ui.components.StretchedGlassClock
import com.example.ui.glass.ElecMotion
import com.example.ui.glass.liquidGlassSurface
import com.example.ui.theme.DisplayFontFamily
import kotlin.math.abs

@Composable
fun HomeScreen(
    apps: List<InstalledAppInfo>,
    reminders: List<ReminderItem>,
    settings: LauncherSettings,
    tintColor: Color,
    isLightWallpaper: Boolean,
    statusToast: String?,
    recessionProgress: Float,
    isCustomizing: Boolean,
    isResumed: Boolean,
    onLaunchApp: (InstalledAppInfo, android.view.View, Rect) -> Unit,
    onLongPressApp: (InstalledAppInfo) -> Unit,
    onToggleReminder: (String) -> Unit,
    onClockStretchCommit: (Float) -> Unit,
    onGesture: (GestureAction) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenStudio: () -> Unit,
    onParallaxChanged: (Float) -> Unit,
) {
    val visibleApps = remember(apps, settings.hiddenPackages) {
        apps.filter { !settings.hiddenPackages.contains(it.packageName) }
    }

    var dragAccumulated by remember { mutableFloatStateOf(0f) }
    var dragStartX by remember { mutableFloatStateOf(0f) }

    val ink = if (isLightWallpaper) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val isLightGlass = when (settings.iconToneMode) {
        IconToneMode.LIGHT -> true
        IconToneMode.DARK -> false
        IconToneMode.AUTO -> isLightWallpaper
    }

    val effectiveShowLabels = settings.showLabels && !settings.largeIcons
    val baseIconScale = settings.iconScale * (if (settings.largeIcons) 1.12f else 1.0f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val pRec = recessionProgress.coerceIn(0f, 1f)
                val recScale = 1f - pRec * 0.07f
                scaleX = recScale
                scaleY = recScale
                alpha = 1f - pRec * 0.28f
            }
            .pointerInput(settings.gestureDoubleTap) {
                detectTapGestures(
                    onDoubleTap = { onGesture(settings.gestureDoubleTap) },
                )
            }
            .pointerInput(settings.gestureSwipeUp, settings.gestureSwipeDown) {
                detectVerticalDragGestures(
                    onDragStart = { startOffset ->
                        dragAccumulated = 0f
                        dragStartX = startOffset.x
                    },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                    },
                    onDragEnd = {
                        when {
                            dragAccumulated < -95f -> onGesture(settings.gestureSwipeUp)
                            dragAccumulated > 95f -> {
                                if (dragStartX > size.width * 0.62f) {
                                    onOpenControlCenter()
                                } else {
                                    onGesture(settings.gestureSwipeDown)
                                }
                            }
                        }
                        dragAccumulated = 0f
                    },
                    onDragCancel = { dragAccumulated = 0f },
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val isTabletMode = when (settings.tabletLayoutMode) {
            TabletLayoutMode.IPAD -> true
            TabletLayoutMode.PHONE -> false
            TabletLayoutMode.AUTO -> maxWidth >= 600.dp
        }
        val columns = if (isTabletMode) 6 else settings.gridColumns.coerceIn(4, 5)
        val dockMax = if (isTabletMode) 6 else 4

        val dockApps = remember(visibleApps, settings.pinnedDockPackages, dockMax) {
            if (settings.pinnedDockPackages.isNotEmpty()) {
                val pinned = settings.pinnedDockPackages.mapNotNull { pkg ->
                    visibleApps.firstOrNull { it.packageName == pkg }
                }
                if (pinned.isNotEmpty()) pinned.take(dockMax) else visibleApps.take(dockMax)
            } else {
                visibleApps.take(dockMax)
            }
        }
        val dockKeys = remember(dockApps) { dockApps.map { it.componentKey }.toSet() }
        val gridApps = remember(visibleApps, dockKeys) {
            visibleApps.filterNot { dockKeys.contains(it.componentKey) }
        }

        val rowsPerFirstPage = if (settings.showWidgets) 3 else 4
        val firstPageCount = columns * rowsPerFirstPage
        val remainingApps = remember(gridApps, firstPageCount) {
            if (gridApps.size > firstPageCount) gridApps.drop(firstPageCount) else emptyList()
        }
        val pages = remember(gridApps, firstPageCount, remainingApps, columns) {
            val list = mutableListOf<List<InstalledAppInfo>>()
            list.add(gridApps.take(firstPageCount))
            if (remainingApps.isNotEmpty()) {
                list.addAll(remainingApps.chunked(columns * 4))
            }
            list
        }

        val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
        LaunchedEffect(pagerState.currentPage, pagerState.currentPageOffsetFraction) {
            val total = (pagerState.pageCount - 1).coerceAtLeast(1).toFloat()
            val progress = ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / total)
                .coerceIn(0f, 1f)
            onParallaxChanged(progress)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isTabletMode) 960.dp else 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(if (isTabletMode) 22.dp else 14.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = ElecMotion.iOSFluid,
                ),
            ) { pageIndex ->
                val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                val pageApps = pages.getOrElse(pageIndex) { emptyList() }
                val baseIconSize = when {
                    isTabletMode -> 64.dp
                    columns == 5 -> 52.dp
                    else -> 60.dp
                }
                val iconSize = (baseIconSize * baseIconScale).coerceAtMost(74.dp)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val absOff = abs(pageOffset).coerceIn(0f, 1f)
                            scaleX = 1f - absOff * 0.04f
                            scaleY = 1f - absOff * 0.04f
                            alpha = 1f - absOff * 0.28f
                        },
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    if (pageIndex == 0) {
                        if (settings.showWidgets) {
                            HomeWidgetsStack(
                                reminders = reminders,
                                iconPackStyle = settings.iconPackStyle,
                                tintColor = tintColor,
                                isLightGlass = isLightGlass,
                                showLabels = effectiveShowLabels,
                                isLightWallpaper = isLightWallpaper,
                                isTabletMode = isTabletMode,
                                clockTimeZone = settings.clockTimeZone,
                                use24HourClock = settings.use24HourClock,
                                showClockSeconds = settings.showClockSeconds,
                                isResumed = isResumed,
                                onToggleReminder = onToggleReminder,
                                onOpenClock = onOpenStudio,
                                onOpenCalendar = onOpenControlCenter,
                            )
                        } else {
                            StretchedGlassClock(
                                stretchFactor = settings.clockStretchFactor,
                                isLightWallpaper = isLightWallpaper,
                                hapticsEnabled = settings.hapticsEnabled,
                                isResumed = isResumed,
                                onStretchCommit = onClockStretchCommit,
                                onTap = onOpenControlCenter,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isTabletMode) 28.dp else 16.dp),
                        verticalArrangement = Arrangement.spacedBy(if (effectiveShowLabels) 16.dp else 22.dp),
                    ) {
                        val rowChunks = pageApps.chunked(columns)
                        rowChunks.forEachIndexed { rowIdx, rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                rowItems.forEachIndexed { colIdx, app ->
                                    AppIconTile(
                                        app = app,
                                        iconSize = iconSize,
                                        iconPackStyle = settings.iconPackStyle,
                                        toneMode = settings.iconToneMode,
                                        tintColor = tintColor,
                                        maskShape = settings.iconMaskShape,
                                        showLabel = effectiveShowLabels,
                                        isLightWallpaper = isLightWallpaper,
                                        hapticsEnabled = settings.hapticsEnabled,
                                        loopAnimation = settings.iconLoopAnimation,
                                        loopSpeed = settings.iconLoopSpeed,
                                        touchEffect = settings.iconTouchEffect,
                                        jiggleEnabled = settings.iconJiggleEnabled || isCustomizing,
                                        isResumed = isResumed,
                                        phaseSeed = pageIndex * 24 + rowIdx * columns + colIdx,
                                        onClick = { view, bounds -> onLaunchApp(app, view, bounds) },
                                        onLongClick = { onLongPressApp(app) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat((columns - rowItems.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = statusToast != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                if (statusToast != null) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .liquidGlassSurface(
                                cornerRadius = 18.dp,
                                strokeAlpha = 0.45f,
                                fastGlass = true,
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = statusToast,
                            style = MaterialTheme.typography.labelLarge.copy(color = ink),
                        )
                    }
                }
            }

            if (!isCustomizing) {
                Row(
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .testTag("home_search_pill")
                        .liquidGlassSurface(
                            cornerRadius = 18.dp,
                            tintOverride = if (isLightGlass) Color(0xFFEAF3FF) else Color(0xFF1A2232),
                            tintAlphaOverride = if (isLightGlass) 0.30f else 0.42f,
                            refractionMultiplier = 1.1f,
                            blurMixOverride = 0.56f,
                            strokeAlpha = 0.54f,
                        )
                        .clickable(onClick = onOpenSearch)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = ink.copy(alpha = 0.90f),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DisplayFontFamily,
                            color = ink.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }

            AnimatedVisibility(
                visible = dockApps.isNotEmpty() && !isCustomizing,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .then(
                            if (isTabletMode) Modifier.widthIn(min = 380.dp, max = 660.dp)
                            else Modifier.fillMaxWidth()
                        )
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                        .liquidGlassSurface(
                            cornerRadius = 36.dp,
                            tintOverride = if (isLightGlass) Color(0xFFEAF3FF) else Color(0xFF18191D),
                            tintAlphaOverride = if (isLightGlass) 0.28f else 0.44f,
                            refractionMultiplier = 1.32f,
                            blurMixOverride = 0.56f,
                            strokeAlpha = 0.58f,
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        dockApps.forEachIndexed { idx, app ->
                            AppIconTile(
                                app = app,
                                iconSize = ((if (isTabletMode) 60 else 56) * settings.iconScale).dp,
                                iconPackStyle = settings.iconPackStyle,
                                toneMode = settings.iconToneMode,
                                tintColor = tintColor,
                                maskShape = settings.iconMaskShape,
                                showLabel = false,
                                isLightWallpaper = isLightWallpaper,
                                hapticsEnabled = settings.hapticsEnabled,
                                loopAnimation = settings.iconLoopAnimation,
                                loopSpeed = settings.iconLoopSpeed,
                                touchEffect = settings.iconTouchEffect,
                                jiggleEnabled = settings.iconJiggleEnabled,
                                isResumed = isResumed,
                                phaseSeed = idx + 100,
                                onClick = { view, bounds -> onLaunchApp(app, view, bounds) },
                                onLongClick = { onLongPressApp(app) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
