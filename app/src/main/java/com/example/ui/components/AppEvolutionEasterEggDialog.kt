package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.update.EasterEggAnimOption
import com.example.update.EasterEggSoundOption
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

// Default 1.0x normal speed plays a crisp 34.0-second cinematic evolution run
private const val TIMELINE_SWEEP_DURATION_SEC = 26.0f
private const val ENDING_FINALE_DURATION_SEC = 8.0f
private const val TOTAL_DURATION_SEC = TIMELINE_SWEEP_DURATION_SEC + ENDING_FINALE_DURATION_SEC
private const val FADE_OUT_DURATION_SEC = 1.6f

private val KEY_EASTER_EGG_VERSIONS = setOf(
    "v1.0", "v2.0", "v3.0", "v3.5", "v3.8",
    "v3.12.0", "v3.12.4", "v3.13.0", "v3.13.13",
    "v3.13.18", "v3.13.21", "v3.13.22", "v3.13.23", "v3.13.24", "v3.13.25", "v3.13.26", "v3.13.27", "v3.13.28", "v3.13.29", "v3.13.30", "v3.13.31", "v3.13.32", "v3.13.33"
)

/**
 * Interactive Version Evolution Easter Egg featuring:
 * - Alternating horizontal editorial timeline scrolling left -> right across key versions (1.0x normal default speed)
 * - Silent by default, or selectable 13 smartphone brand ringtones (Nokia, Apple, Sony, Moto, Samsung, Oppo, Realme, Xiaomi, Vivo, iQOO, Huawei, RedMagic, OnePlus/Pixel)
 * - Large, punchy 3D timeline choreography across 14 Developer Options styles
 * - Built-in Random Sound and Random FX buttons to shuffle audio & animation effects live
 * - Real-time Volume Slider, Mute, Previous, Pause/Play, Next, and Speed (0.5x–8x, defaulting to 1x)
 */
