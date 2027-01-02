package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.ui.components.AppUpgradeTracker
import com.example.ui.components.AuroraFlowGlowCanvas
import com.example.ui.components.GlowingWorldPulseIcon
import com.example.ui.components.SmoothReelsAudioPlayer
import com.example.ui.components.UpgradeFlightPhase
import com.example.ui.components.resolveUpgradeFlightPhase
import com.example.ui.theme.AppThemeOption
import com.example.ui.theme.tabular
import com.example.update.AppUpdateNotifier
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.example.ui.components.DistortionWaveButton
import com.example.ui.components.DistortionWaveIconButton
import com.example.ui.components.DistortionWaveOutlinedButton

sealed interface AppUpdateStage {
    data object ReleasePreview : AppUpdateStage
    data object Ready : AppUpdateStage
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateStage {
        val progress: Float
            get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    }
    data class PermissionRequired(val apkFile: File) : AppUpdateStage
    data class ReadyToInstall(val apkFile: File) : AppUpdateStage
    data class Error(val message: String) : AppUpdateStage
}

/**
 * Full-screen App Update experience matching the ColourOS smoked-glass Reels Easter Egg:
 * lavender-peach bokeh aurora backdrop, stacked smoked obsidian glass cards with specular
 * rims, sky-blue & amber status accents, dotted horizontal dividers, bold tabular version
 * footer, smooth synthesized ambient audio, and complete download/install lifecycle controls.
 */
