package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.GlowingWorldPulseIcon
import com.example.ui.components.InterstellarThemeAudioPlayer
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class TimelineReleaseMilestone(
    val version: String,
    val title: String,
    val summary: String,
    val accentHex: Long,
    val isCurrent: Boolean = false
)

private val WorldPulseMilestones = listOf(
    TimelineReleaseMilestone(
        version = "v${BuildConfig.VERSION_NAME}",
        title = "Home Compass & Interstellar Timeline Easter Egg",
        summary = "Embedded live sensor-fused compass inside the single-screen Home view, hid the redundant Compass dock tab, and launched this animated cosmic version timeline with synthesized Interstellar-inspired ambient music.",
        accentHex = 0xFFFBBF24,
        isCurrent = true
    ),
    TimelineReleaseMilestone(
        version = "v3.13.38",
        title = "Precision Compass, Glowing Icon & Hello Tooltips",
        summary = "Sensor-fused live compass, glowing animated WorldPulse icon, vertical top-right Widgets/Settings, Flight Search prefill fix, 5-zone compact World Time, and Hello tooltips across 45 languages.",
        accentHex = 0xFFFDE68A
    ),
    TimelineReleaseMilestone(
        version = "v3.13.37",
        title = "Monochrome Default & Single-Screen Home",
        summary = "Set Monochrome as the default clean cockpit theme and compacted Home tiles for single-screen scanning.",
        accentHex = 0xFFE2E8F0
    ),
    TimelineReleaseMilestone(
        version = "v3.13.36",
        title = "Centered Icon & 0%–100% Pure-Canvas FX",
        summary = "Re-centered WorldPulse emblem across adaptive safe zones and layered orbital radar, sonar ripples, aurora ribbons, and trajectory jet bursts.",
        accentHex = 0xFF38BDF8
    ),
    TimelineReleaseMilestone(
        version = "v3.13.35",
        title = "Orbit HUD Cockpit & Synced Video Loader",
        summary = "Launched the unified Orbit HUD Home dashboard and Media3 progress-synced loading controller.",
        accentHex = 0xFF818CF8
    ),
    TimelineReleaseMilestone(
        version = "v3.13.34",
        title = "Route Detour Filter & Metro Hub Compare",
        summary = "Removed extreme backward codeshare detours and introduced 1-tap same-city airport comparison (e.g., DMK ↔ BKK).",
        accentHex = 0xFF2DD4BF
    ),
    TimelineReleaseMilestone(
        version = "v3.13.28",
        title = "Keyless Live Maps & 8 Glass Themes",
        summary = "Migrated radar maps to keyless ArcGIS/OSM tiles, expanded glass theme packs, and refined runway landing physics.",
        accentHex = 0xFFA78BFA
    ),
    TimelineReleaseMilestone(
        version = "v3.13.27",
        title = "4K Airliner Upgrade Cinema",
        summary = "Synchronized twin-turbofan spool-up, runway thumps, and touchdown chimes with upgrade progress.",
        accentHex = 0xFFF59E0B
    ),
    TimelineReleaseMilestone(
        version = "v3.13.26",
        title = "Retina @2x Radar Tiles & 3D Depth",
        summary = "Crisp density-aware city labels across 1–10 km radar zoom steps and perspective wireframe depth.",
        accentHex = 0xFF60A5FA
    ),
    TimelineReleaseMilestone(
        version = "v3.13.25",
        title = "3-Tap Developer Options & Randomizer",
        summary = "Compact secret diagnostics menu with live previews, animation styles, and sound randomizers.",
        accentHex = 0xFF34D399
    ),
    TimelineReleaseMilestone(
        version = "v3.13.24",
        title = "Overhead Flight Telemetry Widget",
        summary = "Live callsign, route, altitude, heading, and radius alerts passing overhead.",
        accentHex = 0xFFFB7185
    )
)

/**
 * Full-screen Cosmic Animated Version Timeline Easter Egg featuring a rotating
 * Gargantua-style accretion halo, twinkling parallax starfield, animated vertical
 * release spine, and live synthesized Interstellar-inspired ambient organ music.
 */
