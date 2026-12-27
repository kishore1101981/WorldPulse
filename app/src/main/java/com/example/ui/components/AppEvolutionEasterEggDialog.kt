package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.update.AppUpdateNotifier
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private const val OVERTURE_DURATION_SEC = 2.1f
private const val PER_VERSION_DURATION_SEC = 1.65f
private const val FINALE_DURATION_SEC = 4.4f
private const val FADE_OUT_DURATION_SEC = 0.65f

private data class FireworkShell(
    val launchXNorm: Float,
    val peakXNorm: Float,
    val peakYNorm: Float,
    val startSec: Float,
    val launchDurSec: Float,
    val burstDurSec: Float,
    val color: Color,
    val secondaryColor: Color,
    val rayCount: Int,
    val seed: Float
)

private val finaleFireworkShells = listOf(
    FireworkShell(0.18f, 0.22f, 0.24f, 0.05f, 0.48f, 1.45f, Color(0xFFFBBF24), Color(0xFFFFFFFF), 22, 1.1f),
    FireworkShell(0.82f, 0.78f, 0.26f, 0.22f, 0.50f, 1.50f, Color(0xFF38BDF8), Color(0xFFE0F2FE), 24, 2.3f),
    FireworkShell(0.50f, 0.50f, 0.17f, 0.55f, 0.52f, 1.60f, Color(0xFFF43F5E), Color(0xFFFDE68A), 26, 3.7f),
    FireworkShell(0.14f, 0.20f, 0.42f, 1.10f, 0.45f, 1.40f, Color(0xFF34D399), Color(0xFFA7F3D0), 20, 4.9f),
    FireworkShell(0.86f, 0.80f, 0.40f, 1.32f, 0.48f, 1.45f, Color(0xFFC084FC), Color(0xFFF5D0FE), 22, 6.2f),
    FireworkShell(0.32f, 0.34f, 0.20f, 1.78f, 0.46f, 1.45f, Color(0xFF22D3EE), Color(0xFFFBBF24), 24, 7.5f),
    FireworkShell(0.68f, 0.66f, 0.22f, 2.02f, 0.46f, 1.45f, Color(0xFFFB923C), Color(0xFFFFFFFF), 22, 8.8f),
    FireworkShell(0.48f, 0.50f, 0.28f, 2.48f, 0.50f, 1.55f, Color(0xFFF59E0B), Color(0xFF38BDF8), 28, 10.1f)
)

/**
 * Marvel/Avengers-inspired cinematic Version Evolution reel targeting 120 FPS
 * (automatically falling back to 60 FPS on 60Hz displays via [withFrameNanos]).
 *
 * Features:
 * - Zero-asset Mission: Impossible-style 5/4 synthesized soundtrack + orchestral brass,
 *   timpani rolls, deep bass impacts, comic page flips, paper snaps, and firework bursts
 * - Rich era interface previews combining real bundled app artwork and live UI overlays
 * - Interactive Previous, Pause/Play, and Next playback controls at the bottom
 * - Synchronized glowing horizontal timeline scrollbar with clickable milestone pills
 * - Grand finale reveal of the current WorldPulse app name & logo with animated fireworks
 * - Automatic exit smoothly returning to the main app when finished
 */
