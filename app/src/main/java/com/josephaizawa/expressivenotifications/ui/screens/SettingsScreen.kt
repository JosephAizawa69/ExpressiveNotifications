package com.josephaizawa.expressivenotifications.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.josephaizawa.expressivenotifications.BuildConfig
import com.josephaizawa.expressivenotifications.R
import com.josephaizawa.expressivenotifications.data.ConversationType
import com.josephaizawa.expressivenotifications.data.InstalledAppsProvider
import com.josephaizawa.expressivenotifications.data.NotificationRecord
import com.josephaizawa.expressivenotifications.ui.components.AppIconImage
import com.josephaizawa.expressivenotifications.ui.components.CalmFilterChip
import com.josephaizawa.expressivenotifications.ui.components.LiquidGlassCard
import com.josephaizawa.expressivenotifications.ui.components.LiquidGlassSwitch
import com.josephaizawa.expressivenotifications.ui.components.StatusPill
import com.josephaizawa.expressivenotifications.ui.components.tactileClickable
import com.josephaizawa.expressivenotifications.ui.theme.AppThemeMode
import com.josephaizawa.expressivenotifications.ui.theme.LiquidTheme
import com.josephaizawa.expressivenotifications.ui.theme.ReadabilitySettings
import com.josephaizawa.expressivenotifications.ui.theme.TextSizeScale

private data class AppHistorySummary(
    val packageName: String,
    val appName: String,
    val count: Int,
)

