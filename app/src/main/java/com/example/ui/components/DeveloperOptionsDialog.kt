package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.remote.LiveRadarSession
import com.example.ui.theme.AppFontOption
import com.example.update.AppUpdateNotifier
import com.example.update.DeveloperPreferences
import com.example.update.OverheadFlightAlertManager

private enum class DevDialogEntranceEffect(val label: String) {
    ZOOM_SPRING("Zoom Spring"),
    ROTATE_3D_FLIP("3D Card Flip"),
    SLIDE_UP_GLIDE("Glide Rise"),
    HORIZONTAL_SWOOP("Horizon Swoop"),
    PERSPECTIVE_TILT("Stage Tilt"),
    ELASTIC_POP("Elastic Pop")
}

/**
 * Hidden 3-tap Developer Options menu opened by tapping "WorldPulse" 3 times.
 * Opens with a random entrance animation effect and provides collapsed-by-default
 * typography picker, cache/data clear actions, and live diagnostics.
 * Automatically closes and re-hides itself whenever the user dismisses it or exits the app.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperOptionsDialog(
    selectedFont: AppFontOption,
    onSelectFont: (AppFontOption) -> Unit,
    onClearCache: () -> Unit,
    onClearAppData: () -> Unit,
    onOpenEasterEgg: () -> Unit,
    onOpenSyncedLoadingDemo: () -> Unit = {},
    onOpenStructureEditor: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    var storageTick by remember { mutableIntStateOf(0) }
    val storage = remember(storageTick) {
        DeveloperPreferences.computeStorageDiagnostics(context)
    }

    // Random entrance animation chosen each time Developer Options opens
    val entranceStyle = remember { DevDialogEntranceEffect.entries.random() }
    val entranceProgress = remember { Animatable(0f) }

    LaunchedEffect(entranceStyle) {
        entranceProgress.snapTo(0f)
        when (entranceStyle) {
            DevDialogEntranceEffect.ELASTIC_POP,
            DevDialogEntranceEffect.ZOOM_SPRING -> entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            else -> entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
    }

    // Collapsed by default toggles
    var isFontExpanded by remember { mutableStateOf(false) }
    var isStorageExpanded by remember { mutableStateOf(false) }
    var isDiagnosticsExpanded by remember { mutableStateOf(false) }

    val runtime = remember { Runtime.getRuntime() }
    val usedMb = ((runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L)).coerceAtLeast(1L)
    val maxMb = (runtime.maxMemory() / (1024L * 1024L)).coerceAtLeast(usedMb)
    val metrics = context.resources.displayMetrics
    val refreshHz = view.display?.refreshRate?.toInt() ?: 60
    val radarSnap = LiveRadarSession.state.value
    val hasLocPerm = OverheadFlightAlertManager.hasLocationPermission(context)
    val hasNotifPerm = OverheadFlightAlertManager.hasNotificationPermission(context)
    val overheadEnabled = OverheadFlightAlertManager.isEnabled(context)
    val overheadRadius = OverheadFlightAlertManager.getRadiusKm(context)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        val p = entranceProgress.value
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 580.dp)
                .heightIn(max = 700.dp)
                .graphicsLayer {
                    cameraDistance = 16f * density
                    val inv = (1f - p).coerceAtLeast(0f)
                    alpha = p.coerceIn(0f, 1f)
                    when (entranceStyle) {
                        DevDialogEntranceEffect.ZOOM_SPRING -> {
                            val s = 0.72f + 0.28f * p
                            scaleX = s
                            scaleY = s
                        }
                        DevDialogEntranceEffect.ROTATE_3D_FLIP -> {
                            rotationY = inv * -62f
                            scaleX = 0.88f + 0.12f * p
                            scaleY = 0.88f + 0.12f * p
                        }
                        DevDialogEntranceEffect.SLIDE_UP_GLIDE -> {
                            translationY = inv * 160f
                            scaleX = 0.94f + 0.06f * p
                            scaleY = 0.94f + 0.06f * p
                        }
                        DevDialogEntranceEffect.HORIZONTAL_SWOOP -> {
                            translationX = inv * 220f
                            rotationZ = inv * 4f
                        }
                        DevDialogEntranceEffect.PERSPECTIVE_TILT -> {
                            rotationX = inv * 32f
                            translationY = inv * 70f
                            val s = 0.85f + 0.15f * p
                            scaleX = s
                            scaleY = s
                        }
                        DevDialogEntranceEffect.ELASTIC_POP -> {
                            val s = 0.62f + 0.38f * p
                            scaleX = s
                            scaleY = s
                            rotationZ = (1f - p) * -6f
                        }
                    }
                }
                .testTag("developer_options_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Build,
                            contentDescription = "Developer Options",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Developer Options",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "3-tap session · ${entranceStyle.label} · Auto-hides on exit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    DistortionWaveIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dev_options_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close Developer Options"
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Change Font (collapsed by default)
                    item {
                        DevExpandableSectionCard(
                            title = "App Typography / Font",
                            subtitle = "Active: ${selectedFont.label}",
                            icon = Icons.Outlined.FontDownload,
                            expanded = isFontExpanded,
                            onToggleExpand = { isFontExpanded = !isFontExpanded },
                            expandButtonTag = "dev_font_expand_toggle"
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppFontOption.entries.forEach { fontOption ->
                                    val selected = fontOption == selectedFont
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                        },
                                        contentColor = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSelectFont(fontOption) }
                                            .testTag("dev_font_${fontOption.id}")
                                    ) {
                                        Text(
                                            text = fontOption.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = fontOption.family ?: FontFamily.Default,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Clear Cache & App Data (collapsed by default)
                    item {
                        DevExpandableSectionCard(
                            title = "Clear Cache & App Data",
                            subtitle = "Cache: ${DeveloperPreferences.formatBytes(storage.cacheBytes)} · Total: ${DeveloperPreferences.formatBytes(storage.totalAppBytes)}",
                            icon = Icons.Outlined.CleaningServices,
                            expanded = isStorageExpanded,
                            onToggleExpand = { isStorageExpanded = !isStorageExpanded },
                            expandButtonTag = "dev_storage_expand_toggle"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                DiagnosticLine("App Cache", DeveloperPreferences.formatBytes(storage.cacheBytes))
                                DiagnosticLine("Files & Exports", DeveloperPreferences.formatBytes(storage.dataBytes))
                                DiagnosticLine("Preferences", DeveloperPreferences.formatBytes(storage.sharedPrefsBytes))
                                DiagnosticLine("SQLite Databases", DeveloperPreferences.formatBytes(storage.databaseBytes))
                                DiagnosticLine("APK Footprint", DeveloperPreferences.formatBytes(storage.apkBytes))
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                DistortionWaveOutlinedButton(
                                    onClick = {
                                        onClearCache()
                                        storageTick++
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_clear_cache_button")
                                ) {
                                    Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Clear Cache", maxLines = 1)
                                }
                                DistortionWaveOutlinedButton(
                                    onClick = {
                                        onClearAppData()
                                        storageTick++
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_clear_app_data_button")
                                ) {
                                    Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Clear Temp Data", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    // 5. App Diagnostics (collapsed by default)
                    item {
                        DevExpandableSectionCard(
                            title = "App Diagnostics",
                            subtitle = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · $usedMb/$maxMb MB",
                            icon = Icons.Outlined.Memory,
                            expanded = isDiagnosticsExpanded,
                            onToggleExpand = { isDiagnosticsExpanded = !isDiagnosticsExpanded },
                            expandButtonTag = "dev_diagnostics_expand_toggle"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                DiagnosticLine("Package", context.packageName)
                                DiagnosticLine("Device", "${Build.MANUFACTURER} ${Build.MODEL}")
                                DiagnosticLine("Android OS", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                                DiagnosticLine("Primary ABI", Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown")
                                DiagnosticLine("Display", "${metrics.widthPixels}×${metrics.heightPixels} · ${metrics.densityDpi} dpi · ${refreshHz} Hz")
                                DiagnosticLine("JVM Heap", "$usedMb MB / $maxMb MB")
                                DiagnosticLine("Location Perm", if (hasLocPerm) "Granted" else "Denied")
                                DiagnosticLine("Notify Perm", if (hasNotifPerm) "Granted" else "Denied")
                                DiagnosticLine("Overhead Alerts", if (overheadEnabled) "ON ($overheadRadius km)" else "OFF")
                                DiagnosticLine("Live Radar", "${radarSnap.flights.size} flights · ${radarSnap.nearestAirport.iata}")
                                DiagnosticLine("Auto Update", if (AppUpdateNotifier.isAutoUpdateEnabled(context)) "Enabled" else "Manual")
                            }
                        }
                    }

                    // 6. Owner App Structure (remove unused sections locally with 4-digit passcode)
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(onClick = onOpenStructureEditor)
                                .testTag("dev_owner_structure_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = "Edit App Structure",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "App Structure (Owner Only)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Delete or restore sections on this device with a 4-digit PIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                DistortionWaveOutlinedButton(
                                    onClick = onOpenStructureEditor,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_open_structure_editor_button")
                                ) {
                                    Text("Manage")
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        DistortionWaveTextButton(
                            onClick = onOpenEasterEgg,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dev_footer_launch_easter_egg")
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Splash", maxLines = 1)
                        }
                        DistortionWaveTextButton(
                            onClick = onOpenSyncedLoadingDemo,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dev_footer_launch_sync_demo")
                        ) {
                            Text("9:16 Sync", maxLines = 1)
                        }
                    }
                    DistortionWaveTextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dev_options_done_button")
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun DevExpandableSectionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    expandButtonTag: String,
    headerTrailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                headerTrailingAction?.invoke()
                DistortionWaveIconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag(expandButtonTag)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun DiagnosticLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
