package com.josephaizawa.expressivenotifications.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.josephaizawa.expressivenotifications.ExpressiveApp
import com.josephaizawa.expressivenotifications.R
import com.josephaizawa.expressivenotifications.data.AppInfo
import com.josephaizawa.expressivenotifications.data.ThreadGrouper
import com.josephaizawa.expressivenotifications.ui.components.GlossyBluePill
import com.josephaizawa.expressivenotifications.ui.components.LiquidBackdrop
import com.josephaizawa.expressivenotifications.ui.components.LiquidNavCapsule
import com.josephaizawa.expressivenotifications.ui.components.tactileClickable
import com.josephaizawa.expressivenotifications.ui.screens.AppsScreen
import com.josephaizawa.expressivenotifications.ui.screens.HistoryScreen
import com.josephaizawa.expressivenotifications.ui.screens.SettingsScreen
import com.josephaizawa.expressivenotifications.ui.screens.isIgnoringBatteryOptimizations
import com.josephaizawa.expressivenotifications.ui.theme.LiquidTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppTab(val label: String, val icon: ImageVector) {
    History("History", Icons.Rounded.Notifications),
    Apps("Apps", Icons.AutoMirrored.Rounded.List),
    Settings("Settings", Icons.Rounded.Settings),
}

/**
 * Keeps a tab composed in memory for instant zero-lag switching while skipping
 * placement (draw + touch hit-testing) once its fade reaches zero.
 */
@Composable
private fun KeepAliveTabSlot(
    isSelected: Boolean,
    reduceMotion: Boolean,
    content: @Composable () -> Unit,
) {
    val alpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 60 else if (isSelected) 120 else 90,
            easing = FastOutSlowInEasing,
        ),
        label = "tab_alpha",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (isSelected || reduceMotion) 0f else 12f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "tab_offset",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (isSelected) 1f else 0f)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                if (!isSelected && alpha <= 0.01f) {
                    layout(0, 0) {}
                } else {
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
            }
            .graphicsLayer {
                this.alpha = alpha
                translationY = offsetY
            },
    ) {
        content()
    }
}