@Composable
fun AppEvolutionEasterEggDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val entries = remember { EvolutionTimelineStore.mergedEntries(context) }
    val majorVersions = remember {
        setOf("v2.0", "v3.0", "v3.5", "v3.11.0", "v3.12.0", "v3.13.0")
    }
    val targetFps = remember(view) {
        val hz = view.display?.refreshRate ?: 60f
        if (hz >= 90f) 120 else 60
    }

    val sequenceStartSec = OVERTURE_DURATION_SEC
    val sequenceEndSec = sequenceStartSec + entries.size * PER_VERSION_DURATION_SEC
    val totalDurationSec = sequenceEndSec + FINALE_DURATION_SEC

    val audioPlayer = remember { CinematicEvolutionAudioPlayer() }
    val speedOptions = remember { listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f, 4.0f, 6.0f, 8.0f) }
    var speedIndex by remember { mutableIntStateOf(3) } // Always start at 2× (normal sound baseline)
    val playbackSpeed = speedOptions[speedIndex]
    var isMuted by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var fxClockSec by remember { mutableFloatStateOf(0f) }
    var lastTriggeredIndex by remember { mutableIntStateOf(-1) }
    var overtureImpactPlayed by remember { mutableStateOf(false) }
    var overtureTimpaniPlayed by remember { mutableStateOf(false) }
    var overtureBrassPlayed by remember { mutableStateOf(false) }
    var finalePlayed by remember { mutableStateOf(false) }
    var firedShellCount by remember { mutableIntStateOf(0) }
    var hasExited by remember { mutableStateOf(false) }

    // Background sync so future GitHub releases automatically appear on subsequent plays
    LaunchedEffect(Unit) {
        runCatching {
            val releases = AppUpdateNotifier.fetchAllReleases(limit = 30)
            EvolutionTimelineStore.syncFromReleases(context, releases)
        }
    }

    DisposableEffect(Unit) {
        audioPlayer.startSoundtrack()
        onDispose {
            audioPlayer.release()
        }
    }

    LaunchedEffect(isMuted) {
        audioPlayer.setMuted(isMuted)
    }
    LaunchedEffect(isPaused) {
        audioPlayer.setPaused(isPaused)
    }
    LaunchedEffect(playbackSpeed) {
        audioPlayer.setPlaybackSpeed(playbackSpeed)
    }

    // Continuous 120 FPS / 60 FPS native-vsync timeline clock
    LaunchedEffect(totalDurationSec, isPaused, playbackSpeed) {
        var lastFrameNanos = 0L
        while (!hasExited) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastFrameNanos = frameNanos
                fxClockSec += dt * (if (isPaused) 1f else playbackSpeed)
                if (!isPaused) {
                    elapsedSec = (elapsedSec + dt * playbackSpeed).coerceAtMost(totalDurationSec)
                }
            }
            if (!isPaused && elapsedSec >= totalDurationSec && !hasExited) {
                hasExited = true
                audioPlayer.release()
                onDismiss()
            }
        }
    }

    // Compute current act & active version index
    val isOverture = elapsedSec < sequenceStartSec
    val isFinale = elapsedSec >= sequenceEndSec
    val activeIndex = if (!isOverture && !isFinale && entries.isNotEmpty()) {
        ((elapsedSec - sequenceStartSec) / PER_VERSION_DURATION_SEC)
            .toInt()
            .coerceIn(0, entries.lastIndex)
    } else if (isFinale) {
        entries.lastIndex.coerceAtLeast(0)
    } else {
        0
    }
    val localVersionProgress = if (!isOverture && !isFinale) {
        ((elapsedSec - sequenceStartSec) - activeIndex * PER_VERSION_DURATION_SEC) / PER_VERSION_DURATION_SEC
    } else {
        0f
    }.coerceIn(0f, 1f)
    val finaleProgress = ((elapsedSec - sequenceEndSec) / FINALE_DURATION_SEC).coerceIn(0f, 1f)
    val finaleElapsedSec = (elapsedSec - sequenceEndSec).coerceAtLeast(0f)

    // Continuously modulate the soundtrack to match version era & card flip movement
    LaunchedEffect(elapsedSec, localVersionProgress, isOverture, isFinale) {
        val timelinePct = ((elapsedSec - sequenceStartSec) / (sequenceEndSec - sequenceStartSec).coerceAtLeast(1f))
            .coerceIn(0f, 1f)
        val flipMotionEnergy = when {
            isOverture -> (1f - (elapsedSec / OVERTURE_DURATION_SEC)).coerceIn(0f, 1f) * 0.85f
            isFinale -> (1f - finaleProgress).coerceIn(0f, 1f)
            localVersionProgress < 0.20f -> (1f - localVersionProgress / 0.20f).coerceIn(0f, 1f)
            localVersionProgress > 0.84f -> ((localVersionProgress - 0.84f) / 0.16f).coerceIn(0f, 1f)
            else -> 0.08f
        }
        audioPlayer.updateVersionMotion(
            timelineProgress = timelinePct,
            cardMotionEnergy = flipMotionEnergy,
            isFinale = isFinale
        )
    }

    // Jump helpers for Previous / Next / Timeline pill click
    fun jumpToVersion(index: Int) {
        if (entries.isEmpty()) return
        val clamped = index.coerceIn(0, entries.lastIndex)
        // Land at 0.34f inside the card so it's flat, crisp, and all detail strips are visible
        val settleOffset = if (isPaused) 0.42f else 0.01f
        elapsedSec = sequenceStartSec + (clamped + settleOffset) * PER_VERSION_DURATION_SEC
        lastTriggeredIndex = -1
        finalePlayed = false
        firedShellCount = 0
    }

    fun jumpToPrevious() {
        when {
            isFinale -> jumpToVersion(entries.lastIndex)
            isOverture -> jumpToVersion(0)
            activeIndex <= 0 -> jumpToVersion(0)
            else -> jumpToVersion(activeIndex - 1)
        }
    }

    fun jumpToNext() {
        when {
            isOverture -> jumpToVersion(0)
            !isFinale && activeIndex < entries.lastIndex -> jumpToVersion(activeIndex + 1)
            !isFinale -> {
                elapsedSec = sequenceEndSec + 0.01f
                finalePlayed = false
                firedShellCount = 0
            }
            else -> {
                if (!hasExited) {
                    hasExited = true
                    audioPlayer.release()
                    onDismiss()
                }
            }
        }
    }

    // Synchronized cinematic audio cues
    LaunchedEffect(elapsedSec >= 0.02f) {
        if (elapsedSec >= 0.02f && !overtureImpactPlayed) {
            overtureImpactPlayed = true
            launch { audioPlayer.playBassImpact() }
        }
    }
    LaunchedEffect(elapsedSec >= 0.18f) {
        if (elapsedSec >= 0.18f && !overtureTimpaniPlayed) {
            overtureTimpaniPlayed = true
            launch { audioPlayer.playTimpaniRoll() }
        }
    }
    LaunchedEffect(elapsedSec >= 1.1f) {
        if (elapsedSec >= 1.1f && !overtureBrassPlayed) {
            overtureBrassPlayed = true
            launch { audioPlayer.playBrassAccent() }
        }
    }
    LaunchedEffect(activeIndex, isOverture, isFinale) {
        if (!isOverture && !isFinale && entries.isNotEmpty() && activeIndex != lastTriggeredIndex) {
            lastTriggeredIndex = activeIndex
            val entry = entries[activeIndex]
            launch { audioPlayer.playPageFlipAndSnap() }
            when {
                activeIndex == entries.lastIndex -> {
                    launch { audioPlayer.playBassImpact() }
                    launch { audioPlayer.playBrassAccent() }
                }
                entry.version in majorVersions -> {
                    launch { audioPlayer.playTimpaniRoll() }
                    launch { audioPlayer.playBrassAccent() }
                }
                activeIndex % 4 == 0 -> {
                    launch { audioPlayer.playBassImpact() }
                }
            }
        }
    }
    LaunchedEffect(isFinale) {
        if (isFinale && !finalePlayed) {
            finalePlayed = true
            launch { audioPlayer.playFinaleFanfare() }
        }
    }
    LaunchedEffect(finaleElapsedSec, isFinale) {
        if (isFinale) {
            val detonated = finaleFireworkShells.count { finaleElapsedSec >= it.startSec + it.launchDurSec }
            if (detonated > firedShellCount) {
                firedShellCount = detonated
                launch { audioPlayer.playFireworkBurst() }
            }
        }
    }

    val currentEntry = entries.getOrNull(activeIndex)
    val accentColor = when {
        isOverture -> Color(0xFFEF4444)
        isFinale -> Color(0xFF38BDF8)
        currentEntry != null -> currentEntry.accentColor
        else -> Color(0xFF38BDF8)
    }

    // Smooth exit fade during the final 0.65 seconds (only while playing)
    val exitFadeAlpha = if (!isPaused && elapsedSec > totalDurationSec - FADE_OUT_DURATION_SEC) {
        ((totalDurationSec - elapsedSec) / FADE_OUT_DURATION_SEC).coerceIn(0f, 1f)
    } else {
        1f
    }
    val exitScale = 1f + (1f - exitFadeAlpha) * 0.04f

    Dialog(
        onDismissRequest = {
            if (!hasExited) {
                hasExited = true
                audioPlayer.release()
                onDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF04060D))
                .graphicsLayer {
                    alpha = exitFadeAlpha
                    scaleX = exitScale
                    scaleY = exitScale
                }
                .testTag("evolution_cinema_dialog")
        ) {
            // Dynamic cinematic background VFX + animated fireworks during Finale
            CinematicBackdropCanvas(
                fxClockSec = fxClockSec,
                accentColor = accentColor,
                isOverture = isOverture,
                isFinale = isFinale,
                localProgress = localVersionProgress,
                finaleElapsedSec = finaleElapsedSec,
                modifier = Modifier.fillMaxSize()
            )

            // Main content layer
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top HUD bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "WORLDPULSE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.4.sp
                                ),
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = accentColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "${targetFps} FPS",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = lerp(accentColor, Color.White, 0.35f),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (isPaused) {
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = Color(0xFFF59E0B).copy(alpha = 0.24f),
                                    border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = "PAUSED",
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFDE68A),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = when {
                                isOverture -> "EVOLUTION CHRONICLE · v1.0 → v${BuildConfig.VERSION_NAME}"
                                isFinale -> "GRAND FINALE · ${entries.size} MILESTONES"
                                else -> "ERA ${activeIndex + 1} OF ${entries.size} · ${currentEntry?.releaseDate.orEmpty()}"
                            },
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.testTag("easter_egg_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = if (isMuted) "Unmute soundtrack" else "Mute soundtrack",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                if (!hasExited) {
                                    hasExited = true
                                    scope.launch { audioPlayer.release() }
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.testTag("easter_egg_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Version Evolution",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Center cinematic stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isOverture -> {
                            OvertureTitleStage(
                                progress = (elapsedSec / OVERTURE_DURATION_SEC).coerceIn(0f, 1f),
                                density = density
                            )
                        }
                        isFinale -> {
                            GrandFinaleLogoReveal(
                                versionCount = entries.size,
                                progress = finaleProgress,
                                fxClockSec = fxClockSec,
                                density = density
                            )
                        }
                        currentEntry != null -> {
                            VersionFlipbookCard(
                                entry = currentEntry,
                                isMajor = currentEntry.version in majorVersions || activeIndex == entries.lastIndex,
                                localProgress = localVersionProgress,
                                fxClockSec = fxClockSec,
                                density = density
                            )
                        }
                    }
                }

                // Bottom section: glowing synchronized horizontal timeline + playback controls
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlowingHorizontalTimeline(
                        totalProgress = (elapsedSec / totalDurationSec).coerceIn(0f, 1f),
                        entries = entries,
                        activeIndex = if (isOverture) -1 else activeIndex,
                        accentColor = accentColor,
                        isFinale = isFinale,
                        pulseSec = fxClockSec,
                        onSelectVersion = { idx -> jumpToVersion(idx) }
                    )

                    PlaybackControlBar(
                        isPaused = isPaused,
                        playbackSpeed = playbackSpeed,
                        accentColor = accentColor,
                        onPrevious = ::jumpToPrevious,
                        onTogglePause = { isPaused = !isPaused },
                        onNext = ::jumpToNext,
                        onCycleSpeed = { speedIndex = (speedIndex + 1) % speedOptions.size }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaybackControlBar(
    isPaused: Boolean,
    playbackSpeed: Float,
    accentColor: Color,
    onPrevious: () -> Unit,
    onTogglePause: () -> Unit,
    onNext: () -> Unit,
    onCycleSpeed: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color(0xFF0C1324).copy(alpha = 0.88f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("easter_egg_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous version",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Surface(
                    onClick = onTogglePause,
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.92f),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(50.dp)
                        .testTag("easter_egg_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (isPaused) "Play evolution" else "Pause evolution",
                            tint = Color(0xFF04060D),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("easter_egg_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next version",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                val speedLabel = if (playbackSpeed % 1f == 0f) {
                    "${playbackSpeed.toInt()}×"
                } else {
                    "${playbackSpeed}×"
                }
                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(percent = 50),
                    color = accentColor.copy(alpha = if (playbackSpeed != 2f) 0.28f else 0.14f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (playbackSpeed != 2f) accentColor else Color.White.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("easter_egg_speed_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Playback speed $speedLabel",
                            tint = if (playbackSpeed != 2f) lerp(accentColor, Color.White, 0.4f) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = speedLabel,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CinematicBackdropCanvas(
    fxClockSec: Float,
    accentColor: Color,
    isOverture: Boolean,
    isFinale: Boolean,
    localProgress: Float,
    finaleElapsedSec: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.5f, size.height * 0.45f)
        val maxDim = size.maxDimension

        // Radial epic glow behind stage
        val glowAlpha = when {
            isOverture -> 0.28f + 0.20f * sin(fxClockSec * 3.5f).coerceAtLeast(0f)
            isFinale -> 0.34f + 0.16f * sin(fxClockSec * 2.8f).coerceAtLeast(0f)
            else -> 0.20f + 0.16f * (1f - localProgress).pow(2)
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = glowAlpha),
                    accentColor.copy(alpha = glowAlpha * 0.28f),
                    Color.Transparent
                ),
                center = center,
                radius = maxDim * 0.56f
            ),
            radius = maxDim * 0.56f,
            center = center
        )

        // Sweeping volumetric spotlight rays
        val rayCount = 8
        for (i in 0 until rayCount) {
            val baseAngle = (i * (2f * PI.toFloat() / rayCount)) + fxClockSec * 0.16f
            val end = Offset(
                center.x + cos(baseAngle) * maxDim * 0.72f,
                center.y + sin(baseAngle) * maxDim * 0.72f
            )
            drawLine(
                color = accentColor.copy(alpha = if (i % 2 == 0) 0.07f else 0.035f),
                start = center,
                end = end,
                strokeWidth = 42f,
                cap = StrokeCap.Round
            )
        }

        // Impact speed-lines during comic page flip entry
        if (!isOverture && !isFinale && localProgress < 0.22f) {
            val burstAlpha = (1f - localProgress / 0.22f) * 0.42f
            val lines = 22
            for (i in 0 until lines) {
                val angle = i * (2f * PI.toFloat() / lines) + sin(i * 13f) * 0.06f
                val innerR = maxDim * (0.18f + localProgress * 0.55f)
                val outerR = maxDim * 0.62f
                drawLine(
                    color = lerp(accentColor, Color.White, 0.4f).copy(alpha = burstAlpha),
                    start = Offset(center.x + cos(angle) * innerR, center.y + sin(angle) * innerR),
                    end = Offset(center.x + cos(angle) * outerR, center.y + sin(angle) * outerR),
                    strokeWidth = if (i % 3 == 0) 3.2f else 1.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Grand Finale physics-based animated fireworks show
        if (isFinale) {
            drawFireworksShow(
                finaleElapsedSec = finaleElapsedSec,
                center = center,
                maxDim = maxDim
            )
        }

        // Floating golden/accent cinematic embers
        val emberCount = 26
        for (i in 0 until emberCount) {
            val seed = i * 37.3f
            val speed = 0.045f + (i % 5) * 0.015f
            val xNorm = ((sin(seed) * 0.5f + 0.5f) + sin(fxClockSec * 0.45f + seed) * 0.04f).coerceIn(0f, 1f)
            val yNorm = (1f - ((fxClockSec * speed + (i * 0.09f)) % 1f))
            val radius = 1.6f + (i % 4) * 1.1f
            val alpha = (0.20f + 0.42f * sin(fxClockSec * 2.5f + seed).coerceAtLeast(0f)) *
                (if (yNorm < 0.15f) yNorm / 0.15f else 1f)
            drawCircle(
                color = if (i % 3 == 0) Color.White.copy(alpha = alpha) else accentColor.copy(alpha = alpha),
                radius = radius,
                center = Offset(xNorm * size.width, yNorm * size.height)
            )
        }
    }
}

private fun DrawScope.drawFireworksShow(
    finaleElapsedSec: Float,
    center: Offset,
    maxDim: Float
) {
    // Dual expanding shockwave rings at the start of the reveal
    val waveP = (finaleElapsedSec / 2.2f).coerceIn(0f, 1f)
    if (waveP < 1f) {
        val r1 = maxDim * 0.06f + waveP * maxDim * 0.56f
        val a1 = (1f - waveP) * 0.55f
        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = a1),
            radius = r1,
            center = center,
            style = Stroke(width = 4.5f * a1 + 1f)
        )
    }

    val burstMaxRadius = size.minDimension * 0.30f
    for (shell in finaleFireworkShells) {
        val t = finaleElapsedSec - shell.startSec
        if (t < 0f) continue

        val peak = Offset(shell.peakXNorm * size.width, shell.peakYNorm * size.height)
        if (t < shell.launchDurSec) {
            // Ascending comet rocket trail
            val u = (t / shell.launchDurSec).coerceIn(0f, 1f)
            val easeU = 1f - (1f - u).pow(2)
            val startX = shell.launchXNorm * size.width
            val cur = Offset(
                x = startX + (peak.x - startX) * easeU,
                y = size.height * (1f - easeU * (1f - shell.peakYNorm))
            )
            val tail = Offset(
                x = cur.x - (peak.x - startX) * 0.09f,
                y = cur.y + size.height * 0.08f
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, shell.color.copy(alpha = 0.85f), Color.White),
                    start = tail,
                    end = cur
                ),
                start = tail,
                end = cur,
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
            drawCircle(Color.White, 4.2f, cur)
        } else {
            val bt = t - shell.launchDurSec
            if (bt > shell.burstDurSec) continue
            val p = (bt / shell.burstDurSec).coerceIn(0f, 1f)
            val ease = 1f - (1f - p).pow(3)
            val fade = (1f - p).pow(1.4f)
            val gravityDroop = bt * bt * 68f

            // Initial flash halo at detonation center
            if (p < 0.25f) {
                val flashAlpha = (1f - p / 0.25f) * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = flashAlpha), shell.color.copy(alpha = flashAlpha * 0.5f), Color.Transparent),
                        center = peak,
                        radius = burstMaxRadius * 0.65f
                    ),
                    radius = burstMaxRadius * 0.65f,
                    center = peak
                )
            }

            // Outer & inner chrysanthemum spark rays
            for (r in 0 until shell.rayCount) {
                val angle = (r * (2f * PI.toFloat() / shell.rayCount)) + sin(shell.seed + r * 3.1f) * 0.08f
                val lenScale = 0.72f + 0.28f * sin(shell.seed * 2f + r * 4.7f).coerceAtLeast(0f)
                val dist = burstMaxRadius * ease * lenScale
                val prevDist = dist * 0.62f

                val head = Offset(
                    x = peak.x + cos(angle) * dist,
                    y = peak.y + sin(angle) * dist + gravityDroop
                )
                val tail = Offset(
                    x = peak.x + cos(angle) * prevDist,
                    y = peak.y + sin(angle) * prevDist + gravityDroop * 0.58f
                )
                val sparkColor = if (r % 2 == 0) shell.color else shell.secondaryColor
                drawLine(
                    color = sparkColor.copy(alpha = fade * 0.92f),
                    start = tail,
                    end = head,
                    strokeWidth = (2.8f * fade + 1.0f),
                    cap = StrokeCap.Round
                )

                // Twinkling glitter tip
                val twinkle = 0.55f + 0.45f * sin(finaleElapsedSec * 28f + r * 5.2f + shell.seed).coerceAtLeast(0f)
                drawCircle(
                    color = Color.White.copy(alpha = fade * twinkle),
                    radius = 2.6f * fade + 0.9f,
                    center = head
                )

                // Inner secondary ring sparks
                if (r % 2 == 0) {
                    val innerDist = dist * 0.48f
                    val innerHead = Offset(
                        x = peak.x + cos(angle + 0.14f) * innerDist,
                        y = peak.y + sin(angle + 0.14f) * innerDist + gravityDroop * 0.45f
                    )
                    drawCircle(
                        color = lerp(shell.secondaryColor, Color.White, 0.4f).copy(alpha = fade * 0.85f),
                        radius = 2.2f * fade + 0.8f,
                        center = innerHead
                    )
                }
            }
        }
    }
}

