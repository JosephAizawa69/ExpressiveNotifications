package com.josephaizawa.expressivenotifications.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.josephaizawa.expressivenotifications.data.AppInfo
import com.josephaizawa.expressivenotifications.data.InstalledAppsProvider
import com.josephaizawa.expressivenotifications.ui.components.AppIconImage
import com.josephaizawa.expressivenotifications.ui.components.CalmFilterChip
import com.josephaizawa.expressivenotifications.ui.components.LiquidGlassCard
import com.josephaizawa.expressivenotifications.ui.components.LiquidGlassSearchBar
import com.josephaizawa.expressivenotifications.ui.components.LiquidGlassSwitch
import com.josephaizawa.expressivenotifications.ui.theme.LiquidTheme

@Composable
fun AppsScreen(
    allApps: List<AppInfo>,
    isLoading: Boolean,
    selectedPackages: Set<String>,
    showSystemApps: Boolean,
    listState: LazyListState,
    appsProvider: InstalledAppsProvider,
    onTogglePackage: (String, Boolean) -> Unit,
    onToggleShowSystemApps: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var onlySelected by remember { mutableStateOf(false) }

    val visibleApps = remember(allApps, selectedPackages, showSystemApps, searchQuery, onlySelected) {
        val q = searchQuery.trim().lowercase()
        allApps
            .filter { app ->
                val isSelected = selectedPackages.contains(app.packageName)
                val visibleByType = showSystemApps || !app.isSystemApp || isSelected
                val visibleByFilter = !onlySelected || isSelected
                val matchesQuery = q.isEmpty() ||
                    app.appName.lowercase().contains(q) ||
                    app.packageName.lowercase().contains(q)
                visibleByType && visibleByFilter && matchesQuery
            }
            .sortedWith(
                compareByDescending<AppInfo> { selectedPackages.contains(it.packageName) }
                    .thenBy { it.appName.lowercase() },
            )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Apps",
            style = MaterialTheme.typography.headlineSmall,
            color = palette.ink,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Manually pick which apps should be recorded.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )

        Spacer(modifier = Modifier.height(12.dp))

        LiquidGlassSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search installed apps...",
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CalmFilterChip(
                label = "All",
                selected = !onlySelected,
                onClick = { onlySelected = false },
            )
            CalmFilterChip(
                label = "Selected (${selectedPackages.size})",
                selected = onlySelected,
                onClick = { onlySelected = true },
            )
            Spacer(modifier = Modifier.weight(1f))
            CalmFilterChip(
                label = if (showSystemApps) "System: On" else "System: Off",
                selected = showSystemApps,
                onClick = { onToggleShowSystemApps(!showSystemApps) },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.primarySolid)
                }
            }

            visibleApps.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (onlySelected && selectedPackages.isEmpty()) {
                            "No apps selected yet. Switch to All to pick apps manually."
                        } else {
                            "No apps match your search."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                }
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items = visibleApps, key = { it.packageName }) { app ->
                        val isSelected = selectedPackages.contains(app.packageName)
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 19.dp,
                            pressedScale = 0.968f,
                            onClick = { onTogglePackage(app.packageName, !isSelected) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppIconImage(
                                    packageName = app.packageName,
                                    appName = app.appName,
                                    appsProvider = appsProvider,
                                    size = 40.dp,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.soft,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                LiquidGlassSwitch(
                                    checked = isSelected,
                                    onCheckedChange = { checked -> onTogglePackage(app.packageName, checked) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