@Composable
fun MainScreen(app: ExpressiveApp) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = LiquidTheme.colors
    val readability = LiquidTheme.readability

    var currentTab by rememberSaveable { mutableStateOf(AppTab.History) }
    var expandedThreadKey by rememberSaveable { mutableStateOf<String?>(null) }
    var hasAccess by remember { mutableStateOf(ExpressiveApp.isNotificationAccessGranted(context)) }
    var isIgnoringBatteryOpt by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
    var welcomeDone by rememberSaveable { mutableStateOf(readability.reduceMotion) }

    var installedApps by remember {
        mutableStateOf<List<AppInfo>>(app.installedAppsProvider.getCachedApps().orEmpty())
    }
    var appsLoading by remember {
        mutableStateOf(app.installedAppsProvider.getCachedApps() == null)
    }

    LaunchedEffect(Unit) {
        if (appsLoading) {
            val loaded = withContext(Dispatchers.IO) {
                app.installedAppsProvider.loadInstalledApps()
            }
            installedApps = loaded
            appsLoading = false
        }
    }

    val historyListState = rememberLazyListState()
    val appsListState = rememberLazyListState()
    val settingsScrollState = rememberScrollState()

    val records by app.repository.records.collectAsState()
    val allThreads = remember(records) { ThreadGrouper.groupIntoThreads(records) }
    val selectedPackages by app.preferencesStore.selectedPackages.collectAsState()
    val showSystemApps by app.preferencesStore.showSystemApps.collectAsState()
    val themeMode by app.preferencesStore.themeMode.collectAsState()
    val recordPeople by app.preferencesStore.recordPeople.collectAsState()
    val recordGroups by app.preferencesStore.recordGroups.collectAsState()
    val recordChannels by app.preferencesStore.recordChannels.collectAsState()
    val recordOther by app.preferencesStore.recordOther.collectAsState()

    BackHandler(enabled = expandedThreadKey != null || currentTab != AppTab.History) {
        if (expandedThreadKey != null) {
            expandedThreadKey = null
        } else {
            currentTab = AppTab.History
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasAccess = ExpressiveApp.isNotificationAccessGranted(context)
                isIgnoringBatteryOpt = isIgnoringBatteryOptimizations(context)
                ExpressiveApp.requestListenerRebindIfAllowed(context)
                app.preferencesStore.refreshFromDisk()
                app.repository.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openAccessSettings = {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        Unit
    }

    val openBatterySettings = {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }
        Unit
    }

    LiquidBackdrop {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
        ) {
            // Centered responsive max width for tablets/foldables/landscape
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
            ) {
                // Keep all 3 tabs pre-composed for instant frame-1 switching
                KeepAliveTabSlot(
                    isSelected = currentTab == AppTab.History,
                    reduceMotion = readability.reduceMotion,
                ) {
                    HistoryScreen(
                        allThreads = allThreads,
                        hasRecords = records.isNotEmpty(),
                        selectedPackageCount = selectedPackages.size,
                        hasNotificationAccess = hasAccess,
                        expandedThreadKey = expandedThreadKey,
                        listState = historyListState,
                        appsProvider = app.installedAppsProvider,
                        onExpandThread = { expandedThreadKey = it },
                        onOpenNotificationAccessSettings = openAccessSettings,
                        onGoToAppsTab = {
                            expandedThreadKey = null
                            currentTab = AppTab.Apps
                        },
                        onDeleteRecord = { id -> app.repository.deleteRecord(id) },
                        onDeleteThread = { pkg, key -> app.repository.deleteThread(pkg, key) },
                        onDeleteByPackage = { pkg -> app.repository.deleteByPackage(pkg) },
                        onClearAll = { app.repository.clearAll() },
                    )
                }

                KeepAliveTabSlot(
                    isSelected = currentTab == AppTab.Apps,
                    reduceMotion = readability.reduceMotion,
                ) {
                    AppsScreen(
                        allApps = installedApps,
                        isLoading = appsLoading,
                        selectedPackages = selectedPackages,
                        showSystemApps = showSystemApps,
                        listState = appsListState,
                        appsProvider = app.installedAppsProvider,
                        onTogglePackage = { pkg, selected ->
                            app.preferencesStore.setPackageSelected(pkg, selected)
                        },
                        onToggleShowSystemApps = { show ->
                            app.preferencesStore.setShowSystemApps(show)
                        },
                    )
                }

                KeepAliveTabSlot(
                    isSelected = currentTab == AppTab.Settings,
                    reduceMotion = readability.reduceMotion,
                ) {
                    SettingsScreen(
                        themeMode = themeMode,
                        readability = readability,
                        hasNotificationAccess = hasAccess,
                        isIgnoringBatteryOpt = isIgnoringBatteryOpt,
                        recordPeople = recordPeople,
                        recordGroups = recordGroups,
                        recordChannels = recordChannels,
                        recordOther = recordOther,
                        records = records,
                        selectedCount = selectedPackages.size,
                        scrollState = settingsScrollState,
                        appsProvider = app.installedAppsProvider,
                        onSelectThemeMode = { mode -> app.preferencesStore.setThemeMode(mode) },
                        onSelectTextSize = { scale -> app.preferencesStore.setTextSize(scale) },
                        onToggleHighContrast = { enabled -> app.preferencesStore.setHighContrast(enabled) },
                        onToggleBoldText = { enabled -> app.preferencesStore.setBoldText(enabled) },
                        onToggleReduceTransparency = { enabled -> app.preferencesStore.setReduceTransparency(enabled) },
                        onToggleReduceMotion = { enabled -> app.preferencesStore.setReduceMotion(enabled) },
                        onToggleRecordType = { type, enabled -> app.preferencesStore.setRecordType(type, enabled) },
                        onOpenNotificationAccessSettings = openAccessSettings,
                        onOpenBatterySettings = openBatterySettings,
                        onDeleteByPackage = { pkg -> app.repository.deleteByPackage(pkg) },
                        onClearAll = { app.repository.clearAll() },
                    )
                }

                // Floating Liquid Glass Capsule Bottom Navigation
                if (expandedThreadKey == null) {
                    LiquidNavCapsule(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .zIndex(2f)
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val tabContent: @Composable () -> Unit = {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            tint = if (selected) Color.White else palette.muted,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White else palette.muted,
                                        )
                                    }
                                }
                                if (selected) {
                                    GlossyBluePill(
                                        modifier = Modifier.weight(1f),
                                        pressedScale = 0.91f,
                                        onClick = {
                                            expandedThreadKey = null
                                            currentTab = tab
                                        },
                                    ) {
                                        tabContent()
                                    }
                                } else {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .tactileClickable(pressedScale = 0.91f) {
                                                expandedThreadKey = null
                                                currentTab = tab
                                            },
                                    ) {
                                        tabContent()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Readable ~2.35s welcome animation on cold app launch
        if (!welcomeDone) {
            WelcomeOverlay(
                onFinished = { welcomeDone = true },
            )
        }
    }
}

@Composable
private fun WelcomeOverlay(
    onFinished: () -> Unit,
) {
    val palette = LiquidTheme.colors
    val overlayAlpha = remember { Animatable(1f) }
    val iconScale = remember { Animatable(0.84f) }
    val contentOffsetY = remember { Animatable(22f) }

    LaunchedEffect(Unit) {
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        launch {
            contentOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            )
        }
        // Hold clearly visible so the user can comfortably read the welcome screen (>= 2 seconds)
        delay(2_000L)
        launch {
            iconScale.animateTo(1.04f, animationSpec = tween(durationMillis = 320))
        }
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        )
        onFinished()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f)
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom),
                ),
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    translationY = contentOffsetY.value
                    scaleX = iconScale.value
                    scaleY = iconScale.value
                },
        ) {
            Image(
                painter = painterResource(R.drawable.ic_expressive_hero),
                contentDescription = null,
                modifier = Modifier
                    .size(88.dp)
                    .shadow(16.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, palette.iconChipBorder, RoundedCornerShape(24.dp)),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Expressive Notifications",
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Notification history for the apps you choose.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