@Composable
fun AppUpdateScreen(
    release: AppUpdateNotifier.ReleaseInfo,
    stage: AppUpdateStage,
    themeOption: AppThemeOption,
    isCheckingUpdates: Boolean = false,
    statusHint: String? = null,
    onPrimaryAction: () -> Unit,
    onDismiss: () -> Unit,
    onDownloadInBrowser: () -> Unit,
    onGoHome: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = stage !is AppUpdateStage.Downloading) {
        onDismiss()
    }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var isAudioMuted by remember { mutableStateOf(false) }
    var isLifecyclePaused by remember { mutableStateOf(false) }
    var isFlightDemoActive by remember { mutableStateOf(false) }
    var isPreviewPaused by remember { mutableStateOf(false) }
    var demoProgress by remember { mutableFloatStateOf(0f) }
    var hasReachedCurrentVersion by remember { mutableStateOf(false) }
    var effectRestartSignal by remember { mutableIntStateOf(0) }
    val appIconTapTimestamps = remember { mutableListOf<Long>() }

    val audioPlayer = remember { SmoothReelsAudioPlayer() }

    DisposableEffect(Unit) {
        audioPlayer.startAmbientLoop(scope)
        onDispose { audioPlayer.release() }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> isLifecyclePaused = true
                Lifecycle.Event.ON_RESUME -> isLifecyclePaused = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isAudioMuted, isLifecyclePaused) {
        audioPlayer.setMuted(isAudioMuted || isLifecyclePaused)
    }

    val isDownloading = stage is AppUpdateStage.Downloading
    val isIndeterminate = stage is AppUpdateStage.Downloading && stage.totalBytes <= 0L

    LaunchedEffect(stage) {
        if (stage is AppUpdateStage.Downloading) {
            isFlightDemoActive = false
            isPreviewPaused = false
        }
    }

    val isSimulatingRun = !isDownloading && isFlightDemoActive
    LaunchedEffect(isSimulatingRun, isPreviewPaused, effectRestartSignal) {
        if (!isSimulatingRun) {
            if (!hasReachedCurrentVersion) demoProgress = 0f
            return@LaunchedEffect
        }
        val durationMs = 9_500f
        var lastNs = System.nanoTime()
        while (isSimulatingRun) {
            if (!isPreviewPaused) {
                val nowNs = System.nanoTime()
                val dtMs = ((nowNs - lastNs) / 1_000_000f).coerceIn(0f, 120f)
                lastNs = nowNs
                val next = (demoProgress + dtMs / durationMs).coerceIn(0f, 1f)
                demoProgress = next
                if (next >= 1f) {
                    // End cleanly at the current version — never loop back to 0%
                    hasReachedCurrentVersion = true
                    isFlightDemoActive = false
                    isPreviewPaused = false
                    demoProgress = 1f
                    break
                }
            } else {
                lastNs = System.nanoTime()
            }
            delay(24L)
        }
    }

    val effectiveProgress = when {
        isDownloading && !isIndeterminate -> stage.progress
        isFlightDemoActive -> demoProgress
        hasReachedCurrentVersion -> 1f
        stage is AppUpdateStage.ReadyToInstall -> 1f
        stage is AppUpdateStage.PermissionRequired -> 0.96f
        stage is AppUpdateStage.ReleasePreview -> 1f
        else -> 0f
    }.coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = effectiveProgress,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "update_card_progress"
    )

    val activePhase = resolveUpgradeFlightPhase(effectiveProgress)
    val skyBlue = Color(0xFF5B9BFF)
    val amber = Color(0xFFFB923C)
    val lavender = Color(0xFF8B7AE6)
    val peach = Color(0xFFD9846B)

    val isWarningStage = stage is AppUpdateStage.Error || stage is AppUpdateStage.PermissionRequired
    val accent = if (isWarningStage) amber else skyBlue

    val previousInstalledVersion = remember(context) {
        AppUpgradeTracker.getPreviousVersionName(context)?.takeIf { it.isNotBlank() }?.let { "v$it" }
    }

    val statusTitle = when {
        isFlightDemoActive -> activePhase.shortTitle
        stage is AppUpdateStage.Downloading -> "Downloading"
        stage is AppUpdateStage.Ready -> "Update Ready"
        stage is AppUpdateStage.PermissionRequired -> "Permission Needed"
        stage is AppUpdateStage.ReadyToInstall -> "Ready to Install"
        stage is AppUpdateStage.Error -> "Update Paused"
        else -> "Up to Date"
    }

    val subtitleText = when {
        isFlightDemoActive -> activePhase.detailCaption
        hasReachedCurrentVersion -> "Reached current version v${BuildConfig.VERSION_NAME}."
        isCheckingUpdates -> "Checking latest WorldPulse release…"
        !statusHint.isNullOrBlank() -> statusHint
        stage is AppUpdateStage.Downloading -> {
            val dl = AppUpdateNotifier.formatMegabytes(stage.downloadedBytes).ifBlank { "0.0 MB" }
            val tot = AppUpdateNotifier.formatMegabytes(stage.totalBytes)
            if (tot.isNotEmpty()) "$dl of $tot downloaded" else "$dl downloaded"
        }
        stage is AppUpdateStage.Ready -> "Fresh build ready to download and install."
        stage is AppUpdateStage.PermissionRequired -> "Allow app installs so Android can finish updating."
        stage is AppUpdateStage.ReadyToInstall -> "Package verified and cleared for installation."
        stage is AppUpdateStage.Error -> stage.message
        else -> "WorldPulse v${BuildConfig.VERSION_NAME} is running the latest build."
    }

    val rightVersionLabel = if (stage is AppUpdateStage.ReleasePreview) {
        "LATEST"
    } else {
        release.tagName.ifBlank { "v${BuildConfig.VERSION_NAME}" }
    }
    val rightSubLabel = if (stage is AppUpdateStage.ReleasePreview) {
        release.publishedDate.ifBlank { "Build ${BuildConfig.VERSION_CODE}" }
    } else {
        AppUpdateNotifier.formatMegabytes(release.assetSizeBytes).ifBlank { "Target Release" }
    }

    val primaryButtonLabel = when {
        isCheckingUpdates -> "Checking…"
        stage is AppUpdateStage.ReleasePreview -> "Check for update"
        stage is AppUpdateStage.Ready -> "Update now"
        stage is AppUpdateStage.Downloading -> "Downloading…"
        stage is AppUpdateStage.PermissionRequired -> "Allow & install"
        stage is AppUpdateStage.ReadyToInstall -> "Install now"
        stage is AppUpdateStage.Error -> "Retry download"
        else -> "Check for update"
    }

    val changelogLines = remember(release) {
        release.changelogItems.ifEmpty {
            listOfNotNull(
                release.notes.takeIf { it.isNotBlank() },
                "ColourOS smoked-glass aesthetic, Reels Easter egg, and performance improvements."
            )
        }
    }

    val inf = rememberInfiniteTransition(label = "update_aurora_drift")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
        label = "aurora_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0D1B), Color(0xFF13112B), Color(0xFF1B1536))
                )
            )
            .testTag("app_update_screen")
    ) {
        // Shared silky Flow & Glow Aurora Backdrop (matches all sections & Aurora Flow theme)
        AuroraFlowGlowCanvas(
            primaryGlow = lavender,
            secondaryGlow = peach,
            tertiaryGlow = skyBlue,
            isLight = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pill-free Top Bar matching Version Reels Easter Egg
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                val now = System.currentTimeMillis()
                                appIconTapTimestamps.removeAll { now - it > 1_400L }
                                appIconTapTimestamps.add(now)
                                if (appIconTapTimestamps.size >= 3) {
                                    appIconTapTimestamps.clear()
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onGoHome()
                                }
                            }
                            .testTag("update_screen_app_icon_tap_target"),
                        contentAlignment = Alignment.Center
                    ) {
                        DownloadSyncedGlowingIcon(
                            progress = animatedProgress,
                            isDownloading = isDownloading || isFlightDemoActive,
                            isIndeterminate = isIndeterminate && !isFlightDemoActive,
                            glowColor = accent,
                            accentGold = amber,
                            phase = drift,
                            modifier = Modifier.testTag("update_screen_app_icon")
                        )
                    }
                    Column {
                        Text(
                            text = "App Update",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = if (isAudioMuted) "Sound muted · ${themeOption.displayName}"
                            else "Smooth audio · ${themeOption.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFC7D2FE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    if (!isDownloading) {
                        DistortionWaveIconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isFlightDemoActive) {
                                    isFlightDemoActive = false
                                    isPreviewPaused = false
                                    hasReachedCurrentVersion = true
                                    demoProgress = 1f
                                } else {
                                    hasReachedCurrentVersion = false
                                    demoProgress = 0f
                                    isPreviewPaused = false
                                    isFlightDemoActive = true
                                    effectRestartSignal++
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("update_flight_demo_button")
                        ) {
                            Icon(
                                imageVector = if (isFlightDemoActive) Icons.Rounded.Stop else Icons.Rounded.FlightTakeoff,
                                contentDescription = if (isFlightDemoActive) "Stop preview" else "Preview progress",
                                tint = skyBlue
                            )
                        }
                    }

                    DistortionWaveIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isAudioMuted = !isAudioMuted
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("update_sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isAudioMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = if (isAudioMuted) "Unmute ambient sound" else "Mute ambient sound",
                            tint = if (isAudioMuted) Color(0xFF94A3B8) else skyBlue
                        )
                    }

                    DistortionWaveIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close update screen",
                            tint = Color.White
                        )
                    }
                }
            }

            // Scrollable Stacked ColourOS Smoked-Glass Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Stacked Ghost Peek Cards + Hero Active Update Card (identical rhythm to Easter Egg Reels)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    UpdateSmokedPeekCard(
                        label = previousInstalledVersion?.let { "Previous Build" } ?: "Release Channel",
                        versionText = previousInstalledVersion ?: "GitHub Stable",
                        accent = lavender,
                        widthFraction = 0.86f,
                        alpha = 0.56f
                    )
                    Spacer(modifier = Modifier.height((-18).dp))
                    UpdateSmokedPeekCard(
                        label = if (isDownloading || isFlightDemoActive) activePhase.shortTitle else "Current Build",
                        versionText = "v${BuildConfig.VERSION_NAME}",
                        accent = amber,
                        widthFraction = 0.93f,
                        alpha = 0.72f
                    )
                    Spacer(modifier = Modifier.height((-16).dp))

                    // Hero Smoked-Glass Card with centered download-synced glowing icon
                    HeroUpdateGlassCard(
                        statusTitle = statusTitle,
                        subtitle = subtitleText,
                        accent = accent,
                        isCurrentHighlight = stage is AppUpdateStage.ReleasePreview || stage is AppUpdateStage.ReadyToInstall,
                        isAnimatingProgress = isDownloading || isFlightDemoActive,
                        isIndeterminate = isIndeterminate && !isFlightDemoActive,
                        progress = animatedProgress,
                        leftVersion = "v${BuildConfig.VERSION_NAME}",
                        leftSubLabel = "Build ${BuildConfig.VERSION_CODE}",
                        rightVersion = rightVersionLabel,
                        rightSubLabel = rightSubLabel,
                        showDemoControls = isFlightDemoActive,
                        isDemoPaused = isPreviewPaused,
                        onToggleDemoPause = { isPreviewPaused = !isPreviewPaused },
                        onReplayDemo = {
                            hasReachedCurrentVersion = false
                            demoProgress = 0f
                            isPreviewPaused = false
                            effectRestartSignal++
                        }
                    )
                }

                // Flight Phase Progress Strip (compact glass strip preserved with testTag)
                AnimatedVisibility(
                    visible = isDownloading || isFlightDemoActive,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(180))
                ) {
                    UpdatePhaseGlassStrip(
                        progress = animatedProgress,
                        activePhase = activePhase,
                        accentColor = accent
                    )
                }

                // Stacked Smoked-Glass "What's New" Release Notes Card
                AnimatedVisibility(
                    visible = !isDownloading && !isFlightDemoActive,
                    enter = fadeIn(tween(240)),
                    exit = fadeOut(tween(180))
                ) {
                    WhatsNewSmokedGlassCard(
                        lines = changelogLines.take(6),
                        accent = skyBlue,
                        publishedDate = release.publishedDate
                    )
                }
            }

            // Bottom ColourOS Pill Action Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isDownloading) {
                    DistortionWaveButton(
                        onClick = onPrimaryAction,
                        enabled = !isCheckingUpdates,
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color(0xFF060913),
                            disabledContainerColor = accent.copy(alpha = 0.55f),
                            disabledContentColor = Color(0xFF060913).copy(alpha = 0.8f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("update_primary_button")
                    ) {
                        if (isCheckingUpdates) {
                            CircularProgressIndicator(
                                color = Color(0xFF060913),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = when (stage) {
                                    is AppUpdateStage.ReadyToInstall -> Icons.Rounded.SystemUpdate
                                    else -> Icons.Rounded.Download
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = primaryButtonLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DistortionWaveOutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFF141A28).copy(alpha = 0.78f),
                            contentColor = Color.White
                        ),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("update_not_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (stage) {
                                is AppUpdateStage.Downloading -> "Hide"
                                is AppUpdateStage.ReleasePreview -> "Close"
                                else -> "Cancel"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1
                        )
                    }

                    DistortionWaveOutlinedButton(
                        onClick = onDownloadInBrowser,
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFF141A28).copy(alpha = 0.78f),
                            contentColor = Color.White
                        ),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("update_browser_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInBrowser,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (stage is AppUpdateStage.ReleasePreview) "Releases" else "Browser",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateSmokedPeekCard(
    label: String,
    versionText: String,
    accent: Color,
    widthFraction: Float,
    alpha: Float
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(64.dp)
            .graphicsLayer { this.alpha = alpha }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF111829).copy(alpha = 0.68f), Color(0xFF0A0F1D).copy(alpha = 0.56f))
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.05f))
                ),
                shape = shape
            )
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = versionText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun HeroUpdateGlassCard(
    statusTitle: String,
    subtitle: String,
    accent: Color,
    isCurrentHighlight: Boolean,
    isAnimatingProgress: Boolean,
    isIndeterminate: Boolean,
    progress: Float,
    leftVersion: String,
    leftSubLabel: String,
    rightVersion: String,
    rightSubLabel: String,
    showDemoControls: Boolean,
    isDemoPaused: Boolean,
    onToggleDemoPause: () -> Unit,
    onReplayDemo: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    val percentText = "${(progress * 100f).roundToInt().coerceIn(0, 100)}%"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF111829).copy(alpha = 0.74f),
                        Color(0xFF0A0F1D).copy(alpha = 0.66f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        accent.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
            .padding(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = statusTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            letterSpacing = (-0.4).sp
                        ),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = Color(0xFFDCE2F0).copy(alpha = 0.86f)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.48f),
                    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isCurrentHighlight) Icons.Rounded.AutoAwesome else Icons.Rounded.Flight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            if (isAnimatingProgress) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (isIndeterminate) 0.45f else progress.coerceIn(0f, 1f))
                                .height(7.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Brush.horizontalGradient(listOf(accent, Color(0xFF93C5FD))))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isIndeterminate) "Connecting…" else percentText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                            color = accent
                        )
                        if (showDemoControls) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                DistortionWaveIconButton(
                                    onClick = onToggleDemoPause,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("upgrade_cinema_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (!isDemoPaused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (!isDemoPaused) "Pause preview" else "Resume preview",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                DistortionWaveIconButton(
                                    onClick = onReplayDemo,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("upgrade_cinema_replay_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = "Replay preview",
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dotted horizontal divider echoing ColorOS flight card & Reels Easter Egg
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 16f), 0f)
                )
            }

            // Bold Tabular ETD/ETA-style Version Comparison Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = leftVersion,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            letterSpacing = (-0.6).sp
                        ).tabular(),
                        color = Color.White
                    )
                    Text(
                        text = leftSubLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF94A3B8)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = percentText,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold).tabular(),
                        color = accent
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = rightVersion,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ).tabular(),
                        color = accent
                    )
                    Text(
                        text = rightSubLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdatePhaseGlassStrip(
    progress: Float,
    activePhase: UpgradeFlightPhase,
    accentColor: Color
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF141A28).copy(alpha = 0.72f))
            .border(0.9.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("update_flight_phase_strip"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Takeoff 0%",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (activePhase == UpgradeFlightPhase.TAKEOFF) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (activePhase == UpgradeFlightPhase.TAKEOFF) accentColor else Color(0xFF94A3B8)
        )
        Text(
            text = "Approach 30%",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (activePhase == UpgradeFlightPhase.LANDING) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (activePhase == UpgradeFlightPhase.LANDING) accentColor else Color(0xFF94A3B8)
        )
        Text(
            text = "${(progress * 100f).roundToInt()}% Gate",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (activePhase == UpgradeFlightPhase.GATE || activePhase == UpgradeFlightPhase.LANDED) FontWeight.Bold else FontWeight.Medium
            ).tabular(),
            color = if (activePhase == UpgradeFlightPhase.GATE || activePhase == UpgradeFlightPhase.LANDED) Color.White else Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun WhatsNewSmokedGlassCard(
    lines: List<String>,
    accent: Color,
    publishedDate: String
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF111829).copy(alpha = 0.66f), Color(0xFF0A0F1D).copy(alpha = 0.58f))
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.06f))
                ),
                shape = shape
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "What's New",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            if (publishedDate.isNotBlank()) {
                Text(
                    text = publishedDate,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = accent
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
        ) {
            drawLine(
                color = Color.White.copy(alpha = 0.18f),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 14f), 0f)
            )
        }

        lines.forEach { line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    ),
                    color = Color(0xFFDCE2F0).copy(alpha = 0.88f)
                )
            }
        }
    }
}