@Composable
private fun OvertureTitleStage(
    progress: Float,
    density: Float
) {
    val eased = 1f - (1f - progress).pow(3)
    val scale = 1.48f - eased * 0.44f
    val rotX = -14f * (1f - eased)
    val rotY = sin(progress * PI.toFloat()) * 12f
    val titleAlpha = (progress / 0.18f).coerceIn(0f, 1f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .graphicsLayer {
                cameraDistance = 16f * density
                scaleX = scale
                scaleY = scale
                rotationX = rotX
                rotationY = rotY
                alpha = titleAlpha
            }
            .padding(horizontal = 20.dp)
    ) {
        ExtrudedWordmark(
            title = "WORLDPULSE",
            accentColor = Color(0xFFEF4444),
            secondaryAccent = Color(0xFFF59E0B)
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0E1629).copy(alpha = 0.84f),
            border = BorderStroke(1.2.dp, Color(0xFFEF4444).copy(alpha = 0.72f))
        ) {
            Text(
                text = "VERSION EVOLUTION\nv1.0  →  v${BuildConfig.VERSION_NAME}",
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                lineHeight = 19.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun GrandFinaleLogoReveal(
    versionCount: Int,
    progress: Float,
    fxClockSec: Float,
    density: Float
) {
    val eased = 1f - (1f - (progress / 0.35f).coerceIn(0f, 1f)).pow(3)
    val scale = 0.72f + eased * 0.28f
    val alphaIn = (progress / 0.16f).coerceIn(0f, 1f)
    val pulse = 0.5f + 0.5f * sin(fxClockSec * 4.2f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .graphicsLayer {
                cameraDistance = 16f * density
                scaleX = scale
                scaleY = scale
                alpha = alphaIn
            }
            .padding(horizontal = 20.dp)
            .testTag("evolution_finale_reveal")
    ) {
        // Grand circular glowing frame revealing the actual WorldPulse logo
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(164.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val r = size.minDimension * 0.49f
                // Soft outer aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.55f + 0.25f * pulse),
                            Color(0xFFF59E0B).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = r * 1.18f
                    ),
                    radius = r * 1.18f,
                    center = c
                )
                // Orbiting luminous halo arcs
                val rot = fxClockSec * 75f
                drawArc(
                    color = Color(0xFF38BDF8),
                    startAngle = rot,
                    sweepAngle = 115f,
                    useCenter = false,
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFFFBBF24),
                    startAngle = rot + 180f,
                    sweepAngle = 95f,
                    useCenter = false,
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
            }

            Image(
                painter = painterResource(id = R.drawable.img_worldpulse_logo_1798104223036),
                contentDescription = "WorldPulse app logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(134.dp)
                    .clip(CircleShape)
            )
        }

        ExtrudedWordmark(
            title = "WorldPulse",
            accentColor = Color(0xFF38BDF8),
            secondaryAccent = Color(0xFFFBBF24)
        )

        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color(0xFF0E1629).copy(alpha = 0.86f),
            border = BorderStroke(1.4.dp, Color(0xFF34D399).copy(alpha = 0.8f))
        ) {
            Text(
                text = "v${BuildConfig.VERSION_NAME}  ·  $versionCount MILESTONES  ·  STILL EVOLVING",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun ExtrudedWordmark(
    title: String,
    accentColor: Color,
    secondaryAccent: Color
) {
    Box(contentAlignment = Alignment.Center) {
        for (depth in 6 downTo 1) {
            Text(
                text = title,
                fontSize = 39.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.6.sp,
                color = lerp(accentColor, Color.Black, 0.35f + depth * 0.08f),
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    translationX = depth * 1.3f
                    translationY = depth * 2.0f
                }
            )
        }
        Text(
            text = title,
            fontSize = 39.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.6.sp,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displaySmall.copy(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        lerp(accentColor, Color.White, 0.48f),
                        secondaryAccent,
                        Color.White
                    )
                ),
                shadow = Shadow(
                    color = accentColor.copy(alpha = 0.9f),
                    offset = Offset(0f, 0f),
                    blurRadius = 26f
                )
            )
        )
    }
}

