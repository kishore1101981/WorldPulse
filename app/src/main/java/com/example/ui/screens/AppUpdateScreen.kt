package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.AppUpgradeTracker
import com.example.ui.components.BoeingUpgradeAudioPlayer
import com.example.ui.components.ThemeAmbientParticleBackdrop
import com.example.ui.components.UpgradeEffectsBackdropLayer
import com.example.ui.components.UpgradeFlightPhase
import com.example.ui.components.WavyCircularUpdateRing
import com.example.ui.components.resolveThemeUpdateVisuals
import com.example.ui.components.resolveUpgradeFlightPhase
import com.example.ui.theme.AppThemeOption
import com.example.update.AppUpdateNotifier
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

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
 * Full-screen in-app Automatic Update screen featuring pure Jetpack Compose 0%–100% visual
 * effects (with zero video player):
 * - Centered WorldPulse golden-orbit app emblem
 * - Signature theme-adaptive WavyCircularUpdateRing with counter-harmonic glow & leading spark
 * - UpgradeEffectsBackdropLayer: orbital radar sweep, expanding sonar ripple waves, inward
 *   high-speed telemetry data streams, multi-harmonic aurora wave ribbons, trajectory arc +
 *   gliding jet, and 100% completion starburst
 * - ThemeAmbientParticleBackdrop + progress-synced spatial flight audio cues
 */
