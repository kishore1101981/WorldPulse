package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Button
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.remote.LiveRadarSession
import com.example.ui.theme.AppFontOption
import com.example.update.AppUpdateNotifier
import com.example.update.DeveloperPreferences
import com.example.update.EasterEggAnimOption
import com.example.update.EasterEggSoundOption
import com.example.update.OverheadFlightAlertManager

/**
 * Hidden 7-tap Developer Options menu opened by tapping "WorldPulse" 7 times.
 * Automatically closes and re-hides itself whenever the user dismisses it or exits the app.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeveloperOptionsDialog(
    selectedFont: AppFontOption,
    selectedSound: EasterEggSoundOption,
    selectedAnim: EasterEggAnimOption,
    onSelectFont: (AppFontOption) -> Unit,
    onSelectSound: (EasterEggSoundOption) -> Unit,
    onSelectAnim: (EasterEggAnimOption) -> Unit,
    onClearCache: () -> Unit,
    onClearAppData: () -> Unit,
    onLaunchEasterEgg: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    var storageTick by remember { mutableIntStateOf(0) }
    val storage = remember(storageTick) {
        DeveloperPreferences.computeStorageDiagnostics(context)
    }
    val previewAudio = remember { CinematicEvolutionAudioPlayer(selectedSound) }

    DisposableEffect(Unit) {
        previewAudio.startSoundtrack()
        onDispose { previewAudio.release() }
    }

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
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 580.dp)
                .heightIn(max = 680.dp)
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
                                text = "Temporary session · Auto-hides on exit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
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
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Change Font
                    item {
                        DevSectionCard(
                            title = "App Typography / Font",
                            subtitle = "Active: ${selectedFont.label}",
                            icon = Icons.Outlined.FontDownload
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

                    // 2. Easter Egg Sound Effect (14 presets)
                    item {
                        DevSectionCard(
                            title = "Easter Egg Sound Effect (${EasterEggSoundOption.entries.size})",
                            subtitle = "Active: ${selectedSound.label}",
                            icon = Icons.Outlined.GraphicEq
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val pick = EasterEggSoundOption.entries.random()
                                        onSelectSound(pick)
                                        previewAudio.previewSoundOption(pick)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_random_sound_button")
                                ) {
                                    Icon(Icons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Random Sound", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { previewAudio.previewSoundOption(selectedSound) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_preview_sound_button")
                                ) {
                                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Test")
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                EasterEggSoundOption.entries.forEach { sound ->
                                    val selected = sound == selectedSound
                                    DevChoiceChip(
                                        label = sound.label,
                                        selected = selected,
                                        onClick = {
                                            onSelectSound(sound)
                                            previewAudio.previewSoundOption(sound)
                                        },
                                        modifier = Modifier.testTag("dev_sound_${sound.id}")
                                    )
                                }
                            }
                        }
                    }

                    // 3. Easter Egg Animation Style (14 presets)
                    item {
                        DevSectionCard(
                            title = "Easter Egg Animation (${EasterEggAnimOption.entries.size})",
                            subtitle = "Active: ${selectedAnim.label}",
                            icon = Icons.Outlined.Animation
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { onSelectAnim(EasterEggAnimOption.entries.random()) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_random_anim_button")
                                ) {
                                    Icon(Icons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Random Anim", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = onLaunchEasterEgg,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dev_launch_easter_egg_button")
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Launch Now", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                EasterEggAnimOption.entries.forEach { anim ->
                                    val selected = anim == selectedAnim
                                    DevChoiceChip(
                                        label = anim.label,
                                        selected = selected,
                                        onClick = { onSelectAnim(anim) },
                                        modifier = Modifier.testTag("dev_anim_${anim.id}")
                                    )
                                }
                            }
                        }
                    }

                    // 4. Clear Cache & App Data
                    item {
                        DevSectionCard(
                            title = "Clear Cache & App Data",
                            subtitle = "Total app storage: ${DeveloperPreferences.formatBytes(storage.totalAppBytes)}",
                            icon = Icons.Outlined.CleaningServices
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
                                OutlinedButton(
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
                                OutlinedButton(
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

                    // 5. App Diagnostics
                    item {
                        DevSectionCard(
                            title = "App Diagnostics",
                            subtitle = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            icon = Icons.Outlined.Memory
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
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dev_options_done_button")
                    ) {
                        Text("Close & Hide Menu")
                    }
                }
            }
        }
    }
}

@Composable
private fun DevSectionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun DevChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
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
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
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
