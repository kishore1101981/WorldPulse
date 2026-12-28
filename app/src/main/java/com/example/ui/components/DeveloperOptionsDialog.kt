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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.roundToInt
import kotlin.math.sin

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
 * Opens with a random entrance animation effect, includes a live Easter Egg preview,
 * collapsed-by-default expandable Sound & Animation effect pickers with randomizers,
 * typography picker, cache/data clear actions, and live diagnostics.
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
    var isSoundExpanded by remember { mutableStateOf(false) }
    var isAnimExpanded by remember { mutableStateOf(false) }
    var isStorageExpanded by remember { mutableStateOf(false) }
    var isDiagnosticsExpanded by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        previewAudio.startSoundtrack()
        onDispose { previewAudio.release() }
    }

    LaunchedEffect(selectedSound) {
        previewAudio.setSoundOption(selectedSound)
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
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 0. Live Easter Egg Preview Stage (with 3D Stage FX + live 34s audio timer)
                    item {
                        EasterEggLivePreviewCard(
                            selectedAnim = selectedAnim,
                            selectedSound = selectedSound,
                            audioPlayer = previewAudio,
                            onRandomizeBoth = {
                                val nextAnim = EasterEggAnimOption.entries
                                    .filter { it != selectedAnim }
                                    .randomOrNull() ?: EasterEggAnimOption.entries.random()
                                val nextSound = EasterEggSoundOption.entries
                                    .filter { it != selectedSound && it != EasterEggSoundOption.SILENT }
                                    .randomOrNull() ?: EasterEggSoundOption.TERMINAL_BOARDING_PA
                                onSelectAnim(nextAnim)
                                onSelectSound(nextSound)
                                previewAudio.previewSoundOption(nextSound)
                            },
                            onLaunchFull = onLaunchEasterEgg
                        )
                    }

                    // 1. Easter Egg Sound Effect (14 presets, collapsed by default)
                    item {
                        DevExpandableSectionCard(
                            title = "Easter Egg Sound Effect (${EasterEggSoundOption.entries.size})",
                            subtitle = "Active: ${selectedSound.label}",
                            icon = Icons.Outlined.GraphicEq,
                            expanded = isSoundExpanded,
                            onToggleExpand = { isSoundExpanded = !isSoundExpanded },
                            expandButtonTag = "dev_sound_expand_toggle",
                            headerTrailingAction = {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            val pick = EasterEggSoundOption.entries
                                                .filter { it != selectedSound }
                                                .randomOrNull() ?: EasterEggSoundOption.entries.random()
                                            onSelectSound(pick)
                                            previewAudio.previewSoundOption(pick)
                                        }
                                        .testTag("dev_sound_quick_random")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Shuffle,
                                            contentDescription = "Pick random sound effect",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Random",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val pick = EasterEggSoundOption.entries
                                            .filter { it != selectedSound }
                                            .randomOrNull() ?: EasterEggSoundOption.entries.random()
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

                    // 2. Easter Egg Animation Style (14 presets, collapsed by default)
                    item {
                        DevExpandableSectionCard(
                            title = "Easter Egg Animation (${EasterEggAnimOption.entries.size})",
                            subtitle = "Active: ${selectedAnim.label}",
                            icon = Icons.Outlined.Animation,
                            expanded = isAnimExpanded,
                            onToggleExpand = { isAnimExpanded = !isAnimExpanded },
                            expandButtonTag = "dev_anim_expand_toggle",
                            headerTrailingAction = {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .clickable {
                                            val pick = EasterEggAnimOption.entries
                                                .filter { it != selectedAnim }
                                                .randomOrNull() ?: EasterEggAnimOption.entries.random()
                                            onSelectAnim(pick)
                                        }
                                        .testTag("dev_anim_quick_random")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Shuffle,
                                            contentDescription = "Pick random animation effect",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Random",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val pick = EasterEggAnimOption.entries
                                            .filter { it != selectedAnim }
                                            .randomOrNull() ?: EasterEggAnimOption.entries.random()
                                        onSelectAnim(pick)
                                    },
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

                    // 3. Change Font (collapsed by default)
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
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onLaunchEasterEgg,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dev_footer_launch_easter_egg")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Easter Egg")
                    }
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
private fun EasterEggLivePreviewCard(
    selectedAnim: EasterEggAnimOption,
    selectedSound: EasterEggSoundOption,
    audioPlayer: CinematicEvolutionAudioPlayer,
    onRandomizeBoth: () -> Unit,
    onLaunchFull: () -> Unit
) {
    val context = LocalContext.current
    val previewEntries = remember(context) {
        val all = EvolutionTimelineStore.mergedEntries(context)
        if (all.size >= 6) {
            listOf(all.first(), all[all.size / 4], all[all.size / 2], all[(all.size * 3) / 4], all.last())
        } else {
            all
        }
    }
    var isPreviewPaused by remember { mutableStateOf(false) }
    var isPreviewMuted by remember { mutableStateOf(false) }
    var clockSec by remember { mutableFloatStateOf(0f) }
    var sweepProgress by remember { mutableFloatStateOf(0f) }
    var flipped by remember { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(isPreviewPaused) {
        audioPlayer.setPaused(isPreviewPaused)
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                clockSec += dt
                if (!isPreviewPaused) {
                    sweepProgress = (sweepProgress + dt * 0.14f) % 1f
                }
            }
        }
    }

    LaunchedEffect(isPreviewMuted) {
        audioPlayer.setMuted(isPreviewMuted)
    }

    val activeIdx = if (previewEntries.isEmpty()) 0 else {
        (sweepProgress * previewEntries.lastIndex).roundToInt().coerceIn(0, previewEntries.lastIndex)
    }
    val activeAccent = previewEntries.getOrNull(activeIdx)?.accentColor ?: Color(0xFF38BDF8)
    val trackPosSec = audioPlayer.currentElapsedSec.roundToInt().coerceIn(0, selectedSound.durationSec.coerceAtLeast(1))
    val soundTimeBadge = if (selectedSound == EasterEggSoundOption.SILENT || isPreviewMuted) {
        "Muted"
    } else {
        String.format(java.util.Locale.US, "0:%02d / 0:%02d", trackPosSec, selectedSound.durationSec)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF060C1A),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dev_easter_egg_preview_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "3D EASTER EGG PREVIEW · $soundTimeBadge",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF38BDF8)
                    )
                    Text(
                        text = "${selectedAnim.label} · ${selectedSound.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isPreviewMuted = !isPreviewMuted },
                        modifier = Modifier.testTag("dev_preview_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isPreviewMuted || selectedSound == EasterEggSoundOption.SILENT) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = if (isPreviewMuted) "Unmute preview sound" else "Mute preview sound",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { isPreviewPaused = !isPreviewPaused },
                        modifier = Modifier.testTag("dev_preview_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPreviewPaused) Icons.Outlined.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (isPreviewPaused) "Play preview" else "Pause preview",
                            tint = Color.White
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF040711))
            ) {
                EvolutionStageBackdropCanvas(
                    fxClockSec = clockSec,
                    accentColor = activeAccent,
                    sweepProgress = sweepProgress,
                    isFinale = false,
                    animOption = selectedAnim,
                    modifier = Modifier.fillMaxSize()
                )
                AlternatingEvolutionTimeline(
                    entries = previewEntries,
                    scrollProgress = sweepProgress,
                    activeIndex = activeIdx,
                    fxClockSec = clockSec,
                    isPaused = isPreviewPaused,
                    flippedIndices = flipped,
                    animStyle = selectedAnim,
                    compactHeight = true,
                    onToggleFlip = { idx ->
                        flipped = if (idx in flipped) flipped - idx else flipped + idx
                    },
                    onSelectVersion = { idx ->
                        if (previewEntries.size > 1) {
                            sweepProgress = idx.toFloat() / previewEntries.lastIndex.toFloat()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRandomizeBoth,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("dev_preview_randomize_both")
                ) {
                    Icon(Icons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Random FX + Sound", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onLaunchFull,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("dev_preview_launch_full")
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Fullscreen", maxLines = 1)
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
                IconButton(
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