@Composable
fun AppEvolutionEasterEggDialog(
    soundOption: EasterEggSoundOption = EasterEggSoundOption.SILENT,
    animOption: EasterEggAnimOption = EasterEggAnimOption.ALTERNATING_HORIZON,
    onSelectSound: ((EasterEggSoundOption) -> Unit)? = null,
    onSelectAnim: ((EasterEggAnimOption) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    val entries = remember {
        val all = EvolutionTimelineStore.mergedEntries(context)
        val currentVersion = "v${BuildConfig.VERSION_NAME}"
        val curated = all.filter { it.version in KEY_EASTER_EGG_VERSIONS || it.version == currentVersion }
        if (curated.size >= 4) curated else all
    }
    val targetFps = remember(view) {
        val hz = view.display?.refreshRate ?: 60f
        if (hz >= 90f) 120 else 60
    }

    var activeSound by remember { mutableStateOf(soundOption) }
    var activeAnim by remember { mutableStateOf(animOption) }

    LaunchedEffect(soundOption) {
        activeSound = soundOption
    }
    LaunchedEffect(animOption) {
        activeAnim = animOption
    }

    val audioPlayer = remember { CinematicEvolutionAudioPlayer(soundOption) }
    val speedOptions = remember { listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f, 4.0f, 6.0f, 8.0f) }
    var speedIndex by remember { mutableIntStateOf(1) } // Default normal speed = 1.0x
    val playbackSpeed = speedOptions[speedIndex]

    var volume by remember { mutableFloatStateOf(0.80f) }
    var isMuted by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var fxClockSec by remember { mutableFloatStateOf(0f) }
    var flippedIndices by remember { mutableStateOf(setOf<Int>()) }
    var hasExited by remember { mutableStateOf(false) }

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

    LaunchedEffect(activeSound) {
        audioPlayer.setSoundOption(activeSound)
    }
    LaunchedEffect(volume) {
        audioPlayer.setVolume(volume)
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

    // Native 120 FPS / 60 FPS frame-locked clock
    LaunchedEffect(isPaused, playbackSpeed) {
        var lastFrameNanos = 0L
        while (!hasExited) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastFrameNanos = frameNanos
                fxClockSec += dt * (if (isPaused) 1f else playbackSpeed.coerceIn(0.5f, 3f))
                if (!isPaused) {
                    elapsedSec = (elapsedSec + dt * playbackSpeed).coerceAtMost(TOTAL_DURATION_SEC)
                }
            }
            if (!isPaused && elapsedSec >= TOTAL_DURATION_SEC && !hasExited) {
                hasExited = true
                audioPlayer.release()
                onDismiss()
            }
        }
    }

    val sweepProgress = (elapsedSec / TIMELINE_SWEEP_DURATION_SEC).coerceIn(0f, 1f)
    val totalProgress = (elapsedSec / TOTAL_DURATION_SEC).coerceIn(0f, 1f)
    val isFinale = elapsedSec >= TIMELINE_SWEEP_DURATION_SEC
    val finaleProgress = ((elapsedSec - TIMELINE_SWEEP_DURATION_SEC) / ENDING_FINALE_DURATION_SEC).coerceIn(0f, 1f)

    val activeVersionIndex = if (entries.isEmpty()) 0 else {
        (sweepProgress * entries.lastIndex).roundToInt().coerceIn(0, entries.lastIndex)
    }
    val currentEntry = entries.getOrNull(activeVersionIndex)
    val accentColor = if (isFinale) Color(0xFF38BDF8) else (currentEntry?.accentColor ?: Color(0xFF38BDF8))

    LaunchedEffect(sweepProgress, isFinale) {
        audioPlayer.updateTimelineState(progress = sweepProgress, inFinale = isFinale)
    }

    LaunchedEffect(activeVersionIndex, isFinale, activeSound) {
        audioPlayer.playMilestoneTransition(activeVersionIndex, isFinale)
    }

    fun jumpToVersion(index: Int) {
        if (entries.isEmpty()) return
        val clamped = index.coerceIn(0, entries.lastIndex)
        val frac = if (entries.size <= 1) 0f else clamped.toFloat() / entries.lastIndex.toFloat()
        elapsedSec = frac * TIMELINE_SWEEP_DURATION_SEC
    }

    fun jumpToPrevious() {
        if (entries.isEmpty()) return
        if (isFinale) {
            jumpToVersion(entries.lastIndex)
        } else {
            jumpToVersion((activeVersionIndex - 1).coerceAtLeast(0))
        }
    }

    fun jumpToNext() {
        if (entries.isEmpty()) return
        if (activeVersionIndex < entries.lastIndex && !isFinale) {
            jumpToVersion(activeVersionIndex + 1)
        } else if (!isFinale) {
            elapsedSec = TIMELINE_SWEEP_DURATION_SEC + 0.01f
        } else if (!hasExited) {
            hasExited = true
            audioPlayer.release()
            onDismiss()
        }
    }

    val exitFadeAlpha = if (!isPaused && elapsedSec > TOTAL_DURATION_SEC - FADE_OUT_DURATION_SEC) {
        ((TOTAL_DURATION_SEC - elapsedSec) / FADE_OUT_DURATION_SEC).coerceIn(0f, 1f)
    } else {
        1f
    }
    val remainingWallSec = ((TOTAL_DURATION_SEC - elapsedSec) / playbackSpeed).coerceAtLeast(0f).roundToInt()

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
                .graphicsLayer { alpha = exitFadeAlpha }
                .testTag("evolution_cinema_dialog")
        ) {
            EvolutionStageBackdropCanvas(
                fxClockSec = fxClockSec,
                accentColor = accentColor,
                sweepProgress = sweepProgress,
                isFinale = isFinale,
                animOption = activeAnim,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Top HUD Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_worldpulse_logo_1798104223036),
                            contentDescription = "WorldPulse logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "WORLDPULSE",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.8.sp
                                    ),
                                    color = Color.White
                                )
                                Surface(
                                    shape = RoundedCornerShape(percent = 50),
                                    color = accentColor.copy(alpha = 0.22f),
                                    border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = "${targetFps} FPS",
                                        fontSize = 8.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = lerp(accentColor, Color.White, 0.35f),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                                if (isPaused) {
                                    Surface(
                                        shape = RoundedCornerShape(percent = 50),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.25f),
                                        border = BorderStroke(0.8.dp, Color(0xFFFBBF24))
                                    ) {
                                        Text(
                                            text = "PAUSED",
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFDE68A),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (isFinale) {
                                    "WORLDPULSE · v${BuildConfig.VERSION_NAME} · ${entries.size} MILESTONES"
                                } else {
                                    "ERA ${activeVersionIndex + 1}/${entries.size} · ${currentEntry?.releaseDate.orEmpty()} · ${remainingWallSec}s LEFT"
                                },
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.testTag("easter_egg_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted || volume <= 0.01f) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = if (isMuted) "Unmute theme music" else "Mute theme music",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                if (!hasExited) {
                                    hasExited = true
                                    audioPlayer.release()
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

                // 2. Main Stage: Alternating Horizontal Timeline OR Grand App Name + Motto + Evolution Ending
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (isFinale) {
                        WorldPulseMottoEndingStage(
                            versionCount = entries.size,
                            progress = finaleProgress,
                            fxClockSec = fxClockSec
                        )
                    } else {
                        AlternatingEvolutionTimeline(
                            entries = entries,
                            scrollProgress = sweepProgress,
                            activeIndex = activeVersionIndex,
                            fxClockSec = fxClockSec,
                            isPaused = isPaused,
                            flippedIndices = flippedIndices,
                            animStyle = activeAnim,
                            onToggleFlip = { idx ->
                                flippedIndices = if (idx in flippedIndices) {
                                    flippedIndices - idx
                                } else {
                                    flippedIndices + idx
                                }
                            },
                            onSelectVersion = { idx -> jumpToVersion(idx) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // 3. Active Version Highlights Strip (NEW / BETTER / FIXED details)
                if (!isFinale && currentEntry != null) {
                    ActiveVersionSummaryStrip(
                        entry = currentEntry,
                        accentColor = accentColor
                    )
                }

                // 4. Glowing Horizontal Timeline Progress Bar & Clickable Version Pills
                GlowingHorizontalTimeline(
                    totalProgress = totalProgress,
                    entries = entries,
                    activeIndex = activeVersionIndex,
                    accentColor = accentColor,
                    isFinale = isFinale,
                    pulseSec = fxClockSec,
                    onSelectVersion = { idx -> jumpToVersion(idx) }
                )

                // 5. Random Sound & Animation Effects Strip + Volume Slider + Playback Controls
                VolumeAndPlaybackBar(
                    volume = if (isMuted) 0f else volume,
                    isPaused = isPaused,
                    playbackSpeed = playbackSpeed,
                    activeSoundLabel = activeSound.label,
                    activeAnimLabel = activeAnim.label,
                    accentColor = accentColor,
                    onRandomSound = {
                        val nextSound = EasterEggSoundOption.entries
                            .filter { it != activeSound && it != EasterEggSoundOption.SILENT }
                            .randomOrNull() ?: EasterEggSoundOption.NOKIA_TUNE
                        activeSound = nextSound
                        isMuted = false
                        if (volume < 0.1f) volume = 0.80f
                        onSelectSound?.invoke(nextSound)
                        audioPlayer.previewSoundOption(nextSound)
                    },
                    onRandomAnim = {
                        val nextAnim = EasterEggAnimOption.entries
                            .filter { it != activeAnim }
                            .randomOrNull() ?: EasterEggAnimOption.entries.random()
                        activeAnim = nextAnim
                        onSelectAnim?.invoke(nextAnim)
                    },
                    onVolumeChange = { next ->
                        volume = next
                        if (next > 0.01f && isMuted) {
                            isMuted = false
                        }
                    },
                    onToggleMute = { isMuted = !isMuted },
                    onPrevious = ::jumpToPrevious,
                    onTogglePause = { isPaused = !isPaused },
                    onNext = ::jumpToNext,
                    onCycleSpeed = { speedIndex = (speedIndex + 1) % speedOptions.size }
                )
            }
        }
    }
}

@Composable
private fun WorldPulseMottoEndingStage(
    versionCount: Int,
    progress: Float,
    fxClockSec: Float
) {
    val easeIn = 1f - (1f - (progress / 0.25f).coerceIn(0f, 1f)).pow(3)
    val scale = 0.80f + easeIn * 0.20f
    val pulse = 0.5f + 0.5f * sin(fxClockSec * 4.0f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = (progress / 0.16f).coerceIn(0f, 1f)
            }
            .testTag("evolution_finale_reveal")
    ) {
        // Luminous orbiting logo halo (scaled larger & deeper glow)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(174.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val r = size.minDimension * 0.49f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.55f + 0.22f * pulse),
                            Color(0xFFF59E0B).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = r * 1.18f
                    ),
                    radius = r * 1.18f,
                    center = c
                )
                val rot = fxClockSec * 68f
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
                contentDescription = "WorldPulse logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(144.dp)
                    .clip(CircleShape)
            )
        }

        // Extruded App Name Wordmark
        Box(contentAlignment = Alignment.Center) {
            for (depth in 5 downTo 1) {
                Text(
                    text = "WorldPulse",
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.6.sp,
                    color = lerp(Color(0xFF38BDF8), Color.Black, 0.35f + depth * 0.08f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        translationX = depth * 1.4f
                        translationY = depth * 2.0f
                    }
                )
            }
            Text(
                text = "WorldPulse",
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.6.sp,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.displaySmall.copy(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFF7DD3FC),
                            Color(0xFFFBBF24),
                            Color.White
                        )
                    ),
                    shadow = Shadow(
                        color = Color(0xFF38BDF8).copy(alpha = 0.85f),
                        offset = Offset(0f, 0f),
                        blurRadius = 24f
                    )
                )
            )
        }

        // App Motto
        Text(
            text = "Every Sky. Every Timezone.\nEvery Currency. Every Word.",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                lineHeight = 22.sp
            ),
            color = Color(0xFFFDE68A),
            textAlign = TextAlign.Center
        )

        // Evolution Message
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0C1528).copy(alpha = 0.88f),
            border = BorderStroke(1.2.dp, Color(0xFF34D399).copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "From a simple offline FX converter (v1.0) to a live global travel companion (v${BuildConfig.VERSION_NAME}).",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 19.sp
                    ),
                    color = Color.White.copy(alpha = 0.94f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$versionCount MILESTONES  ·  STILL EVOLVING",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = Color(0xFF6EE7B7),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ActiveVersionSummaryStrip(
    entry: VersionEvolutionEntry,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0A1020).copy(alpha = 0.90f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("evolution_active_summary")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = accentColor.copy(alpha = 0.24f),
                    border = BorderStroke(0.8.dp, accentColor)
                ) {
                    Text(
                        text = entry.version,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = lerp(accentColor, Color.White, 0.35f),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = entry.uniqueName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = entry.releaseDate,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
            CompactDetailLine(
                icon = Icons.Rounded.AutoAwesome,
                label = "NEW",
                text = entry.newFeatures.joinToString(" · "),
                tint = accentColor
            )
            if (entry.improvements.isNotEmpty()) {
                CompactDetailLine(
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    label = "BETTER",
                    text = entry.improvements.joinToString(" · "),
                    tint = Color(0xFF38BDF8)
                )
            }
            if (entry.fixes.isNotEmpty()) {
                CompactDetailLine(
                    icon = Icons.Rounded.BugReport,
                    label = "FIXED",
                    text = entry.fixes.joinToString(" · "),
                    tint = Color(0xFF34D399)
                )
            }
        }
    }
}