@OptIn(ExperimentalLayoutApi::class)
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
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = stage !is AppUpdateStage.Downloading) {
        onDismiss()
    }

    val visuals = remember(themeOption) { resolveThemeUpdateVisuals(themeOption) }
    val scheme = MaterialTheme.colorScheme
    val isLightBg = scheme.background.luminance() > 0.5f
    val bgColor = scheme.background
    val bgElevated = scheme.surfaceVariant
    val primaryText = scheme.onBackground
    val secondaryText = scheme.onSurfaceVariant
    val cardColor = scheme.surface.copy(alpha = if (isLightBg) 0.80f else 0.72f)
    val pillColor = scheme.surface.copy(alpha = if (isLightBg) 0.82f else 0.74f)
    val borderColor = scheme.outlineVariant.copy(alpha = if (isLightBg) 0.78f else 0.65f)
    val accentWave = scheme.primary
    val primaryBtnText = scheme.onPrimary
    val dotColor = scheme.onBackground.copy(alpha = if (isLightBg) 0.05f else 0.06f)
    val themedVisuals = remember(visuals, accentWave, isLightBg) {
        visuals.copy(
            waveColor = accentWave,
            trackColor = accentWave.copy(alpha = if (isLightBg) 0.22f else 0.30f)
        )
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAudioMuted by remember { mutableStateOf(false) }
    var isFlightDemoActive by remember { mutableStateOf(false) }
    var isPreviewPaused by remember { mutableStateOf(false) }
    var demoProgress by remember { mutableFloatStateOf(0f) }
    var effectRestartSignal by remember { mutableIntStateOf(0) }

    val versionTransitionLabel = remember(stage, release.tagName, context) {
        val currentVer = "v${BuildConfig.VERSION_NAME}"
        if (stage !is AppUpdateStage.ReleasePreview) {
            "$currentVer → ${release.tagName}"
        } else {
            val prev = AppUpgradeTracker.getPreviousVersionName(context)
            if (!prev.isNullOrBlank() && "v$prev" != currentVer) {
                "v$prev → $currentVer"
            } else {
                "$currentVer (Build ${BuildConfig.VERSION_CODE})"
            }
        }
    }

    val isDownloading = stage is AppUpdateStage.Downloading
    val isIndeterminate = stage is AppUpdateStage.Downloading && stage.totalBytes <= 0L

    LaunchedEffect(stage) {
        if (stage is AppUpdateStage.Downloading) {
            isFlightDemoActive = false
            isPreviewPaused = false
        }
    }

    // Pure-Compose 0% -> 100% animation clock for ReleasePreview & Flight Demo
    val isSimulatingRun = !isDownloading && (isFlightDemoActive || stage is AppUpdateStage.ReleasePreview)
    LaunchedEffect(isSimulatingRun, isPreviewPaused, isFlightDemoActive, effectRestartSignal) {
        if (!isSimulatingRun) {
            demoProgress = 0f
            return@LaunchedEffect
        }
        val durationMs = 10_500f
        val tickMs = 24L
        var lastNs = System.nanoTime()
        while (isSimulatingRun) {
            if (!isPreviewPaused) {
                val nowNs = System.nanoTime()
                val dtMs = ((nowNs - lastNs) / 1_000_000f).coerceIn(0f, 120f)
                lastNs = nowNs
                val next = (demoProgress + dtMs / durationMs).coerceIn(0f, 1f)
                demoProgress = next
                if (next >= 1f) {
                    if (isFlightDemoActive) {
                        delay(1_800L)
                        isFlightDemoActive = false
                        isPreviewPaused = false
                        demoProgress = 0f
                        break
                    } else {
                        delay(1_400L)
                        demoProgress = 0f
                        lastNs = System.nanoTime()
                    }
                }
            } else {
                lastNs = System.nanoTime()
            }
            delay(tickMs)
        }
    }

    // Single source of truth for ring %, trajectory jet, ripples, ribbons & audio
    val effectiveProgress = when {
        isDownloading && !isIndeterminate -> stage.progress
        isFlightDemoActive -> demoProgress
        stage is AppUpdateStage.ReleasePreview -> demoProgress
        stage is AppUpdateStage.ReadyToInstall -> 1f
        stage is AppUpdateStage.PermissionRequired -> 0.96f
        stage is AppUpdateStage.Ready -> 0f
        else -> 0f
    }.coerceIn(0f, 1f)

    val isActivelyAnimating = isDownloading || (isSimulatingRun && !isPreviewPaused)

    // Real-time synthesized aviation telemetry soundscape synced 0%–100%
    val flightAudioPlayer = remember { BoeingUpgradeAudioPlayer() }
    var isLifecyclePaused by remember { mutableStateOf(false) }

    DisposableEffect(flightAudioPlayer) {
        flightAudioPlayer.start()
        onDispose {
            flightAudioPlayer.release()
        }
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
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(effectiveProgress, isActivelyAnimating, isAudioMuted, isLifecyclePaused) {
        flightAudioPlayer.updateState(
            progress = effectiveProgress,
            activePlayback = isActivelyAnimating && !isLifecyclePaused && effectiveProgress < 0.998f,
            muted = isAudioMuted || isLifecyclePaused,
            volumeLevel = 0.78f
        )
    }

    val activePhase = resolveUpgradeFlightPhase(effectiveProgress)
    val friendlyMessages = remember {
        listOf(
            "Cleared for takeoff · spooling telemetry & streaming your WorldPulse update…",
            "Cruising altitude · accelerating download packets & orbital sync…",
            "Final approach · verifying APK integrity & locking in optimizations…",
            "Taxiing to terminal gate · finalizing package arrival…"
        )
    }
    var quoteIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(isDownloading || isFlightDemoActive) {
        if (isDownloading || isFlightDemoActive) {
            while (true) {
                delay(3_200L)
                quoteIndex = (quoteIndex + 1) % friendlyMessages.size
            }
        }
    }

    val topSubHeader = when {
        isFlightDemoActive -> "Effects Demo"
        stage is AppUpdateStage.Downloading -> "Updating 1 of 1"
        stage is AppUpdateStage.ReleasePreview -> "Installed Release"
        stage is AppUpdateStage.Ready -> "Update Available"
        stage is AppUpdateStage.PermissionRequired -> "Install Permission"
        stage is AppUpdateStage.ReadyToInstall -> "Download Complete"
        else -> "Update Paused"
    }

    val headline = when {
        isFlightDemoActive -> when (activePhase) {
            UpgradeFlightPhase.TAKEOFF -> "0–30%: Takeoff climb & sonar wave spin-up…"
            UpgradeFlightPhase.LANDING -> "30–65%: High-speed orbital stream & aurora sync…"
            UpgradeFlightPhase.GATE -> "65–100%: Gate approach & package lock-in…"
            UpgradeFlightPhase.LANDED -> "Arrived at gate! 100% completion celebration."
        }
        stage is AppUpdateStage.Downloading -> friendlyMessages[quoteIndex]
        stage is AppUpdateStage.ReleasePreview -> "WorldPulse is up to date & cleared for departure."
        stage is AppUpdateStage.Ready -> "A fresh WorldPulse upgrade is cleared for departure."
        stage is AppUpdateStage.PermissionRequired -> "Allow app installs so Android can finish applying the update."
        stage is AppUpdateStage.ReadyToInstall -> "Package verified! Launch the installer to apply the update."
        stage is AppUpdateStage.Error -> stage.message
        else -> "WorldPulse Upgrade"
    }

    val ringPrimaryText = when {
        isDownloading -> if (!isIndeterminate) "${(effectiveProgress * 100f).toInt().coerceIn(0, 100)}%" else "…"
        isFlightDemoActive -> "${(effectiveProgress * 100f).roundToInt().coerceIn(0, 100)}%"
        stage is AppUpdateStage.ReleasePreview -> "${(effectiveProgress * 100f).roundToInt().coerceIn(0, 100)}%"
        stage is AppUpdateStage.ReadyToInstall -> "100%"
        stage is AppUpdateStage.PermissionRequired -> "96%"
        stage is AppUpdateStage.Ready -> "0%"
        else -> "!"
    }

    val ringSubText = when {
        isDownloading -> {
            val dl = AppUpdateNotifier.formatMegabytes(stage.downloadedBytes).ifBlank { "0.0 MB" }
            val tot = AppUpdateNotifier.formatMegabytes(stage.totalBytes)
            if (tot.isNotEmpty()) "$dl / $tot" else "$dl downloaded"
        }
        isFlightDemoActive -> if (effectiveProgress >= 0.995f) {
            "Complete · $versionTransitionLabel"
        } else {
            "Live telemetry · 0–100%"
        }
        stage is AppUpdateStage.ReleasePreview -> "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
        stage is AppUpdateStage.Ready -> {
            val size = AppUpdateNotifier.formatMegabytes(release.assetSizeBytes)
            if (size.isNotBlank()) "${release.tagName} · $size" else release.tagName
        }
        stage is AppUpdateStage.PermissionRequired -> "Enable unknown sources"
        stage is AppUpdateStage.ReadyToInstall -> "Ready to install"
        else -> "Tap Retry below"
    }

    val stageStatusCaption = when {
        isFlightDemoActive -> activePhase.detailCaption
        isCheckingUpdates -> "Checking latest release…"
        !statusHint.isNullOrBlank() -> statusHint
        stage is AppUpdateStage.Downloading -> if (isIndeterminate) {
            "Downloading package…"
        } else {
            activePhase.detailCaption
        }
        stage is AppUpdateStage.ReleasePreview -> "Telemetry preview · ${activePhase.shortTitle}"
        stage is AppUpdateStage.Ready -> "Ready on runway · tap Update now"
        stage is AppUpdateStage.PermissionRequired -> "Waiting for install permission"
        stage is AppUpdateStage.ReadyToInstall -> "Flight landed · verified & ready"
        stage is AppUpdateStage.Error -> "Connection interrupted"
        else -> "Up to date"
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

    val changelogLines = release.changelogItems.ifEmpty {
        listOfNotNull(
            release.notes.takeIf { it.isNotBlank() },
            "Performance improvements, stability fixes, and updated release packaging."
        )
    }

    val showPreviewControls = !isDownloading && (isFlightDemoActive || stage is AppUpdateStage.ReleasePreview)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("app_update_screen"),
        color = bgColor,
        contentColor = primaryText
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Base theme radial gradient + subtle dot matrix
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            bgElevated.copy(alpha = if (isLightBg) 0.55f else 0.42f),
                            bgColor,
                            bgColor
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                        radius = size.maxDimension * 0.72f
                    )
                )
                val stepPx = 18.dp.toPx()
                val dotRadius = 1.2.dp.toPx()
                var y = stepPx * 0.5f
                while (y < size.height) {
                    var x = stepPx * 0.5f
                    while (x < size.width) {
                        drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                        x += stepPx
                    }
                    y += stepPx
                }
            }

            // Multi-layer pure Compose 0%–100% download & telemetry effects
            UpgradeEffectsBackdropLayer(
                progress = effectiveProgress,
                isActivelyAnimating = isActivelyAnimating,
                isPaused = isPreviewPaused,
                visuals = themedVisuals,
                isLightBackground = isLightBg
            )

            // Preserved theme-matched ambient particles floating across the backdrop
            ThemeAmbientParticleBackdrop(visuals = themedVisuals)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar: Status pill + Effects Demo toggle + Sound toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(pillColor)
                            .border(1.dp, borderColor, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accentWave)
                        )
                        Text(
                            text = topSubHeader.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.0.sp
                            ),
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!isDownloading) {
                            OutlinedButton(
                                onClick = {
                                    if (isFlightDemoActive) {
                                        isFlightDemoActive = false
                                        isPreviewPaused = false
                                    } else {
                                        demoProgress = 0f
                                        isPreviewPaused = false
                                        isFlightDemoActive = true
                                        effectRestartSignal++
                                    }
                                },
                                shape = RoundedCornerShape(percent = 50),
                                border = BorderStroke(1.dp, accentWave.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = pillColor,
                                    contentColor = accentWave
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("update_flight_demo_button")
                            ) {
                                Icon(
                                    imageVector = if (isFlightDemoActive) Icons.Rounded.Stop else Icons.Rounded.FlightTakeoff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFlightDemoActive) "Stop" else "Flight Demo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        IconButton(
                            onClick = { isAudioMuted = !isAudioMuted },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(pillColor)
                                .border(1.dp, borderColor, CircleShape)
                                .testTag("update_sound_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isAudioMuted) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = if (isAudioMuted) {
                                    "Unmute upgrade flight audio"
                                } else {
                                    "Mute upgrade flight audio"
                                },
                                tint = if (isAudioMuted) secondaryText else accentWave,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Foreground content centered over the animated Canvas effects
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Centered WorldPulse circular emblem badge
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF040D1A))
                            .border(
                                width = 1.6.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFFBBF24), accentWave, Color(0xFFFDE68A))
                                ),
                                shape = CircleShape
                            )
                            .testTag("update_screen_app_icon"),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_worldpulse_logo_1798104223036),
                            contentDescription = "WorldPulse app icon",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "WorldPulse",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = primaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Track Live. Fly Smarter. Travel Connected.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = accentWave,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("update_app_motto")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 23.sp
                        ),
                        color = primaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Signature Theme-Adaptive Wavy Progress Ring + harmonic glow & comet tip
                    WavyCircularUpdateRing(
                        progress = effectiveProgress,
                        isIndeterminate = isIndeterminate && !isFlightDemoActive,
                        visuals = themedVisuals,
                        centerPrimaryText = ringPrimaryText,
                        centerSubText = ringSubText,
                        primaryTextColor = primaryText,
                        secondaryTextColor = secondaryText,
                        ringSize = if (isDownloading || isFlightDemoActive) 256.dp else 248.dp,
                        snapProgress = isDownloading || isSimulatingRun
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Compact status caption pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(pillColor)
                            .border(0.8.dp, borderColor, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stageStatusCaption,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = accentWave,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val telemetryLabel = when {
                        isDownloading && isIndeterminate -> "Connecting telemetry stream"
                        isDownloading -> "Live 0–100% Telemetry"
                        isFlightDemoActive -> "0–100% Effects Showcase"
                        else -> activePhase.shortTitle
                    }

                    Text(
                        text = "${themeOption.displayName} · ${visuals.particleStyle.label} · $telemetryLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = secondaryText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Takeoff -> Landing -> Gate progress indicator directly mapped to 0%–100%
                    FlightPhaseTimelineStrip(
                        progress = effectiveProgress,
                        activePhase = activePhase,
                        accentColor = accentWave,
                        pillColor = pillColor,
                        borderColor = borderColor,
                        textColor = primaryText,
                        mutedColor = secondaryText
                    )

                    if (showPreviewControls) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(pillColor)
                                .border(0.8.dp, borderColor, RoundedCornerShape(percent = 50))
                                .padding(horizontal = 4.dp)
                        ) {
                            IconButton(
                                onClick = { isPreviewPaused = !isPreviewPaused },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("upgrade_cinema_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (!isPreviewPaused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (!isPreviewPaused) "Pause effects preview" else "Play effects preview",
                                    tint = primaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    demoProgress = 0f
                                    isPreviewPaused = false
                                    effectRestartSignal++
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("upgrade_cinema_replay_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = "Replay effects from 0%",
                                    tint = accentWave,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = !isDownloading && !isFlightDemoActive,
                        enter = fadeIn(tween(240)),
                        exit = fadeOut(tween(180))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(18.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                UpdateMetaChip(
                                    text = "Version: $versionTransitionLabel",
                                    containerColor = accentWave.copy(alpha = if (isLightBg) 0.16f else 0.24f),
                                    borderColor = accentWave.copy(alpha = 0.72f),
                                    contentColor = primaryText
                                )
                                if (release.publishedDate.isNotBlank()) {
                                    UpdateMetaChip(
                                        text = release.publishedDate,
                                        containerColor = pillColor,
                                        borderColor = borderColor,
                                        contentColor = secondaryText
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(cardColor)
                                    .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "What's new",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = primaryText
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = borderColor)
                                Spacer(modifier = Modifier.height(10.dp))
                                changelogLines.take(6).forEachIndexed { idx, line ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = if (idx == changelogLines.lastIndex) 0.dp else 8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = accentWave,
                                            modifier = Modifier.padding(end = 8.dp)
                                        )
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp
                                            ),
                                            color = primaryText.copy(alpha = 0.92f),
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom action pills
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (stage !is AppUpdateStage.Downloading) {
                        Button(
                            onClick = onPrimaryAction,
                            enabled = !isCheckingUpdates,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentWave,
                                contentColor = primaryBtnText,
                                disabledContainerColor = accentWave.copy(alpha = 0.55f),
                                disabledContentColor = primaryBtnText.copy(alpha = 0.85f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("update_primary_button")
                        ) {
                            if (isCheckingUpdates) {
                                CircularProgressIndicator(
                                    color = primaryBtnText,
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
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = pillColor,
                                contentColor = primaryText
                            ),
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("update_not_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = primaryText,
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
                                color = primaryText,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onDownloadInBrowser,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = pillColor,
                                contentColor = primaryText
                            ),
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("update_browser_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInBrowser,
                                contentDescription = null,
                                tint = primaryText,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (stage is AppUpdateStage.ReleasePreview) "Releases" else "Browser",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = primaryText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlightPhaseTimelineStrip(
    progress: Float,
    activePhase: UpgradeFlightPhase,
    accentColor: Color,
    pillColor: Color,
    borderColor: Color,
    textColor: Color,
    mutedColor: Color
) {
    val clamped = progress.coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(pillColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("update_flight_phase_strip"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(accentColor.copy(alpha = 0.18f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(6.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(accentColor)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Takeoff 0%",
                fontSize = 10.sp,
                fontWeight = if (activePhase == UpgradeFlightPhase.TAKEOFF) FontWeight.Bold else FontWeight.Medium,
                color = if (activePhase == UpgradeFlightPhase.TAKEOFF) accentColor else mutedColor
            )
            Text(
                text = "Approach 30%",
                fontSize = 10.sp,
                fontWeight = if (activePhase == UpgradeFlightPhase.LANDING) FontWeight.Bold else FontWeight.Medium,
                color = if (activePhase == UpgradeFlightPhase.LANDING) accentColor else mutedColor
            )
            Text(
                text = "Gate 65–100%",
                fontSize = 10.sp,
                fontWeight = if (activePhase == UpgradeFlightPhase.GATE || activePhase == UpgradeFlightPhase.LANDED) FontWeight.Bold else FontWeight.Medium,
                color = if (activePhase == UpgradeFlightPhase.GATE || activePhase == UpgradeFlightPhase.LANDED) textColor else mutedColor
            )
        }
    }
}

@Composable
private fun UpdateMetaChip(
    text: String,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(containerColor)
            .border(width = 0.75.dp, color = borderColor, shape = RoundedCornerShape(percent = 50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}