@Composable
private fun VersionFlipbookCard(
    entry: VersionEvolutionEntry,
    isMajor: Boolean,
    localProgress: Float,
    fxClockSec: Float,
    density: Float
) {
    val enterT = (localProgress / 0.16f).coerceIn(0f, 1f)
    val enterEase = 1f - (1f - enterT).pow(3)
    val exitT = ((localProgress - 0.86f) / 0.14f).coerceIn(0f, 1f)
    val exitEase = exitT.pow(2)

    val rotY = (1f - enterEase) * -68f + exitEase * 62f
    val rotX = (1f - enterEase) * 8f - exitEase * 6f
    val scale = (0.88f + enterEase * 0.12f) * (1f + localProgress * 0.025f) * (1f - exitEase * 0.12f)
    val cardAlpha = (enterEase * 1.15f).coerceIn(0f, 1f) * (1f - exitEase)
    val slideX = (1f - enterEase) * 65f - exitEase * 75f

    val accent = entry.accentColor
    val glareAlpha = (1f - abs(localProgress - 0.12f) / 0.16f).coerceIn(0f, 1f) * 0.24f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val wideLayout = maxWidth >= 560.dp

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF090F1E).copy(alpha = 0.94f),
            border = BorderStroke(
                width = if (isMajor) 2.dp else 1.4.dp,
                brush = Brush.linearGradient(
                    listOf(accent, Color.White.copy(alpha = 0.4f), accent.copy(alpha = 0.55f))
                )
            ),
            shadowElevation = 22.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    cameraDistance = 16f * density
                    rotationY = rotY
                    rotationX = rotX
                    scaleX = scale
                    scaleY = scale
                    translationX = slideX
                    alpha = cardAlpha
                }
                .testTag("evolution_card_${entry.version}")
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (glareAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = glareAlpha),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                if (wideLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VersionUiMockup(
                            version = entry.version,
                            accentColor = accent,
                            timeSec = fxClockSec,
                            modifier = Modifier.width(142.dp)
                        )
                        VersionDetailsColumn(
                            entry = entry,
                            isMajor = isMajor,
                            accent = accent,
                            localProgress = localProgress,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VersionUiMockup(
                                version = entry.version,
                                accentColor = accent,
                                timeSec = fxClockSec,
                                modifier = Modifier.width(122.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VersionHeaderBadges(entry = entry, isMajor = isMajor, accent = accent)
                                Text(
                                    text = entry.uniqueName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.4).sp
                                    ),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MilestoneDetailStrip(
                                icon = Icons.Rounded.AutoAwesome,
                                label = "NEW",
                                text = entry.newFeatures.joinToString(" · "),
                                tint = accent,
                                reveal = ((localProgress - 0.06f) / 0.14f).coerceIn(0f, 1f)
                            )
                            MilestoneDetailStrip(
                                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                label = "BETTER",
                                text = entry.improvements.joinToString(" · "),
                                tint = Color(0xFF38BDF8),
                                reveal = ((localProgress - 0.14f) / 0.14f).coerceIn(0f, 1f)
                            )
                            MilestoneDetailStrip(
                                icon = Icons.Rounded.BugReport,
                                label = "FIXED",
                                text = entry.fixes.joinToString(" · "),
                                tint = Color(0xFF34D399),
                                reveal = ((localProgress - 0.22f) / 0.14f).coerceIn(0f, 1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VersionDetailsColumn(
    entry: VersionEvolutionEntry,
    isMajor: Boolean,
    accent: Color,
    localProgress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        VersionHeaderBadges(entry = entry, isMajor = isMajor, accent = accent)
        Text(
            text = entry.uniqueName,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            ),
            color = Color.White,
            maxLines = 2
        )
        Text(
            text = entry.tagline,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
            maxLines = 2
        )
        Spacer(modifier = Modifier.height(2.dp))
        MilestoneDetailStrip(
            icon = Icons.Rounded.AutoAwesome,
            label = "NEW",
            text = entry.newFeatures.joinToString(" · "),
            tint = accent,
            reveal = ((localProgress - 0.06f) / 0.14f).coerceIn(0f, 1f)
        )
        MilestoneDetailStrip(
            icon = Icons.AutoMirrored.Rounded.TrendingUp,
            label = "BETTER",
            text = entry.improvements.joinToString(" · "),
            tint = Color(0xFF38BDF8),
            reveal = ((localProgress - 0.14f) / 0.14f).coerceIn(0f, 1f)
        )
        MilestoneDetailStrip(
            icon = Icons.Rounded.BugReport,
            label = "FIXED",
            text = entry.fixes.joinToString(" · "),
            tint = Color(0xFF34D399),
            reveal = ((localProgress - 0.22f) / 0.14f).coerceIn(0f, 1f)
        )
    }
}

@Composable
private fun VersionHeaderBadges(
    entry: VersionEvolutionEntry,
    isMajor: Boolean,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = accent.copy(alpha = 0.24f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.85f))
        ) {
            Text(
                text = entry.version,
                fontSize = 11.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = lerp(accent, Color.White, 0.4f),
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
            )
        }
        Text(
            text = entry.releaseDate,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = Color.White.copy(alpha = 0.65f)
        )
        if (isMajor) {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFFF59E0B).copy(alpha = 0.22f)
            ) {
                Text(
                    text = "MAJOR",
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFBBF24),
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun MilestoneDetailStrip(
    icon: ImageVector,
    label: String,
    text: String,
    tint: Color,
    reveal: Float
) {
    if (text.isBlank()) return
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = tint.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = reveal
                translationX = (1f - reveal) * 20f
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontSize = 8.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                color = tint,
                modifier = Modifier.width(42.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 14.5.sp
                ),
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Glowing horizontal timeline scrollbar synchronized with the animation's progress,
 * complete with neon multi-layer bloom, traveling spark orb, and clickable version pills.
 */
@Composable
private fun GlowingHorizontalTimeline(
    totalProgress: Float,
    entries: List<VersionEvolutionEntry>,
    activeIndex: Int,
    accentColor: Color,
    isFinale: Boolean,
    pulseSec: Float,
    onSelectVersion: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    val pulse = 0.5f + 0.5f * sin(pulseSec * 5.2f)

    // Auto-scroll horizontal version pills smoothly to keep active version visible
    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && entries.isNotEmpty()) {
            listState.animateScrollToItem(index = (activeIndex - 2).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Luminous glowing progress bar synced to animation progress
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
        ) {
            val midY = size.height * 0.5f
            val trackH = 5.dp.toPx()
            val fillW = (size.width * totalProgress).coerceIn(0f, size.width)
            val corner = CornerRadius(trackH * 0.5f, trackH * 0.5f)

            // Base dark translucent track
            drawRoundRect(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(0f, midY - trackH * 0.5f),
                size = Size(size.width, trackH),
                cornerRadius = corner
            )

            if (fillW > 1f) {
                // Wide soft outer neon glow aura
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFEF4444).copy(alpha = 0.28f + 0.14f * pulse),
                            accentColor.copy(alpha = 0.36f + 0.18f * pulse),
                            Color(0xFF34D399).copy(alpha = 0.34f + 0.16f * pulse)
                        ),
                        startX = 0f,
                        endX = fillW
                    ),
                    topLeft = Offset(0f, midY - trackH * 1.45f),
                    size = Size(fillW, trackH * 2.9f),
                    cornerRadius = CornerRadius(trackH * 1.5f, trackH * 1.5f)
                )

                // Crisp bright core bar
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFEF4444), accentColor, lerp(accentColor, Color.White, 0.45f)),
                        startX = 0f,
                        endX = fillW
                    ),
                    topLeft = Offset(0f, midY - trackH * 0.5f),
                    size = Size(fillW, trackH),
                    cornerRadius = corner
                )

                // Glowing leading-edge flare orb
                val orbCenter = Offset(fillW, midY)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            accentColor.copy(alpha = 0.85f),
                            accentColor.copy(alpha = 0f)
                        ),
                        center = orbCenter,
                        radius = 12.dp.toPx() * (0.85f + 0.25f * pulse)
                    ),
                    radius = 12.dp.toPx() * (0.85f + 0.25f * pulse),
                    center = orbCenter
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.6.dp.toPx(),
                    center = orbCenter
                )
            }
        }

        // Horizontally scrollable clickable version pills
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("evolution_horizontal_timeline")
        ) {
            itemsIndexed(entries, key = { idx, e -> "${idx}_${e.version}" }) { idx, entry ->
                val isActive = idx == activeIndex && !isFinale
                val isPassed = idx < activeIndex || isFinale
                val pillAccent = entry.accentColor

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = when {
                        isActive -> pillAccent.copy(alpha = 0.34f)
                        isPassed -> pillAccent.copy(alpha = 0.14f)
                        else -> Color.White.copy(alpha = 0.06f)
                    },
                    border = BorderStroke(
                        width = if (isActive) 1.3.dp else 0.7.dp,
                        color = when {
                            isActive -> Color.White
                            isPassed -> pillAccent.copy(alpha = 0.55f)
                            else -> Color.White.copy(alpha = 0.18f)
                        }
                    ),
                    shadowElevation = if (isActive) 8.dp else 0.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable { onSelectVersion(idx) }
                ) {
                    Text(
                        text = entry.version,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isActive) FontWeight.Black else FontWeight.Medium,
                        color = when {
                            isActive -> Color.White
                            isPassed -> lerp(pillAccent, Color.White, 0.35f)
                            else -> Color.White.copy(alpha = 0.55f)
                        },
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