@Composable
fun SettingsScreen(
    themeMode: AppThemeMode,
    readability: ReadabilitySettings,
    hasNotificationAccess: Boolean,
    isIgnoringBatteryOpt: Boolean,
    recordPeople: Boolean,
    recordGroups: Boolean,
    recordChannels: Boolean,
    recordOther: Boolean,
    records: List<NotificationRecord>,
    selectedCount: Int,
    scrollState: ScrollState,
    appsProvider: InstalledAppsProvider,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectTextSize: (TextSizeScale) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onToggleBoldText: (Boolean) -> Unit,
    onToggleReduceTransparency: (Boolean) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onToggleRecordType: (ConversationType, Boolean) -> Unit,
    onOpenNotificationAccessSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onDeleteByPackage: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    val context = LocalContext.current
    var showClearConfirm by remember { mutableStateOf(false) }
    var showDeleteByAppDialog by remember { mutableStateOf(false) }
    var pendingAppDelete by remember { mutableStateOf<AppHistorySummary?>(null) }

    val totalRecords = records.size
    val appSummaries = remember(records) {
        records.groupBy { it.packageName }
            .map { (pkg, list) ->
                AppHistorySummary(
                    packageName = pkg,
                    appName = list.first().appName,
                    count = list.size,
                )
            }
            .sortedByDescending { it.count }
    }

    val githubUrl = stringResource(R.string.github_url)
    val githubHandle = stringResource(R.string.github_handle)
    val telegramUrl = stringResource(R.string.telegram_url)
    val telegramHandle = stringResource(R.string.telegram_handle)
    val authorName = stringResource(R.string.author_name)

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            Toast.makeText(context, "Couldn't open link", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            color = palette.ink,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // App identity card with Fabric Glass Bubble hero icon
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_expressive_hero),
                    contentDescription = "Expressive Notifications",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, palette.iconChipBorder, RoundedCornerShape(18.dp)),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Expressive Notifications",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Notification history for the apps you choose.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.softPillBg)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "No Internet Access. Built For Privacy",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.softPillText,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.soft,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Theme Menu (Light Liquid Glass, Dark Liquid Glass, AMOLED Black, System)
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Theme",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.muted,
                    modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                )
                AppThemeMode.entries.forEachIndexed { index, mode ->
                    val selected = themeMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .tactileClickable(pressedScale = 0.965f) { onSelectThemeMode(mode) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.ink,
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.soft,
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) {
                                        Brush.linearGradient(listOf(palette.primaryTop, palette.primaryBottom))
                                    } else {
                                        SolidColor(palette.iconChipBg)
                                    },
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) palette.primaryBorder else palette.iconChipBorder,
                                    shape = CircleShape,
                                ),
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                )
                            }
                        }
                    }
                    if (index < AppThemeMode.entries.lastIndex) {
                        HorizontalDivider(color = palette.divider)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Readability Menu
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Readability",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.muted,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                )
                Text(
                    text = "Adjust text and visuals for easier viewing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.soft,
                    modifier = Modifier.padding(bottom = 10.dp),
                )

                Text(
                    text = "Text Size",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextSizeScale.entries.forEach { scale ->
                        CalmFilterChip(
                            label = scale.label,
                            selected = readability.textSize == scale,
                            onClick = { onSelectTextSize(scale) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = palette.divider)

                ReadabilityToggleRow(
                    title = "High Contrast",
                    subtitle = "Stronger text and card outlines",
                    checked = readability.highContrast,
                    onCheckedChange = onToggleHighContrast,
                )
                HorizontalDivider(color = palette.divider)

                ReadabilityToggleRow(
                    title = "Bold Text",
                    subtitle = "Heavier font weight across the app",
                    checked = readability.boldText,
                    onCheckedChange = onToggleBoldText,
                )
                HorizontalDivider(color = palette.divider)

                ReadabilityToggleRow(
                    title = "Reduce Transparency",
                    subtitle = "Solid surfaces instead of see-through glass",
                    checked = readability.reduceTransparency,
                    onCheckedChange = onToggleReduceTransparency,
                )
                HorizontalDivider(color = palette.divider)

                ReadabilityToggleRow(
                    title = "Reduce Motion",
                    subtitle = "Calmer animations and static background",
                    checked = readability.reduceMotion,
                    onCheckedChange = onToggleReduceMotion,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Notification Types (renamed from Record Types)
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Notification Types",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.muted,
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
                )
                val items = listOf(
                    Triple(ConversationType.PERSON, "People", recordPeople),
                    Triple(ConversationType.GROUP, "Groups", recordGroups),
                    Triple(ConversationType.CHANNEL, "Channels", recordChannels),
                    Triple(ConversationType.OTHER, "Other", recordOther),
                )
                items.forEachIndexed { idx, (type, label, checked) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .tactileClickable(pressedScale = 0.965f) { onToggleRecordType(type, !checked) }
                            .padding(vertical = 9.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.ink,
                        )
                        LiquidGlassSwitch(
                            checked = checked,
                            onCheckedChange = { onToggleRecordType(type, it) },
                        )
                    }
                    if (idx < items.lastIndex) {
                        HorizontalDivider(color = palette.divider)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Permissions, Background Reliability & History Management
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .tactileClickable(pressedScale = 0.965f) { onOpenNotificationAccessSettings() }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notification Access",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.ink,
                        )
                        Text(
                            text = "Watching $selectedCount selected app${if (selectedCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.soft,
                        )
                    }
                    StatusPill(
                        label = if (hasNotificationAccess) "Allowed" else "Turn On",
                        isActive = hasNotificationAccess,
                    )
                }

                HorizontalDivider(color = palette.divider)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .tactileClickable(pressedScale = 0.965f) { onOpenBatterySettings() }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Battery Optimization",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.ink,
                        )
                        Text(
                            text = "Helps keep background recording alive",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.soft,
                        )
                    }
                    StatusPill(
                        label = if (isIgnoringBatteryOpt) "Unrestricted" else "Manage",
                        isActive = isIgnoringBatteryOpt,
                    )
                }

                HorizontalDivider(color = palette.divider)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .tactileClickable(enabled = appSummaries.isNotEmpty(), pressedScale = 0.965f) {
                            showDeleteByAppDialog = true
                        }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Delete by App",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (appSummaries.isNotEmpty()) palette.ink else palette.soft,
                        )
                        Text(
                            text = "Remove saved history for a specific app",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.soft,
                        )
                    }
                    Text(
                        text = "${appSummaries.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.soft,
                    )
                }

                HorizontalDivider(color = palette.divider)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .tactileClickable(enabled = totalRecords > 0, pressedScale = 0.965f) {
                            showClearConfirm = true
                        }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Clear All History",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (totalRecords > 0) palette.danger else palette.soft,
                    )
                    Text(
                        text = "$totalRecords",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.soft,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Credits card — GitHub & Telegram
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Made by $authorName",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                )
                HorizontalDivider(color = palette.divider)
                CreditRow(
                    icon = GitHubIcon,
                    title = stringResource(R.string.github_label),
                    handle = githubHandle,
                    onClick = { openUrl(githubUrl) },
                )
                HorizontalDivider(color = palette.divider)
                CreditRow(
                    icon = TelegramIcon,
                    title = stringResource(R.string.telegram_label),
                    handle = telegramHandle,
                    onClick = { openUrl(telegramUrl) },
                )
            }
        }

        Spacer(modifier = Modifier.height(116.dp))
    }

    if (showDeleteByAppDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteByAppDialog = false },
            containerColor = palette.dialogBg,
            title = {
                Text(
                    text = "Delete by App",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
            },
            text = {
                if (appSummaries.isEmpty()) {
                    Text(
                        text = "No saved notifications yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(items = appSummaries, key = { it.packageName }) { summary ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.softPillBg.copy(alpha = 0.55f))
                                    .tactileClickable(pressedScale = 0.96f) {
                                        pendingAppDelete = summary
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppIconImage(
                                    packageName = summary.packageName,
                                    appName = summary.appName,
                                    appsProvider = appsProvider,
                                    size = 34.dp,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = summary.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${summary.count} saved",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.muted,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete ${summary.appName}",
                                    tint = palette.danger,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDeleteByAppDialog = false }) {
                    Text("Done", color = palette.accentText, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    pendingAppDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingAppDelete = null },
            containerColor = palette.dialogBg,
            title = {
                Text(
                    text = "Delete ${target.appName}?",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
            },
            text = {
                Text(
                    text = "This permanently removes all ${target.count} saved notifications from ${target.appName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteByPackage(target.packageName)
                        pendingAppDelete = null
                    },
                ) {
                    Text("Delete", color = palette.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAppDelete = null }) {
                    Text("Cancel", color = palette.muted)
                }
            },
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = palette.dialogBg,
            title = {
                Text(
                    text = "Clear all history?",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
            },
            text = {
                Text(
                    text = "This permanently removes all $totalRecords saved notifications from your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearConfirm = false
                    },
                ) {
                    Text("Clear", color = palette.danger, fontWeight = FontWeight.SemiBold)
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

fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    return runCatching {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        pm.isIgnoringBatteryOptimizations(context.packageName)
    }.getOrDefault(false)
}

@Composable
private fun ReadabilityToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LiquidTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .tactileClickable(pressedScale = 0.965f) { onCheckedChange(!checked) }
            .padding(vertical = 9.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.ink,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.soft,
            )
        }
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun CreditRow(
    icon: ImageVector,
    title: String,
    handle: String,
    onClick: () -> Unit,
) {
    val palette = LiquidTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .tactileClickable(pressedScale = 0.965f, onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(palette.softPillBg)
                .border(1.dp, palette.iconChipBorder, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = palette.accentText,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = palette.ink)
            Text(text = handle, style = MaterialTheme.typography.bodySmall, color = palette.accentText)
        }
        Text(text = "Open", style = MaterialTheme.typography.labelMedium, color = palette.accentText)
    }
}

private val GitHubIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "GitHub",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            curveTo(2f, 16.42f, 4.87f, 20.17f, 8.84f, 21.5f)
            curveTo(9.34f, 21.58f, 9.5f, 21.27f, 9.5f, 21f)
            curveTo(9.5f, 20.77f, 9.5f, 20.14f, 9.5f, 19.31f)
            curveTo(6.73f, 19.91f, 6.14f, 17.97f, 6.14f, 17.97f)
            curveTo(5.68f, 16.81f, 5.03f, 16.5f, 5.03f, 16.5f)
            curveTo(4.12f, 15.88f, 5.1f, 15.9f, 5.1f, 15.9f)
            curveTo(6.1f, 15.97f, 6.63f, 16.93f, 6.63f, 16.93f)
            curveTo(7.5f, 18.45f, 8.97f, 18f, 9.54f, 17.76f)
            curveTo(9.63f, 17.11f, 9.89f, 16.67f, 10.17f, 16.42f)
            curveTo(7.95f, 16.17f, 5.62f, 15.31f, 5.62f, 11.5f)
            curveTo(5.62f, 10.39f, 6f, 9.5f, 6.65f, 8.79f)
            curveTo(6.55f, 8.54f, 6.2f, 7.5f, 6.75f, 6.15f)
            curveTo(6.75f, 6.15f, 7.59f, 5.88f, 9.5f, 7.17f)
            curveTo(10.29f, 6.95f, 11.15f, 6.84f, 12f, 6.84f)
            curveTo(12.85f, 6.84f, 13.71f, 6.95f, 14.5f, 7.17f)
            curveTo(16.41f, 5.88f, 17.25f, 6.15f, 17.25f, 6.15f)
            curveTo(17.8f, 7.5f, 17.45f, 8.54f, 17.35f, 8.79f)
            curveTo(18f, 9.5f, 18.38f, 10.39f, 18.38f, 11.5f)
            curveTo(18.38f, 15.32f, 16.04f, 16.16f, 13.81f, 16.41f)
            curveTo(14.17f, 16.72f, 14.5f, 17.33f, 14.5f, 18.26f)
            curveTo(14.5f, 19.6f, 14.5f, 20.68f, 14.5f, 21f)
            curveTo(14.5f, 21.27f, 14.66f, 21.59f, 15.17f, 21.5f)
            curveTo(19.14f, 20.16f, 22f, 16.42f, 22f, 12f)
            curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
            close()
        }
    }.build()
}

private val TelegramIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Telegram",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(21.4f, 4.1f)
            curveTo(21.9f, 3.9f, 22.3f, 4.3f, 22.1f, 4.9f)
            lineTo(18.8f, 20.2f)
            curveTo(18.6f, 21.0f, 17.9f, 21.3f, 17.2f, 20.9f)
            lineTo(12.2f, 17.2f)
            lineTo(9.8f, 19.5f)
            curveTo(9.5f, 19.8f, 9.2f, 20.0f, 8.7f, 20.0f)
            lineTo(9.1f, 14.8f)
            lineTo(18.4f, 6.4f)
            curveTo(18.8f, 6.0f, 18.3f, 5.8f, 17.8f, 6.2f)
            lineTo(6.3f, 13.4f)
            lineTo(1.3f, 11.8f)
            curveTo(0.4f, 11.5f, 0.4f, 10.7f, 1.5f, 10.3f)
            lineTo(21.4f, 4.1f)
            close()
        }
    }.build()
}