/**
 * Wraps the WorldPulse emblem in a download-synced glowing circular progress arc
 * hugging the icon's outer rim with a luminous leading edge spark and pulsing halo.
 */
@Composable
private fun DownloadSyncedGlowingIcon(
    progress: Float,
    isDownloading: Boolean,
    isIndeterminate: Boolean,
    glowColor: Color,
    accentGold: Color,
    phase: Float,
    modifier: Modifier = Modifier
) {
    val boxSize = 52.dp
    Box(
        modifier = modifier.size(boxSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.6.dp.toPx()
            val inset = strokePx + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = arcSize.width / 2f
            val pulse = 0.55f + 0.45f * sin(phase * 4f)

            // Soft glowing edge aura behind icon rim
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = if (isDownloading) 0.48f * pulse else 0.24f),
                        accentGold.copy(alpha = if (isDownloading) 0.16f else 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.54f
                ),
                radius = size.minDimension * 0.54f,
                center = center
            )

            // Subtle base rim track
            drawArc(
                color = Color.White.copy(alpha = 0.18f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Download-synced glowing progress sweep hugging the icon edge
            val startAngle = if (isIndeterminate) (phase * 180f / PI.toFloat()) % 360f - 90f else -90f
            val sweepAngle = when {
                isIndeterminate -> 130f
                else -> (progress.coerceIn(0f, 1f) * 360f).coerceAtLeast(18f)
            }

            // Outer soft glow stroke
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(glowColor.copy(alpha = 0.45f), Color(0xFF93C5FD).copy(alpha = 0.55f), accentGold.copy(alpha = 0.45f)),
                    center = center
                ),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx * 2.2f, cap = StrokeCap.Round)
            )

            // Crisp core glowing edge arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(glowColor, Color.White, accentGold, glowColor),
                    center = center
                ),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Luminous leading-edge spark following the sync progress
            val tipRad = Math.toRadians((startAngle + sweepAngle).toDouble())
            val tipX = center.x + (radius * cos(tipRad)).toFloat()
            val tipY = center.y + (radius * sin(tipRad)).toFloat()
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = 2.6.dp.toPx(),
                center = Offset(tipX, tipY)
            )
            drawCircle(
                color = glowColor.copy(alpha = 0.55f),
                radius = 5.dp.toPx(),
                center = Offset(tipX, tipY)
            )
        }

        GlowingWorldPulseIcon(
            size = 38.dp,
            glowColor = glowColor,
            accentGold = accentGold,
            contentDescription = "WorldPulse download progress emblem"
        )
    }
}

