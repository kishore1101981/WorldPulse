package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

data class AppEvolutionMilestone(
    val shortVersion: String,
    val title: String,
    val eraTag: String,
    val summary: String,
    val highlights: List<String>,
    val screenBg: Color,
    val surfaceBg: Color,
    val accent: Color,
    val onScreen: Color,
    val isDark: Boolean,
    val cardCornerDp: Int,
    val tabLabels: List<String>
)

object AppEvolutionTimeline {
    val milestones: List<AppEvolutionMilestone> by lazy {
        listOf(
            AppEvolutionMilestone(
                shortVersion = "v1.0",
                title = "QuickPocket Origins",
                eraTag = "Act I · Offline FX Utility",
                summary = "Matte M3 clean currency converter with flat numeric keypad & SQLite Pocket log.",
                highlights = listOf("Two-card FX calculator (100 THB = ₹242 INR)", "Zero ads, offline DataStore cache"),
                screenBg = Color(0xFFECEFF4), surfaceBg = Color(0xFFFFFFFF), accent = Color(0xFF3B82F6), onScreen = Color(0xFF0F172A), isDark = false, cardCornerDp = 12, tabLabels = listOf("Convert", "Split")
            ),
            AppEvolutionMilestone(
                shortVersion = "v1.1",
                title = "QuickPocket Split & Share",
                eraTag = "Act II · Expense Splitting",
                summary = "Added group expense sharing codes and instant currency conversion history.",
                highlights = listOf("Group expense splitting codes", "Recent transaction cache"),
                screenBg = Color(0xFFE2E8F0), surfaceBg = Color(0xFFFFFFFF), accent = Color(0xFF2563EB), onScreen = Color(0xFF0F172A), isDark = false, cardCornerDp = 14, tabLabels = listOf("Convert", "Split")
            ),
            AppEvolutionMilestone(
                shortVersion = "v2.0",
                title = "WorldPulse Glass Hub",
                eraTag = "Act III · Frosted Liquid Glass",
                summary = "Renamed to WorldPulse with 14 glass themes, GPS World Time, Voice Translate & Radar.",
                highlights = listOf("Translucent frosted glass gradient cards", "Voice Translator & World Time"),
                screenBg = Color(0xFF0F172A), surfaceBg = Color(0xFF1E293B), accent = Color(0xFF38BDF8), onScreen = Color(0xFFF8FAFC), isDark = true, cardCornerDp = 22, tabLabels = listOf("Flights", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.0",
                title = "Seasonal & Jet Takeoff",
                eraTag = "Act IV · Ornaments & Bookings",
                summary = "Festive ornaments perched on the W, animated jet splash, ticker motto & bookings.",
                highlights = listOf("Seasonal title ornament & travelling motto ticker", "Airport guides + location-aware Hotels"),
                screenBg = Color(0xFF1E132D), surfaceBg = Color(0xFF2D1E42), accent = Color(0xFFF59E0B), onScreen = Color(0xFFFAF5FF), isDark = true, cardCornerDp = 24, tabLabels = listOf("Flights", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.3",
                title = "Google Flights & 55 Currencies",
                eraTag = "Act V · Route Search & Fares",
                summary = "Google Flights-inspired route search with cabin classes and 55 global currencies with markup estimator.",
                highlights = listOf("Google Flights route search with cabin classes", "55 currencies with markup estimator & 10 themes"),
                screenBg = Color(0xFF111827), surfaceBg = Color(0xFF1F2937), accent = Color(0xFF60A5FA), onScreen = Color(0xFFF9FAFB), isDark = true, cardCornerDp = 20, tabLabels = listOf("Flights", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.4",
                title = "Clean 4-Tab Dock",
                eraTag = "Act VI · Top-Only Settings",
                summary = "Removed Settings from bottom dock and added dedicated top back navigation.",
                highlights = listOf("Clean 4-tab bottom navigation dock", "Top-only Settings access with dedicated back button"),
                screenBg = Color(0xFF090D16), surfaceBg = Color(0xFF111827), accent = Color(0xFF34D399), onScreen = Color(0xFFF3F4F6), isDark = true, cardCornerDp = 20, tabLabels = listOf("Flights", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.5",
                title = "Route Arcs & Live Map",
                eraTag = "Act VII · Open-Map Workspace",
                summary = "Stacked FROM/TO cards, parabolic flight arc, 14-day dotted forecast & Live Map tab.",
                highlights = listOf("Round Trip / One Way switcher & FROM/TO route arc", "Terrain & Satellite Live Map layers"),
                screenBg = Color(0xFF0A1F26), surfaceBg = Color(0xFF12323D), accent = Color(0xFF10B981), onScreen = Color(0xFFECFDF5), isDark = true, cardCornerDp = 22, tabLabels = listOf("Flights", "Map", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.6",
                title = "Spring Morph & Branch Connectors",
                eraTag = "Act VIII · Fluid Animations",
                summary = "Smooth spring size transitions and curved node-to-node branch connectors across converter and flight views.",
                highlights = listOf("Smooth spring size transitions & animations", "Curved node-to-node branch connector lines"),
                screenBg = Color(0xFF171321), surfaceBg = Color(0xFF231B32), accent = Color(0xFFA78BFA), onScreen = Color(0xFFFAF5FF), isDark = true, cardCornerDp = 22, tabLabels = listOf("Flights", "Map", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.7",
                title = "Landscape & Global Search",
                eraTag = "Act IX · Landscape Fit",
                summary = "Full landscape mode fit, global country/state airport search, and inbuilt flight results sheet.",
                highlights = listOf("Full landscape mode fit & cutout support", "Global country/state airport search & transit flights"),
                screenBg = Color(0xFF0F172A), surfaceBg = Color(0xFF1E293B), accent = Color(0xFF38BDF8), onScreen = Color(0xFFF8FAFC), isDark = true, cardCornerDp = 22, tabLabels = listOf("Flights", "Map", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.8",
                title = "Radar & Bento Fares",
                eraTag = "Act X · Realistic Radar",
                summary = "Realistic radar chart with animated dotted flight paths, auto-collapsing accordions, and cabin label auto-resize.",
                highlights = listOf("Realistic radar chart with flowing dotted paths", "Auto-collapsing single-open accordions"),
                screenBg = Color(0xFF0A0F1D), surfaceBg = Color(0xFF131B2E), accent = Color(0xFFF43F5E), onScreen = Color(0xFFFFFFFF), isDark = true, cardCornerDp = 20, tabLabels = listOf("Flights", "Map", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.9",
                title = "Ticker Motto & Glowing Back",
                eraTag = "Act XI · Glowing Settings Back",
                summary = "Continuous Settings back button glow, brand header ticker, and faster opening takeoff splash.",
                highlights = listOf("Continuous glowing Settings back button", "Brand header scrolling motto ticker"),
                screenBg = Color(0xFF120B1D), surfaceBg = Color(0xFF1C142B), accent = Color(0xFFC084FC), onScreen = Color(0xFFF4F4F5), isDark = true, cardCornerDp = 24, tabLabels = listOf("Flights", "Map", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.11",
                title = "Dot-Matrix & 15 Themes",
                eraTag = "Act XII · Luminous Halo Dock",
                summary = "Glowing dot-matrix continents, pulsing active-tab dock halo & 15 designer themes.",
                highlights = listOf("Dot-matrix globe map + 7 display luminance modes", "Pinned glowing Settings back button & home widgets"),
                screenBg = Color(0xFF120B1D), surfaceBg = Color(0xFF1C142B), accent = Color(0xFFC084FC), onScreen = Color(0xFFF4F4F5), isDark = true, cardCornerDp = 24, tabLabels = listOf("Flights", "Map", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.12",
                title = "Nothing OS Dark Radar",
                eraTag = "Act XIII · Zero-Key Public Tiles",
                summary = "Matte obsidian Nothing OS radar with 1-second live aircraft vectors & 37 UTC zones.",
                highlights = listOf("Zero-key Esri/OSM dark radar + live ADS-B aircraft", "135+ countries wrapped clearly across 37 UTC timezones"),
                screenBg = Color(0xFF09090C), surfaceBg = Color(0xFF18181D), accent = Color(0xFFEF4444), onScreen = Color(0xFFFFFFFF), isDark = true, cardCornerDp = 20, tabLabels = listOf("Flights", "Map", "Time", "FX", "Speak")
            ),
            AppEvolutionMilestone(
                shortVersion = "v3.13",
                title = "115+ Global Translate",
                eraTag = "Act XIV · Oral Scripts & Offline",
                summary = "Expanded to 115+ languages incl. Saurashtra, Tulu, Maithili, Meitei, Odia & Offline Packs.",
                highlights = listOf("All 22 Scheduled Indian + oral tongues with phonetics", "Downloadable Offline Language Packs & Indian TTS voices"),
                screenBg = Color(0xFF0B1622), surfaceBg = Color(0xFF13263A), accent = Color(0xFF38BDF8), onScreen = Color(0xFFF8FAFC), isDark = true, cardCornerDp = 22, tabLabels = listOf("Flights", "Map", "Time", "FX", "Translate")
            ),
            AppEvolutionMilestone(
                shortVersion = "v${BuildConfig.VERSION_NAME}",
                title = "Marvel Avengers Theme",
                eraTag = "Finale · WorldPulse Assemble",
                summary = "3-tap Marvel-style UI evolution cinema with real Avengers ringtone audio synchronized perfectly to timeline.",
                highlights = listOf("60 FPS UI flipbook montage + extruded 3D pullback", "Synchronized real Avengers theme audio playback & auto-exit"),
                screenBg = Color(0xFF180407), surfaceBg = Color(0xFF280A0F), accent = Color(0xFFE11D48), onScreen = Color(0xFFFFFFFF), isDark = true, cardCornerDp = 24, tabLabels = listOf("Flights", "Map", "Time", "FX", "Translate")
            )
        )
    }
}

private const val TOTAL_MOVIE_DURATION_SEC = 26.0f
private const val ACT_1_END_SEC = 10.0f   // Rapid 3D Comic/UI Page Flipbook across all 15 versions
private const val ACT_2_END_SEC = 18.5f  // 3D Extruded "WORLDPULSE" Camera Pullback

/**
 * Marvel / Avengers-inspired cinematic 60 FPS Easter Egg reel:
 * Act I (0s - 6.2s): Rapid 3D flipbook montage through every historical UI version (v1.0 -> current)
 * Act II (6.2s - 11.4s): Camera fly-through & metallic crimson 3D letter pullback with live footage sweeps
 * Act III (11.4s - 16.5s): Avengers Assemble shockwave lock-up + illuminated evolutionary filmstrip reel
 */
@Composable
fun AppEvolutionEasterEggDialog(
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptic = LocalHapticFeedback.current
    val milestones = AppEvolutionTimeline.milestones
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var lastActIndex by remember { mutableIntStateOf(0) }
    val audioPlayer = remember { MarvelRealAudioPlayer(context) }

    DisposableEffect(Unit) {
        audioPlayer.setPlaying(true)
        onDispose {
            audioPlayer.release()
        }
    }

    LaunchedEffect(isPlaying) {
        audioPlayer.setPlaying(isPlaying)
    }

    LaunchedEffect(isMuted) {
        audioPlayer.setMuted(isMuted)
    }

    val speedFactor = 1.5f

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrameMs = -1L
        while (isPlaying) {
            withFrameMillis { nowMs ->
                if (lastFrameMs >= 0L) {
                    val rawDelta = ((nowMs - lastFrameMs).coerceIn(0L, 64L)) / 1000f
                    val deltaSec = rawDelta * speedFactor
                    val nextSec = elapsedSec + deltaSec
                    if (nextSec >= TOTAL_MOVIE_DURATION_SEC) {
                        audioPlayer.release()
                        onDismiss()
                        return@withFrameMillis
                    }
                    elapsedSec = nextSec
                }
                lastFrameMs = nowMs
            }
        }
    }

    val currentActIndex = when {
        elapsedSec < ACT_1_END_SEC -> 0
        elapsedSec < ACT_2_END_SEC -> 1
        else -> 2
    }
    LaunchedEffect(currentActIndex) {
        if (currentActIndex != lastActIndex) {
            lastActIndex = currentActIndex
            if (isPlaying) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val activeEraIndex = remember(elapsedSec) {
        when {
            elapsedSec < ACT_1_END_SEC -> {
                val p = (elapsedSec / ACT_1_END_SEC).coerceIn(0f, 0.999f)
                // Sweep twice through eras during the flipbook climax so every version flashes crisply
                val accelerated = (p * milestones.size * 1.45f)
                (accelerated.toInt()) % milestones.size
            }
            elapsedSec < ACT_2_END_SEC -> {
                val p = ((elapsedSec - ACT_1_END_SEC) / (ACT_2_END_SEC - ACT_1_END_SEC)).coerceIn(0f, 0.999f)
                (p * milestones.size).toInt().coerceIn(0, milestones.lastIndex)
            }
            else -> milestones.lastIndex
        }
    }
    val activeMilestone = milestones[activeEraIndex]
    val movieProgress = (elapsedSec / TOTAL_MOVIE_DURATION_SEC).coerceIn(0f, 1f)

    val actLabel = when {
        elapsedSec < ACT_1_END_SEC -> "ACT I · UI FLIPBOOK MONTAGE"
        elapsedSec < ACT_2_END_SEC -> "ACT II · 3D TITLE PULLBACK"
        else -> "ACT III · WORLDPULSE ASSEMBLE"
    }

    AnimatedRightPopupDialog(
        onDismiss = onDismiss,
        fullScreen = true
    ) { requestDismiss ->
        Surface(
            color = Color(0xFF060204),
            contentColor = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("app_evolution_easter_egg_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF5A0918).copy(alpha = 0.65f),
                                Color(0xFF140307),
                                Color(0xFF050203)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Cinema Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = actLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.6.sp
                            ),
                            color = Color(0xFFF43F5E)
                        )
                        Text(
                            text = "WorldPulse Studios · v1.0 → v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isMuted = !isMuted
                            },
                            modifier = Modifier.testTag("evolution_sound_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = if (isMuted) "Unmute cinema score" else "Mute cinema score",
                                tint = if (isMuted) Color.White.copy(alpha = 0.56f) else Color(0xFFFDA4AF)
                            )
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                audioPlayer.release()
                                requestDismiss()
                            },
                            modifier = Modifier.testTag("easter_egg_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close cinema Easter Egg",
                                tint = Color.White
                            )
                        }
                    }
                }

                // 16:9 / Tall Cinema Viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF090204))
                        .clipToBounds(),
                    contentAlignment = Alignment.Center
                ) {
                    MarvelStyleCinemaViewport(
                        elapsedSec = elapsedSec,
                        milestones = milestones
                    )
                }

                // Bottom Filmstrip Reel + Scrubber + Play/Pause
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Chapter & Version Filmstrip Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        milestones.forEachIndexed { idx, item ->
                            val selected = idx == activeEraIndex
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = if (selected) Color(0xFFE11D48) else Color(0xFF190B0E),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) Color(0xFFFDA4AF) else Color.White.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val jumpSec = if (idx == milestones.lastIndex) {
                                            ACT_2_END_SEC + 0.35f
                                        } else {
                                            ((idx.toFloat() / milestones.size.toFloat()) * ACT_1_END_SEC) + 0.1f
                                        }
                                        elapsedSec = jumpSec
                                        audioPlayer.seekToSec(jumpSec)
                                    }
                                    .testTag("evolution_step_${item.shortVersion}")
                            ) {
                                Text(
                                    text = item.shortVersion,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Active Era Spotlight Caption Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF16070B),
                        border = BorderStroke(1.dp, Color(0xFFE11D48).copy(alpha = 0.48f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeMilestone.shortVersion} · ${activeMilestone.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = activeMilestone.eraTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDA4AF)
                                )
                            }
                            Text(
                                text = activeMilestone.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Progress Timeline Scrubber
                    LinearProgressIndicator(
                        progress = { movieProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color(0xFFE11D48),
                        trackColor = Color.White.copy(alpha = 0.14f)
                    )

                    // Act Quick Jumps + Play/Pause + Replay
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = Color(0xFF220A10),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val jumpSec = ACT_1_END_SEC + 0.2f
                                elapsedSec = jumpSec
                                audioPlayer.seekToSec(jumpSec)
                                isPlaying = true
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "Pullback",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isPlaying = !isPlaying
                            },
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE11D48),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("evolution_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause reel" else "Play reel"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) "Pause Reel (${elapsedSec.toInt()}s / ${TOTAL_MOVIE_DURATION_SEC.toInt()}s)"
                                else "Play Reel",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                elapsedSec = 0f
                                audioPlayer.seekToSec(0f)
                                isPlaying = true
                            },
                            modifier = Modifier.testTag("evolution_replay_button")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Replay from Act I", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarvelStyleCinemaViewport(
    elapsedSec: Float,
    milestones: List<AppEvolutionMilestone>
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Background crimson theater spotlight, radial rays, halftone particles & scanlines
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCinemaTheaterBackdrop(elapsedSec)
        }

        when {
            elapsedSec < ACT_1_END_SEC -> {
                // ACT I: High-speed comic/UI page flipbook racing through every version
                val actProgress = (elapsedSec / ACT_1_END_SEC).coerceIn(0f, 0.9999f)
                val totalPages = milestones.size * 2f
                val pageFloat = actProgress * totalPages
                val pageIdx = floor(pageFloat).toInt()
                val frac = pageFloat - floor(pageFloat)

                val curr = milestones[pageIdx % milestones.size]
                val next = milestones[(pageIdx + 1) % milestones.size]
                val flipDeg = -(frac * frac) * 105f
                val nextScale = 0.88f + 0.12f * frac

                // Subtle zoom rush toward camera during flipbook crescendo
                val crescendoZoom = 0.94f + 0.18f * actProgress

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = crescendoZoom
                            scaleY = crescendoZoom
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Underlying incoming page
                    FlipbookAppPageCard(
                        milestone = next,
                        stageIndex = (pageIdx + 1) % milestones.size,
                        pulsePhase = elapsedSec * 3f,
                        modifier = Modifier.graphicsLayer {
                            scaleX = nextScale
                            scaleY = nextScale
                            alpha = 0.55f + 0.45f * frac
                        }
                    )

                    // Front turning UI page with 3D perspective hinge
                    FlipbookAppPageCard(
                        milestone = curr,
                        stageIndex = pageIdx % milestones.size,
                        pulsePhase = elapsedSec * 3f,
                        modifier = Modifier.graphicsLayer {
                            rotationY = flipDeg
                            cameraDistance = 14f * density.density
                            translationX = -(frac * 140f)
                            alpha = (1f - (frac * 1.1f).coerceIn(0f, 1f))
                        }
                    )
                }

                // Watermark crimson flip counter in top corner
                Text(
                    text = "${curr.shortVersion} ▸ FLIPPING EVOLUTION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = Color(0xFFFDA4AF).copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                )
            }

            elapsedSec < ACT_2_END_SEC -> {
                // ACT II: Iconic Marvel 3D Metallic Pullback through translucent extruded "WORLDPULSE" letters
                val p = ((elapsedSec - ACT_1_END_SEC) / (ACT_2_END_SEC - ACT_1_END_SEC)).coerceIn(0f, 1f)
                // Smooth cubic ease-out dolly pullback from close-up inside letters -> hero center frame
                val easeOut = 1f - (1f - p).pow(3)
                val dollyScale = 3.1f - (2.1f * easeOut)
                val tiltDeg = (1f - easeOut) * -14f
                val driftY = (1f - easeOut) * 28f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Flowing animated filmstrip reels flying diagonally behind the 3D letters
                    drawAct2ParallaxFilmstrip(p, milestones)
                    // Giant extruded 3D WORLDPULSE crimson-and-silver letters pulling back
                    drawExtruded3DTitlePullback(
                        textMeasurer = textMeasurer,
                        scale = dollyScale,
                        tiltDeg = tiltDeg,
                        offsetY = driftY,
                        progress = p
                    )
                }
            }

            else -> {
                // ACT III: "WORLDPULSE" Assemble Slam + Continuous Evolutionary Mockup Strip
                val p = ((elapsedSec - ACT_2_END_SEC) / (TOTAL_MOVIE_DURATION_SEC - ACT_2_END_SEC)).coerceIn(0f, 1f)
                val slamT = (p * 4.5f).coerceIn(0f, 1f)
                val slamEase = 1f - (1f - slamT).pow(3)
                val logoScale = 1.45f - 0.45f * slamEase

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Studio Emblem Lock-Up with Crimson Plate & Metallic Glint
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = logoScale
                                scaleY = logoScale
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.width(280.dp).height(112.dp)) {
                            drawAssembleStudioLockup(textMeasurer, elapsedSec, p)
                        }
                    }

                    // Marching Luminous Evolution Reel: v1.0 -> Current
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        drawAssembleEvolutionReel(textMeasurer, milestones, p, elapsedSec)
                    }

                    Text(
                        text = "FROM OFFLINE FX (v1.0)  TO  GLOBAL OPEN-MAP & 115+ LANGUAGES (v${BuildConfig.VERSION_NAME})",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp,
                        color = Color(0xFFFDA4AF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FlipbookAppPageCard(
    milestone: AppEvolutionMilestone,
    stageIndex: Int,
    pulsePhase: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(milestone.cardCornerDp.dp),
        color = milestone.screenBg,
        border = BorderStroke(2.dp, Color(0xFFE11D48).copy(alpha = 0.72f)),
        shadowElevation = 14.dp,
        modifier = modifier
            .width(214.dp)
            .height(274.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header strip inside comic/UI page
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (stageIndex == 0) "QuickPocket" else "WorldPulse",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = milestone.onScreen
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = milestone.accent
                ) {
                    Text(
                        text = milestone.shortVersion,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        color = if (milestone.isDark) Color.Black else Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            // Inner wireframe/feature art unique to each milestone
            Surface(
                shape = RoundedCornerShape((milestone.cardCornerDp - 4).coerceAtLeast(8).dp),
                color = milestone.surfaceBg,
                border = BorderStroke(1.dp, milestone.accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    when (stageIndex) {
                        0 -> {
                            // v1.0 crisp FX grid
                            drawRoundRect(
                                color = milestone.accent.copy(alpha = 0.16f),
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height * 0.34f),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            val cols = 3
                            val rows = 3
                            for (r in 0 until rows) {
                                for (c in 0 until cols) {
                                    drawRoundRect(
                                        color = milestone.onScreen.copy(alpha = 0.12f),
                                        topLeft = Offset(
                                            x = c * (size.width / cols) + 4f,
                                            y = size.height * 0.42f + r * (size.height * 0.18f)
                                        ),
                                        size = Size((size.width / cols) - 8f, size.height * 0.14f),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                }
                            }
                        }
                        1, 2 -> {
                            // Frosted glass cards & jet takeoff arc
                            repeat(3) { row ->
                                drawRoundRect(
                                    color = milestone.accent.copy(alpha = 0.22f - row * 0.05f),
                                    topLeft = Offset(0f, row * (size.height * 0.32f)),
                                    size = Size(size.width, size.height * 0.25f),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                            }
                            drawArc(
                                color = milestone.accent,
                                startAngle = 190f,
                                sweepAngle = 150f,
                                useCenter = false,
                                style = Stroke(width = 4f),
                                topLeft = Offset(10f, size.height * 0.25f),
                                size = Size(size.width - 20f, size.height * 0.65f)
                            )
                        }
                        3, 4 -> {
                            // Dot-matrix globe + curved route arc
                            for (x in 0..9) {
                                for (y in 0..5) {
                                    val dotColor = if ((x + y) % 2 == 0) milestone.accent else milestone.onScreen.copy(alpha = 0.18f)
                                    drawCircle(
                                        color = dotColor.copy(alpha = 0.65f),
                                        radius = 4f,
                                        center = Offset((x + 0.5f) * size.width / 10f, (y + 0.5f) * size.height / 6f)
                                    )
                                }
                            }
                            val route = Path().apply {
                                moveTo(12f, size.height * 0.8f)
                                quadraticTo(size.width * 0.5f, 8f, size.width - 12f, size.height * 0.25f)
                            }
                            drawPath(route, color = Color.White, style = Stroke(width = 4f))
                        }
                        5 -> {
                            // Nothing OS Dark Radar rings + sweeping beam
                            val c = Offset(size.width * 0.5f, size.height * 0.48f)
                            val rad = minOf(size.width, size.height) * 0.4f
                            listOf(0.45f, 0.75f, 1f).forEach { factor ->
                                drawCircle(
                                    color = milestone.accent.copy(alpha = 0.3f),
                                    radius = rad * factor,
                                    center = c,
                                    style = Stroke(width = 2f)
                                )
                            }
                            val ang = pulsePhase
                            drawLine(
                                color = Color.White,
                                start = c,
                                end = Offset(c.x + cos(ang) * rad, c.y + sin(ang) * rad),
                                strokeWidth = 3.5f
                            )
                            drawCircle(Color(0xFFE11D48), radius = 6f, center = Offset(c.x + rad * 0.5f, c.y - rad * 0.3f))
                        }
                        6 -> {
                            // 115+ Global & Indian script bars + offline pack indicator
                            repeat(4) { idx ->
                                val barW = size.width * (0.86f - idx * 0.14f)
                                drawRoundRect(
                                    color = milestone.accent.copy(alpha = 0.25f + (idx % 2) * 0.14f),
                                    topLeft = Offset(8f, idx * (size.height * 0.23f) + 6f),
                                    size = Size(barW, size.height * 0.16f),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }
                        else -> {
                            // Marvel Cinema Sound Equalizer + Crimson Assemble Rings
                            val bars = 9
                            val barSpace = size.width / bars
                            for (b in 0 until bars) {
                                val amp = 0.28f + 0.62f * abs(sin(pulsePhase * 1.4f + b * 0.75f))
                                val h = size.height * 0.58f * amp
                                drawRoundRect(
                                    color = if (b % 2 == 0) Color(0xFFF43F5E) else Color(0xFFFDA4AF),
                                    topLeft = Offset(b * barSpace + 4f, size.height * 0.72f - h),
                                    size = Size((barSpace - 8f).coerceAtLeast(4f), h),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                            drawCircle(
                                color = Color.White.copy(alpha = 0.45f),
                                radius = minOf(size.width, size.height) * 0.36f,
                                center = Offset(size.width * 0.5f, size.height * 0.44f),
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }
                }
            }

            // Bottom dock strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                milestone.tabLabels.forEachIndexed { i, t ->
                    Text(
                        text = t,
                        fontSize = 8.sp,
                        fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Medium,
                        color = if (i == 0) milestone.accent else milestone.onScreen.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCinemaTheaterBackdrop(elapsedSec: Float) {
    // Rotating crimson spotlight rays (classic studio projection sheen)
    val rayAngleOffset = elapsedSec * 14f
    val center = Offset(size.width * 0.5f, size.height * 0.48f)
    for (i in 0 until 12) {
        val deg = rayAngleOffset + i * 30f
        val rad = deg * (PI.toFloat() / 180f)
        val end = Offset(center.x + cos(rad) * size.maxDimension, center.y + sin(rad) * size.maxDimension)
        drawLine(
            color = Color(0xFFE11D48).copy(alpha = if (i % 2 == 0) 0.08f else 0.03f),
            start = center,
            end = end,
            strokeWidth = size.width * 0.14f
        )
    }
    // Subtle floating sparks
    for (p in 0 until 24) {
        val seed = p * 73.1f
        val x = ((seed * 19.3f + elapsedSec * (18f + p % 9)) % size.width)
        val y = ((seed * 41.7f - elapsedSec * (12f + p % 7)) % size.height).let { if (it < 0f) it + size.height else it }
        drawCircle(
            color = Color(0xFFFDA4AF).copy(alpha = 0.28f),
            radius = 1.8f + (p % 3),
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawAct2ParallaxFilmstrip(
    progress: Float,
    milestones: List<AppEvolutionMilestone>
) {
    val bandY = size.height * 0.5f
    val scrollOffset = progress * size.width * 1.4f
    milestones.forEachIndexed { idx, m ->
        val cardW = 140f
        val cardH = 190f
        val x = (idx * 175f - scrollOffset + size.width * 0.85f)
        if (x > -cardW && x < size.width + cardW) {
            val y = bandY - cardH / 2f + sin(idx * 0.9f + progress * 6f) * 34f
            drawRoundRect(
                color = m.accent.copy(alpha = 0.22f),
                topLeft = Offset(x, y),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = m.onScreen.copy(alpha = 0.18f),
                topLeft = Offset(x + 12f, y + 18f),
                size = Size(cardW - 24f, cardH * 0.4f),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }
    }
}

private fun DrawScope.drawExtruded3DTitlePullback(
    textMeasurer: TextMeasurer,
    scale: Float,
    tiltDeg: Float,
    offsetY: Float,
    progress: Float
) {
    val title = "WORLDPULSE"
    val baseStyle = TextStyle(
        fontSize = (42f * scale).sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 3.sp
    )
    val measured = textMeasurer.measure(title, style = baseStyle)
    val tx = (size.width - measured.size.width) * 0.5f
    val ty = (size.height - measured.size.height) * 0.5f + offsetY

    // Crimson studio glow behind extruded block letters
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE11D48).copy(alpha = 0.55f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            radius = size.minDimension * 0.65f
        )
    )

    rotate(degrees = tiltDeg * 0.35f, pivot = Offset(size.width * 0.5f, size.height * 0.5f)) {
        // 3D depth extrusion layers (metallic dark red -> crimson bevel)
        for (depth in 8 downTo 1) {
            drawText(
                textLayoutResult = measured,
                color = Color(0xFF881337).copy(alpha = (0.35f + (8 - depth) * 0.06f).coerceAtMost(0.9f)),
                topLeft = Offset(tx + depth * 2.2f, ty + depth * 2.2f)
            )
        }
        // Main silver-crimson metallic letter face with animated specular sweep
        val glintX = tx - 100f + progress * (measured.size.width + 260f)
        drawText(
            textLayoutResult = measured,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE11D48),
                    Color(0xFFFFFFFF),
                    Color(0xFFFDA4AF),
                    Color(0xFFBE123C)
                ),
                start = Offset(glintX - 120f, ty),
                end = Offset(glintX + 120f, ty + measured.size.height)
            ),
            topLeft = Offset(tx, ty)
        )
    }
}

private fun DrawScope.drawAssembleStudioLockup(
    textMeasurer: TextMeasurer,
    elapsedSec: Float,
    progress: Float
) {
    // Shockwave ring on slam
    if (progress < 0.45f) {
        val ringT = (progress / 0.45f)
        drawCircle(
            color = Color(0xFFF43F5E).copy(alpha = (1f - ringT) * 0.7f),
            radius = size.width * (0.25f + ringT * 0.42f),
            center = Offset(size.width * 0.5f, size.height * 0.45f),
            style = Stroke(width = 6f * (1f - ringT))
        )
    }

    // Iconic crimson rectangle plate with crisp silver trim
    val plateW = size.width * 0.92f
    val plateH = size.height * 0.54f
    val left = (size.width - plateW) * 0.5f
    val top = size.height * 0.1f

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFF9F1239))
        ),
        topLeft = Offset(left, top),
        size = Size(plateW, plateH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    val gleam = ((elapsedSec * 120f) % (plateW + 180f)) - 90f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFD4D4D8), Color.White, Color(0xFFA1A1AA)),
            start = Offset(left + gleam - 60f, top),
            end = Offset(left + gleam + 60f, top + plateH)
        ),
        topLeft = Offset(left, top),
        size = Size(plateW, plateH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 3.5f)
    )

    val titleResult = textMeasurer.measure(
        text = "WORLDPULSE",
        style = TextStyle(fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
    )
    drawText(
        textLayoutResult = titleResult,
        color = Color.White,
        topLeft = Offset(
            (size.width - titleResult.size.width) * 0.5f,
            top + (plateH - titleResult.size.height) * 0.5f
        )
    )

    val subResult = textMeasurer.measure(
        text = "E V O L U T I O N   S T U D I O S",
        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    )
    drawText(
        textLayoutResult = subResult,
        color = Color(0xFFE4E4E7),
        topLeft = Offset((size.width - subResult.size.width) * 0.5f, top + plateH + 10f)
    )
}

private fun DrawScope.drawAssembleEvolutionReel(
    textMeasurer: TextMeasurer,
    milestones: List<AppEvolutionMilestone>,
    progress: Float,
    elapsedSec: Float
) {
    val count = milestones.size
    val yCenter = size.height * 0.52f
    val padX = 24f
    val stepX = (size.width - padX * 2f) / (count - 1).coerceAtLeast(1)

    // Luminous connecting timeline track
    drawLine(
        color = Color.White.copy(alpha = 0.16f),
        start = Offset(padX, yCenter),
        end = Offset(size.width - padX, yCenter),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
    val sweepW = (size.width - padX * 2f) * (progress * 1.15f).coerceIn(0f, 1f)
    drawLine(
        brush = Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFE11D48), Color(0xFFFDA4AF))),
        start = Offset(padX, yCenter),
        end = Offset(padX + sweepW, yCenter),
        strokeWidth = 5.5f,
        cap = StrokeCap.Round
    )

    milestones.forEachIndexed { idx, m ->
        val cx = padX + idx * stepX
        val lit = (idx.toFloat() / (count - 1).coerceAtLeast(1)) <= (progress * 1.18f)
        val nodeHeight = if (idx % 2 == 0) -36f else 36f
        val cardW = 34f
        val cardH = 48f
        val cardTop = yCenter + (if (nodeHeight < 0) nodeHeight - cardH else nodeHeight)

        // Stem line
        drawLine(
            color = if (lit) m.accent else Color.White.copy(alpha = 0.2f),
            start = Offset(cx, yCenter),
            end = Offset(cx, if (nodeHeight < 0) cardTop + cardH else cardTop),
            strokeWidth = 2f
        )

        // Miniature phone card for each version lighting up left -> right
        drawRoundRect(
            color = if (lit) m.screenBg else Color(0xFF14090C),
            topLeft = Offset(cx - cardW / 2f, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(7f, 7f)
        )
        drawRoundRect(
            color = if (lit) m.accent else Color.White.copy(alpha = 0.2f),
            topLeft = Offset(cx - cardW / 2f, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(7f, 7f),
            style = Stroke(width = if (lit) 2.5f else 1f)
        )
        if (lit) {
            drawRoundRect(
                color = m.accent.copy(alpha = 0.55f),
                topLeft = Offset(cx - cardW / 2f + 5f, cardTop + 8f),
                size = Size(cardW - 10f, 10f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            val pulseR = 6f + sin(elapsedSec * 6f + idx) * 2f
            drawCircle(color = m.accent, radius = pulseR, center = Offset(cx, yCenter))
        } else {
            drawCircle(color = Color(0xFF27272A), radius = 4f, center = Offset(cx, yCenter))
        }

        val verLabel = textMeasurer.measure(
            text = m.shortVersion.replace("–v3.11", ""),
            style = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Bold)
        )
        val labelY = if (nodeHeight < 0) cardTop - verLabel.size.height - 4f else cardTop + cardH + 4f
        drawText(
            textLayoutResult = verLabel,
            color = if (lit) Color.White else Color.White.copy(alpha = 0.45f),
            topLeft = Offset(cx - verLabel.size.width / 2f, labelY)
        )
    }
}