@Composable
fun VersionTimelineEasterEggScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val audioPlayer = remember { InterstellarThemeAudioPlayer() }
    var isMuted by remember { mutableStateOf(false) }
    var isPlayingTimeline by remember { mutableStateOf(true) }
    var revealedCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        audioPlayer.start(scope)
    }
    DisposableEffect(Unit) {
        onDispose {
            audioPlayer.stop()
        }
    }

    // Staggered cosmic reveal & gentle auto-scroll down the timeline
    LaunchedEffect(isPlayingTimeline) {
        while (isPlayingTimeline && revealedCount < WorldPulseMilestones.size) {
            delay(520L)
            revealedCount++
            if (revealedCount >= 3) {
                runCatching {
                    listState.animateScrollToItem((revealedCount - 2).coerceAtLeast(0))
                }
            }
        }
    }

    val starSeeds = remember {
        val rng = Random(20141107L)
        List(72) {
            Triple(rng.nextFloat(), rng.nextFloat(), 0.7f + rng.nextFloat() * 1.8f)
        }
    }

    val inf = rememberInfiniteTransition(label = "interstellar_easter_egg")
    val diskRotation by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart),
        label = "accretion_rotation"
    )
    val twinklePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "star_twinkle"
    )
    val pulseGlow by inf.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "timeline_glow_pulse"
    )

    val gold = Color(0xFFFBBF24)
    val amber = Color(0xFFF59E0B)
    val cyan = Color(0xFF38BDF8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF02040A), Color(0xFF060B18), Color(0xFF020409))
                )
            )
            .testTag("version_timeline_easter_egg")
    ) {
        // Parallax Starfield + Gargantua Golden Accretion Ring Backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.24f

            // Twinkling deep-space stars
            starSeeds.forEachIndexed { idx, (fx, fy, rad) ->
                val alpha = (0.28f + 0.65f * (0.5f + 0.5f * sin(twinklePhase + idx * 0.73f))).coerceIn(0.15f, 0.95f)
                val starColor = when {
                    idx % 9 == 0 -> gold.copy(alpha = alpha)
                    idx % 7 == 0 -> cyan.copy(alpha = alpha)
                    else -> Color.White.copy(alpha = alpha)
                }
                drawCircle(color = starColor, radius = rad.dp.toPx() * 0.75f, center = Offset(fx * w, fy * h))
            }

            // Ambient nebula behind black hole horizon
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        amber.copy(alpha = 0.24f * pulseGlow),
                        cyan.copy(alpha = 0.10f * pulseGlow),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = Offset(cx, cy)
            )

            // Rotating tilted accretion disk arc
            rotate(degrees = -14f, pivot = Offset(cx, cy)) {
                val rx = w * 0.44f
                val ry = w * 0.11f
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            gold.copy(alpha = 0.82f),
                            Color(0xFFFFEDD5).copy(alpha = 0.92f),
                            amber.copy(alpha = 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy)
                    ),
                    startAngle = diskRotation,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = cyan.copy(alpha = 0.35f * pulseGlow),
                    startAngle = -diskRotation * 0.6f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - rx * 1.12f, cy - ry * 1.3f),
                    size = Size(rx * 2.24f, ry * 2.6f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Subtle event horizon silhouette circle
            drawCircle(color = Color(0xFF02040A), radius = 34.dp.toPx(), center = Offset(cx, cy))
            drawCircle(
                color = gold.copy(alpha = 0.58f * pulseGlow),
                radius = 35.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding()
        ) {
            // Top Controls Bar: Cosmic Score Toggle, Timeline Play/Pause, Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(0.8.dp, gold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (!isMuted) gold else Color(0xFF64748B))
                        )
                        Text(
                            text = if (isMuted) "SCORE MUTED" else "INTERSTELLAR THEME",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = if (isMuted) Color(0xFF94A3B8) else Color(0xFFFDE68A)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isPlayingTimeline = !isPlayingTimeline
                            if (isPlayingTimeline && revealedCount >= WorldPulseMilestones.size) {
                                revealedCount = 1
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("easter_egg_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlayingTimeline) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlayingTimeline) "Pause timeline" else "Play timeline",
                            tint = gold
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isMuted = !isMuted
                            audioPlayer.setMuted(isMuted)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("easter_egg_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = if (isMuted) "Unmute space music" else "Mute space music",
                            tint = if (isMuted) Color(0xFF94A3B8) else cyan
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            audioPlayer.stop()
                            onClose()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("easter_egg_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close version timeline",
                            tint = Color.White
                        )
                    }
                }
            }

            // Hero Header with Glowing WorldPulse Emblem
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlowingWorldPulseIcon(
                    size = 64.dp,
                    glowColor = cyan,
                    accentGold = gold,
                    contentDescription = "WorldPulse cosmic emblem"
                )
                Text(
                    text = "WORLDPULSE TIMELINE",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.2.sp,
                        fontSize = 20.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "Do not go gentle into old versions · v3.13.24 → v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated Vertical Orbital Release Timeline
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                itemsIndexed(WorldPulseMilestones, key = { _, m -> m.version }) { index, milestone ->
                    val isVisible = index < revealedCount
                    val accent = Color(milestone.accentHex)

                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(450)) + slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                            initialOffsetX = { it / 5 }
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Vertical glowing timeline spine & pulsing version node
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(28.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (milestone.isCurrent) 16.dp else 11.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                        .border(
                                            width = if (milestone.isCurrent) 2.5.dp else 1.5.dp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            shape = CircleShape
                                        )
                                )
                                if (index < WorldPulseMilestones.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(92.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        accent.copy(alpha = 0.85f),
                                                        Color(WorldPulseMilestones[index + 1].accentHex).copy(alpha = 0.35f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (milestone.isCurrent) {
                                    accent.copy(alpha = 0.14f)
                                } else {
                                    Color(0xFF0E1525).copy(alpha = 0.84f)
                                },
                                border = BorderStroke(
                                    width = if (milestone.isCurrent) 1.3.dp else 0.85.dp,
                                    color = accent.copy(alpha = if (milestone.isCurrent) 0.72f else 0.34f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = milestone.version,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 0.6.sp
                                            ),
                                            color = accent
                                        )
                                        if (milestone.isCurrent) {
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = accent
                                            ) {
                                                Text(
                                                    text = "CURRENT",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 8.5.sp
                                                    ),
                                                    color = Color(0xFF090D16),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = milestone.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = milestone.summary,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp
                                        ),
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