@Composable
private fun CompactDetailLine(
    icon: ImageVector,
    label: String,
    text: String,
    tint: Color
) {
    if (text.isBlank()) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            fontSize = 7.8.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            color = tint,
            modifier = Modifier.width(36.dp)
        )
        Text(
            text = text,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun VolumeAndPlaybackBar(
    volume: Float,
    isPaused: Boolean,
    playbackSpeed: Float,
    activeSoundLabel: String,
    activeAnimLabel: String,
    accentColor: Color,
    onRandomSound: () -> Unit,
    onRandomAnim: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePause: () -> Unit,
    onNext: () -> Unit,
    onCycleSpeed: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Quick Random Sound & Random Animation Effects pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onRandomSound,
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF0C1324).copy(alpha = 0.88f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("easter_egg_random_sound_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Random sound effect",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sound: $activeSoundLabel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                onClick = onRandomAnim,
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF0C1324).copy(alpha = 0.88f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("easter_egg_random_anim_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Random animation effect",
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "FX: $activeAnimLabel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Real-time Volume Slider
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color(0xFF0C1324).copy(alpha = 0.84f),
            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("easter_egg_volume_mute_button")
                ) {
                    Icon(
                        imageVector = if (volume <= 0.01f) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.Rounded.MusicNote
                        },
                        contentDescription = "Theme music volume",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("easter_egg_volume_slider")
                )
                Text(
                    text = "${(volume * 100).roundToInt()}%",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier
                        .width(36.dp)
                        .padding(end = 4.dp)
                )
            }
        }

        // Prev / Pause-Play / Next / Speed (default 1x)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF0C1324).copy(alpha = 0.90f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Surface(
                        onClick = onTogglePause,
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.94f),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .testTag("easter_egg_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = if (isPaused) "Play evolution" else "Pause evolution",
                                tint = Color(0xFF04060D),
                                modifier = Modifier.size(26.dp)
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
                            modifier = Modifier.size(26.dp)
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
                        color = accentColor.copy(alpha = if (playbackSpeed != 1.0f) 0.28f else 0.14f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (playbackSpeed != 1.0f) accentColor else Color.White.copy(alpha = 0.28f)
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
                                tint = if (playbackSpeed != 1.0f) lerp(accentColor, Color.White, 0.4f) else Color.White,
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
}

@Composable
internal fun EvolutionStageBackdropCanvas(
    fxClockSec: Float,
    accentColor: Color,
    sweepProgress: Float,
    isFinale: Boolean,
    animOption: EasterEggAnimOption,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val glowCenter = if (isFinale) {
            Offset(w * 0.5f, h * 0.44f)
        } else {
            Offset(w * (0.15f + sweepProgress * 0.70f), h * 0.42f)
        }
        val maxDim = size.maxDimension
        val glowAlpha = if (isFinale) 0.34f + 0.14f * sin(fxClockSec * 3.8f) else 0.24f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = glowAlpha),
                    accentColor.copy(alpha = glowAlpha * 0.22f),
                    Color.Transparent
                ),
                center = glowCenter,
                radius = maxDim * 0.56f
            ),
            radius = maxDim * 0.56f,
            center = glowCenter
        )

        // 1. 3D Perspective Aviation Horizon Floor Grid (converging vanishing point + receding depth lines)
        val horizonY = h * 0.48f
        val vanishX = w * (0.5f + sin(fxClockSec * 0.45f) * 0.08f)
        val gridAlpha = if (isFinale) 0.12f else 0.22f
        val raySpokes3D = 12
        for (i in -raySpokes3D..raySpokes3D) {
            val baseX = w * 0.5f + i * (w * 0.14f)
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, accentColor.copy(alpha = gridAlpha)),
                    startY = horizonY,
                    endY = h
                ),
                start = Offset(vanishX, horizonY),
                end = Offset(baseX, h),
                strokeWidth = if (i == 0) 1.8f else 1.1f
            )
        }
        // Receding 1/z depth horizontal runway lines rushing smoothly toward the camera
        val depthStripes = 8
        for (d in 0 until depthStripes) {
            val zPhase = ((fxClockSec * 0.55f + d.toFloat() / depthStripes) % 1f)
            val depthCurve = zPhase * zPhase * zPhase // 3D foreshortening
            val lineY = horizonY + depthCurve * (h - horizonY)
            drawLine(
                color = accentColor.copy(alpha = (zPhase * gridAlpha * 1.15f).coerceAtMost(0.32f)),
                start = Offset(0f, lineY),
                end = Offset(w, lineY),
                strokeWidth = 0.8f + zPhase * 1.6f
            )
        }

        // 2. 3D Tilted Orbital Earth Wireframe Rings rotating continuously in depth
        val ringCx = w * 0.5f
        val ringCy = h * 0.44f
        val rx = size.minDimension * 0.36f
        val ry = size.minDimension * (0.11f + 0.04f * cos(fxClockSec * 0.7f))
        rotate(degrees = sin(fxClockSec * 0.4f) * 14f, pivot = Offset(ringCx, ringCy)) {
            drawOval(
                color = accentColor.copy(alpha = 0.16f),
                topLeft = Offset(ringCx - rx, ringCy - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 1.6f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.10f),
                topLeft = Offset(ringCx - rx * 0.74f, ringCy - ry * 1.45f),
                size = Size(rx * 1.48f, ry * 2.90f),
                style = Stroke(width = 1.1f)
            )
        }

        // 3. Banking 3D Supersonic Jet & Twin Wingtip Contrails sweeping across sky
        val jetT = (fxClockSec * 0.11f) % 1f
        val jetX = lerpFloat(-w * 0.12f, w * 1.12f, jetT)
        val jetY = h * (0.26f + 0.09f * sin(jetT * PI.toFloat() * 1.4f))
        val bankDeg = 76f + cos(jetT * PI.toFloat() * 1.4f) * 12f
        val contrailLen = w * 0.24f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.24f)),
                startX = (jetX - contrailLen),
                endX = jetX
            ),
            start = Offset(jetX - contrailLen, jetY - 6f),
            end = Offset(jetX - 8f, jetY - 4f),
            strokeWidth = 2.0f,
            cap = StrokeCap.Round
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.30f)),
                startX = (jetX - contrailLen * 0.85f),
                endX = jetX
            ),
            start = Offset(jetX - contrailLen * 0.85f, jetY + 6f),
            end = Offset(jetX - 8f, jetY + 4f),
            strokeWidth = 2.0f,
            cap = StrokeCap.Round
        )
        rotate(degrees = bankDeg, pivot = Offset(jetX, jetY)) {
            val js = 9.dp.toPx()
            val jetBody = Path().apply {
                moveTo(jetX, jetY - js * 1.15f)
                lineTo(jetX + js * 0.24f, jetY - js * 0.25f)
                lineTo(jetX + js * 1.02f, jetY + js * 0.35f)
                lineTo(jetX + js * 0.22f, jetY + js * 0.28f)
                lineTo(jetX + js * 0.42f, jetY + js * 0.96f)
                lineTo(jetX, jetY + js * 0.78f)
                lineTo(jetX - js * 0.42f, jetY + js * 0.96f)
                lineTo(jetX - js * 0.22f, jetY + js * 0.28f)
                lineTo(jetX - js * 1.02f, jetY + js * 0.35f)
                lineTo(jetX - js * 0.24f, jetY - js * 0.25f)
                close()
            }
            // Twin orange afterburner glow
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.48f + 0.22f * sin(fxClockSec * 18f)),
                radius = js * 0.38f,
                center = Offset(jetX, jetY + js * 1.08f)
            )
            drawPath(jetBody, color = Color.White.copy(alpha = 0.78f))
        }

        // 4. Floating Volumetric Embers in Depth
        val emberCount = 24
        for (i in 0 until emberCount) {
            val seed = i * 41.7f
            val xNorm = ((sin(seed) * 0.5f + 0.5f) + cos(fxClockSec * 0.35f + seed) * 0.04f).coerceIn(0f, 1f)
            val yNorm = 1f - ((fxClockSec * (0.04f + (i % 4) * 0.014f) + i * 0.11f) % 1f)
            val alpha = (0.18f + 0.38f * sin(fxClockSec * 2.2f + seed).coerceAtLeast(0f))
            drawCircle(
                color = if (i % 2 == 0) accentColor.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                radius = 1.6f + (i % 3) * 1.1f,
                center = Offset(xNorm * w, yNorm * h)
            )
        }

        if (!isFinale) {
            when (animOption) {
                EasterEggAnimOption.WARP_TUNNEL,
                EasterEggAnimOption.ZOOM_BURST -> {
                    val center = Offset(w * 0.5f, h * 0.46f)
                    for (s in 0 until 20) {
                        val ang = s * (2f * PI.toFloat() / 20f)
                        val streak = (fxClockSec * 1.45f + s * 0.19f) % 1f
                        val r0 = size.minDimension * 0.10f * (1f + streak * 3.0f)
                        val r1 = r0 + size.minDimension * 0.12f
                        drawLine(
                            color = accentColor.copy(alpha = (1f - streak) * 0.42f),
                            start = Offset(center.x + cos(ang) * r0, center.y + sin(ang) * r0),
                            end = Offset(center.x + cos(ang) * r1, center.y + sin(ang) * r1),
                            strokeWidth = 2.4f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                EasterEggAnimOption.RADAR_LOCK -> {
                    val center = Offset(w * 0.5f, h * 0.46f)
                    val sweepDeg = (fxClockSec * 72f) % 360f
                    rotate(degrees = sweepDeg, pivot = center) {
                        drawLine(
                            brush = Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.45f), Color.Transparent)),
                            start = center,
                            end = Offset(center.x + size.minDimension * 0.42f, center.y),
                            strokeWidth = 2.6f,
                            cap = StrokeCap.Round
                        )
                    }
                    val pulseR = size.minDimension * (0.14f + ((fxClockSec * 0.45f) % 0.45f))
                    drawCircle(
                        color = accentColor.copy(alpha = 0.28f),
                        radius = pulseR,
                        center = center,
                        style = Stroke(width = 2.2f)
                    )
                }
                EasterEggAnimOption.PRISM_SHIMMER -> {
                    val beamX = w * ((sin(fxClockSec * 0.9f) * 0.5f + 0.5f))
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color(0xFF38BDF8).copy(alpha = 0.10f), Color(0xFFF43F5E).copy(alpha = 0.10f), Color.Transparent),
                            startX = beamX - w * 0.25f,
                            endX = beamX + w * 0.25f
                        )
                    )
                }
                else -> Unit
            }
        }

        if (isFinale) {
            val center = Offset(size.width * 0.5f, size.height * 0.44f)
            val rayCount = 16
            for (r in 0 until rayCount) {
                val angle = r * (2f * PI.toFloat() / rayCount) + fxClockSec * 0.25f
                val inner = size.minDimension * 0.14f
                val outer = size.minDimension * (0.38f + 0.08f * sin(fxClockSec * 4.5f + r))
                drawLine(
                    color = lerp(accentColor, Color(0xFFFBBF24), (r % 2).toFloat()).copy(alpha = 0.24f),
                    start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                    end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }

            // Animated multi-burst firecrackers & fireworks across the finale sky
            val burstColors = listOf(
                Color(0xFFFBBF24), // Gold
                Color(0xFF38BDF8), // Sky cyan
                Color(0xFFF43F5E), // Crimson sparkle
                Color(0xFF34D399), // Emerald
                Color(0xFFA855F7)  // Violet
            )
            val burstCenters = listOf(
                Offset(0.18f, 0.22f),
                Offset(0.82f, 0.20f),
                Offset(0.24f, 0.62f),
                Offset(0.78f, 0.58f),
                Offset(0.50f, 0.16f)
            )
            for (b in burstCenters.indices) {
                val cycle = (fxClockSec * 0.85f + b * 0.37f) % 1.0f
                val bx = burstCenters[b].x * size.width
                val by = burstCenters[b].y * size.height
                val maxRadius = size.minDimension * (0.14f + (b % 2) * 0.05f)
                val burstColor = burstColors[b % burstColors.size]
                val alpha = (1f - cycle).pow(1.4f).coerceIn(0f, 1f)
                val raySpokes = 14
                for (s in 0 until raySpokes) {
                    val ang = s * (2f * PI.toFloat() / raySpokes) + b * 0.4f
                    val dist = cycle * maxRadius
                    val tail = (dist - maxRadius * 0.24f).coerceAtLeast(0f)
                    drawLine(
                        color = burstColor.copy(alpha = alpha * 0.92f),
                        start = Offset(bx + cos(ang) * tail, by + sin(ang) * tail),
                        end = Offset(bx + cos(ang) * dist, by + sin(ang) * dist),
                        strokeWidth = 3.2f * (1f - cycle * 0.45f),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.85f),
                        radius = 2.6f * (1f - cycle * 0.5f),
                        center = Offset(bx + cos(ang) * dist, by + sin(ang) * dist)
                    )
                }
                if (cycle < 0.18f) {
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - cycle / 0.18f) * 0.72f),
                        radius = maxRadius * 0.24f,
                        center = Offset(bx, by)
                    )
                }
            }
        }
    }
}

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

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && entries.isNotEmpty()) {
            listState.animateScrollToItem(index = (activeIndex - 2).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val midY = size.height * 0.5f
            val trackH = 4.5.dp.toPx()
            val fillW = (size.width * totalProgress).coerceIn(0f, size.width)
            val corner = CornerRadius(trackH * 0.5f, trackH * 0.5f)

            drawRoundRect(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(0f, midY - trackH * 0.5f),
                size = Size(size.width, trackH),
                cornerRadius = corner
            )

            if (fillW > 1f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFEF4444).copy(alpha = 0.28f + 0.14f * pulse),
                            accentColor.copy(alpha = 0.36f + 0.16f * pulse),
                            Color(0xFF34D399).copy(alpha = 0.32f + 0.16f * pulse)
                        ),
                        startX = 0f,
                        endX = fillW
                    ),
                    topLeft = Offset(0f, midY - trackH * 1.4f),
                    size = Size(fillW, trackH * 2.8f),
                    cornerRadius = CornerRadius(trackH * 1.4f, trackH * 1.4f)
                )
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
                drawCircle(
                    color = Color.White,
                    radius = 3.2.dp.toPx(),
                    center = Offset(fillW, midY)
                )
            }
        }

        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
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
                        width = if (isActive) 1.2.dp else 0.7.dp,
                        color = when {
                            isActive -> Color.White
                            isPassed -> pillAccent.copy(alpha = 0.55f)
                            else -> Color.White.copy(alpha = 0.18f)
                        }
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable { onSelectVersion(idx) }
                ) {
                    Text(
                        text = entry.version,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isActive) FontWeight.Black else FontWeight.Medium,
                        color = when {
                            isActive -> Color.White
                            isPassed -> lerp(pillAccent, Color.White, 0.35f)
                            else -> Color.White.copy(alpha = 0.55f)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

private fun lerpFloat(start: Float, end: Float, frac: Float): Float = start + (end - start) * frac
