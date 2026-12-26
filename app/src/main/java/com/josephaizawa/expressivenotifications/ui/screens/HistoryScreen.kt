package com.josephaizawa.expressivenotifications.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.josephaizawa.expressivenotifications.data.ConversationType
import com.josephaizawa.expressivenotifications.data.InstalledAppsProvider
import com.josephaizawa.expressivenotifications.data.NotificationThread
import com.josephaizawa.expressivenotifications.ui.components.AppIconImage
import com.josephaizawa.expressivenotifications.ui.components.CalmEmptyCard
import com.josephaizawa.expressivenotifications.ui.components.CalmFilterChip
import com.josephaizawa.expressivenotifications.ui.components.GlossyBluePill
import com.josephaizawa.expressivenotifications.ui.components.LiquidGlassCard
import com.josephaizawa.expressivenotifications.ui.components.LiquidGlassSearchBar
import com.josephaizawa.expressivenotifications.ui.components.StackedLiquidCard
import com.josephaizawa.expressivenotifications.ui.components.StatusPill
import com.josephaizawa.expressivenotifications.ui.components.tactileClickable
import com.josephaizawa.expressivenotifications.ui.theme.LiquidTheme
import com.josephaizawa.expressivenotifications.util.TimeUtils

@Composable
fun HistoryScreen(
    allThreads: List<NotificationThread>,
    hasRecords: Boolean,
    selectedPackageCount: Int,
    hasNotificationAccess: Boolean,
    expandedThreadKey: String?,
    listState: LazyListState,
    appsProvider: InstalledAppsProvider,
    onExpandThread: (String?) -> Unit,
    onOpenNotificationAccessSettings: () -> Unit,
    onGoToAppsTab: () -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onDeleteThread: (packageName: String, threadKey: String) -> Unit,
    onDeleteByPackage: (packageName: String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var activeTypeFilter by remember { mutableStateOf<ConversationType?>(null) }
    var activeAppFilter by remember { mutableStateOf<String?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val activeThread = remember(allThreads, expandedThreadKey) {
        expandedThreadKey?.let { key -> allThreads.firstOrNull { it.stackKey == key } }
    }
    if (activeThread != null) {
        ThreadDetailScreen(
            thread = activeThread,
            appsProvider = appsProvider,
            onBack = { onExpandThread(null) },
            onLongPressCopy = { text, label ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText(label, text))
                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            },
            onDeleteMessage = { id ->
                onDeleteRecord(id)
                if (activeThread.messageCount <= 1) onExpandThread(null)
            },
            onDeleteStack = {
                onDeleteThread(activeThread.packageName, activeThread.threadKey)
                onExpandThread(null)
            },
            modifier = modifier,
        )
        return
    }

    val filterApps = remember(allThreads) {
        allThreads.distinctBy { it.packageName }
            .map { it.packageName to it.appName }
            .sortedBy { it.second.lowercase() }
    }
    val effectiveAppPair = remember(activeAppFilter, filterApps) {
        activeAppFilter?.let { pkg -> filterApps.firstOrNull { it.first == pkg } }
    }
    val effectiveAppFilter = effectiveAppPair?.first
    val filteredAppName = effectiveAppPair?.second

    val filteredThreads = remember(allThreads, searchQuery, activeTypeFilter, effectiveAppFilter) {
        val q = searchQuery.trim().lowercase()
        allThreads.filter { thread ->
            val matchesType = activeTypeFilter == null || thread.conversationType == activeTypeFilter
            val matchesApp = effectiveAppFilter == null || thread.packageName == effectiveAppFilter
            val matchesQuery = q.isEmpty() ||
                thread.threadTitle.lowercase().contains(q) ||
                thread.appName.lowercase().contains(q) ||
                thread.messages.any { m ->
                    m.text.lowercase().contains(q) || m.senderName.lowercase().contains(q)
                }
            matchesType && matchesApp && matchesQuery
        }
    }

    val groupedByDay = remember(filteredThreads) {
        filteredThreads.groupBy { TimeUtils.dayBucketLabel(it.latestPostTime) }
    }

    fun openAppInfo() {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Expressive Notifications",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!hasNotificationAccess) {
                    StatusPill(
                        label = "Off",
                        isActive = false,
                        onClick = onOpenNotificationAccessSettings,
                    )
                }
                if (hasRecords) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .tactileClickable(pressedScale = 0.86f) { showClearConfirm = true },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = if (filteredAppName != null) "Delete $filteredAppName history" else "Clear history",
                            tint = palette.muted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasNotificationAccess && hasRecords) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                onClick = onOpenNotificationAccessSettings,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notification access is off",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.accentText,
                        )
                        Text(
                            text = "Tap to re-enable recording",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted,
                        )
                    }
                    Text(
                        text = "Enable",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accentText,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (hasRecords) {
            LiquidGlassSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search notifications...",
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CalmFilterChip(
                    label = "All",
                    selected = activeTypeFilter == null && effectiveAppFilter == null,
                    onClick = {
                        activeTypeFilter = null
                        activeAppFilter = null
                    },
                )
                ConversationType.entries.forEach { type ->
                    CalmFilterChip(
                        label = type.filterLabel,
                        selected = activeTypeFilter == type,
                        onClick = {
                            activeTypeFilter = if (activeTypeFilter == type) null else type
                        },
                    )
                }
                if (filterApps.size > 1) {
                    filterApps.forEach { (pkg, name) ->
                        CalmFilterChip(
                            label = name,
                            selected = effectiveAppFilter == pkg,
                            onClick = {
                                activeAppFilter = if (effectiveAppFilter == pkg) null else pkg
                            },
                        )
                    }
                }
            }

            if (effectiveAppPair != null) {
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    pressedScale = 0.96f,
                    onClick = { showClearConfirm = true },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Showing ${effectiveAppPair.second}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = palette.danger,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Delete ${effectiveAppPair.second}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.danger,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        when {
            !hasRecords && !hasNotificationAccess -> {
                Spacer(modifier = Modifier.height(22.dp))
                CalmEmptyCard(
                    title = "Turn on Notification Access",
                    subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        "Allow Expressive Notifications to save alerts locally. If grayed out, open App Info → ⋮ → Allow restricted settings."
                    } else {
                        "Allow Expressive Notifications to save alerts locally for the apps you choose."
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = palette.accentText,
                            modifier = Modifier.size(26.dp),
                        )
                    },
                    action = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GlossyBluePill(onClick = onOpenNotificationAccessSettings) {
                                Text(
                                    text = "Enable Access",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 11.dp),
                                )
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                LiquidGlassCard(
                                    cornerRadius = 50.dp,
                                    pressedScale = 0.92f,
                                    onClick = ::openAppInfo,
                                ) {
                                    Text(
                                        text = "Open App Info",
                                        color = palette.accentText,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    },
                )
            }

            !hasRecords && selectedPackageCount == 0 -> {
                Spacer(modifier = Modifier.height(22.dp))
                CalmEmptyCard(
                    title = "Pick your apps",
                    subtitle = "Choose which apps to record manually in the Apps tab.",
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = palette.accentText,
                            modifier = Modifier.size(26.dp),
                        )
                    },
                    action = {
                        GlossyBluePill(onClick = onGoToAppsTab) {
                            Text(
                                text = "Choose Apps",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 11.dp),
                            )
                        }
                    },
                )
            }

            !hasRecords -> {
                Spacer(modifier = Modifier.height(22.dp))
                CalmEmptyCard(
                    title = "All quiet here",
                    subtitle = "New notifications from your selected apps will appear here automatically and stay saved until you delete them.",
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = palette.accentText,
                            modifier = Modifier.size(26.dp),
                        )
                    },
                )
            }

            filteredThreads.isEmpty() -> {
                Spacer(modifier = Modifier.height(22.dp))
                CalmEmptyCard(
                    title = "No matches found",
                    subtitle = "Try another keyword or clear your filters.",
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = palette.accentText,
                            modifier = Modifier.size(26.dp),
                        )
                    },
                )
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    groupedByDay.forEach { (dayLabel, threads) ->
                        item(key = "header_$dayLabel") {
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.muted,
                                modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp),
                            )
                        }
                        items(items = threads, key = { it.stackKey }) { thread ->
                            ThreadStackCard(
                                thread = thread,
                                appsProvider = appsProvider,
                                onClick = { onExpandThread(thread.stackKey) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = palette.dialogBg,
            title = {
                Text(
                    text = if (filteredAppName != null) "Delete $filteredAppName history?" else "Clear all history?",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
            },
            text = {
                Text(
                    text = if (filteredAppName != null) {
                        "This permanently removes all saved notifications from $filteredAppName."
                    } else {
                        "This permanently removes all saved notification stacks from your device."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (effectiveAppFilter != null) {
                            onDeleteByPackage(effectiveAppFilter)
                            activeAppFilter = null
                        } else {
                            onClearAll()
                        }
                        showClearConfirm = false
                    },
                ) {
                    Text("Delete", color = palette.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = palette.muted)
                }
            },
        )
    }
}

@Composable
private fun ThreadStackCard(
    thread: NotificationThread,
    appsProvider: InstalledAppsProvider,
    onClick: () -> Unit,
) {
    val palette = LiquidTheme.colors
    val preview = if (thread.conversationType == ConversationType.GROUP &&
        thread.latestSender.isNotBlank() &&
        thread.latestSender != thread.threadTitle
    ) {
        "${thread.latestSender}: ${thread.latestText}"
    } else {
        thread.latestText
    }

    StackedLiquidCard(
        isStacked = thread.messageCount > 1,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            AppIconImage(
                packageName = thread.packageName,
                appName = thread.appName,
                appsProvider = appsProvider,
                size = 40.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = thread.threadTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.softPillBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = thread.conversationType.badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.softPillText,
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = TimeUtils.relativeOrClockTime(thread.latestPostTime),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.soft,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (thread.messageCount > 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                        GlossyBluePill {
                            Text(
                                text = thread.messageCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = thread.appName,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.soft,
                )
            }
        }
    }
}

@Composable
private fun ThreadDetailScreen(
    thread: NotificationThread,
    appsProvider: InstalledAppsProvider,
    onBack: () -> Unit,
    onLongPressCopy: (String, String) -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onDeleteStack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    var showDeleteStackConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.iconChipBg)
                        .tactileClickable(pressedScale = 0.86f, onClick = onBack),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.ink,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                AppIconImage(
                    packageName = thread.packageName,
                    appName = thread.appName,
                    appsProvider = appsProvider,
                    size = 36.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.threadTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${thread.conversationType.badgeLabel} • ${thread.messageCount} saved • ${thread.appName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .tactileClickable(pressedScale = 0.85f) { showDeleteStackConfirm = true },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete stack",
                        tint = palette.danger,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Hold any message to copy",
            style = MaterialTheme.typography.bodySmall,
            color = palette.soft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = thread.messages, key = { it.id }) { msg ->
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    pressedScale = 0.965f,
                    onLongClick = {
                        val content = listOf(msg.senderName, msg.text)
                            .filter { it.isNotBlank() }
                            .joinToString(": ")
                        onLongPressCopy(content, thread.threadTitle)
                    },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = msg.senderName.ifBlank { thread.threadTitle },
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = TimeUtils.fullDateTime(msg.postTime),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.soft,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Text(
                                text = msg.text.ifBlank { msg.title },
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.ink,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .tactileClickable(pressedScale = 0.82f) { onDeleteMessage(msg.id) },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete message",
                                    tint = palette.soft,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteStackConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteStackConfirm = false },
            containerColor = palette.dialogBg,
            title = {
                Text(
                    text = "Delete ${thread.threadTitle}?",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
            },
            text = {
                Text(
                    text = "This removes all ${thread.messageCount} stacked messages from this thread.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteStackConfirm = false
                        onDeleteStack()
                    },
                ) {
                    Text("Delete", color = palette.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteStackConfirm = false }) {
                    Text("Cancel", color = palette.muted)
                }
            },
        )
    }
}
