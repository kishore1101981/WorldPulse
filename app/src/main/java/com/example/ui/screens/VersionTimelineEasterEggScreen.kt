package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.BuildConfig
import com.example.ui.components.GlowingWorldPulseIcon
import com.example.ui.components.SmoothReelsAudioPlayer
import com.example.ui.theme.tabular
import com.example.update.DeveloperPreferences
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin

private data class TimelineReleaseMilestone(
    val version: String,
    val buildLabel: String,
    val statusLabel: String,
    val title: String,
    val summary: String,
    val dateLabel: String,
    val accentHex: Long,
    val isCurrent: Boolean = false
)

private val WorldPulseMilestones = listOf(
    TimelineReleaseMilestone(
        version = "v${BuildConfig.VERSION_NAME}",
        buildLabel = "BUILD ${BuildConfig.VERSION_CODE}",
        statusLabel = "Live Release",
        title = "Glowing Sync Ring, Section Haptics & Clean Guide",
        summary = "App Update screen styled to match ColourOS Reels with a download-synced glowing edge ring around the icon, persisted section haptic feedback with a Settings toggle, and a concise core-only Features Guide.",
        dateLabel = "CURRENT",
        accentHex = 0xFF5B9BFF,
        isCurrent = true
    ),
    TimelineReleaseMilestone(
        version = "v3.13.40",
        buildLabel = "BUILD 100",
        statusLabel = "Previous Release",
        title = "ColourOS Glass, Reels, Centered Icon & 10 MB Diet",
        summary = "ColourOS smoked-glass theme with lavender-peach bokeh, 9 eye-safe glass packs, pill-free title header, vertical snap-scrolling Reels with smooth ambient sound, centered adaptive launcher icon, and silent 1.5 MB cache guard with media shrunk to 1.7 MB.",
        dateLabel = "SAVED",
        accentHex = 0xFFFB923C
    ),
    TimelineReleaseMilestone(
        version = "v3.13.39",
        buildLabel = "BUILD 99",
        statusLabel = "Previous Release",
        title = "Saved Versions, Feedback & Owner Controls",
        summary = "Added persistent Easter Egg version logging, category-tagged Feedback & Improvements, owner PIN-protected structure editor, inline Hello hints, expanded Features Guide, and silent install cache cleanup.",
        dateLabel = "SAVED",
        accentHex = 0xFF8B7AE6
    ),
    TimelineReleaseMilestone(
        version = "v3.13.38",
        buildLabel = "BUILD 98",
        statusLabel = "Feature Update",
        title = "Precision Compass, Glowing Icon & Hello Tooltips",
        summary = "Sensor-fused live compass, glowing animated WorldPulse icon, stacked top-right Widgets/Settings, Flight Search prefill fix, 5-zone compact World Time, and Hello hints across 45 languages.",
        dateLabel = "STABLE",
        accentHex = 0xFFFB923C
    ),
    TimelineReleaseMilestone(
        version = "v3.13.37",
        buildLabel = "BUILD 97",
        statusLabel = "Cockpit Polish",
        title = "Single-Screen Home & Clean Layout",
        summary = "Compacted Home cards so search, flights, radar, clocks, currency, compass, and translator fit cleanly in a single screen view.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFF5B9BFF
    ),
    TimelineReleaseMilestone(
        version = "v3.13.36",
        buildLabel = "BUILD 96",
        statusLabel = "Visual Engine",
        title = "Centered Icon & 0%–100% Pure-Canvas FX",
        summary = "Re-centered WorldPulse emblem across adaptive safe zones and layered orbital radar, sonar ripples, aurora ribbons, and trajectory jet bursts.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFF8B7AE6
    ),
    TimelineReleaseMilestone(
        version = "v3.13.35",
        buildLabel = "BUILD 95",
        statusLabel = "Architecture",
        title = "Orbit HUD Cockpit & Synced Video Loader",
        summary = "Launched the unified Orbit HUD Home dashboard and Media3 progress-synced loading controller.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFF5B9BFF
    ),
    TimelineReleaseMilestone(
        version = "v3.13.34",
        buildLabel = "BUILD 94",
        statusLabel = "Route Logic",
        title = "Route Detour Filter & Metro Hub Compare",
        summary = "Removed extreme backward codeshare detours and introduced 1-tap same-city airport comparison (DMK ↔ BKK).",
        dateLabel = "ARCHIVED",
        accentHex = 0xFFFB923C
    ),
    TimelineReleaseMilestone(
        version = "v3.13.28",
        buildLabel = "BUILD 88",
        statusLabel = "Radar Maps",
        title = "Keyless Live Maps & Glass Themes",
        summary = "Migrated radar maps to keyless ArcGIS/OSM tiles, expanded glass theme packs, and refined runway landing physics.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFF8B7AE6
    ),
    TimelineReleaseMilestone(
        version = "v3.13.27",
        buildLabel = "BUILD 87",
        statusLabel = "Upgrade Cinema",
        title = "4K Airliner Upgrade Cinema",
        summary = "Synchronized twin-turbofan spool-up, runway thumps, and touchdown chimes with upgrade progress.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFFFB923C
    ),
    TimelineReleaseMilestone(
        version = "v3.13.26",
        buildLabel = "BUILD 86",
        statusLabel = "Retina HUD",
        title = "Retina @2x Radar Tiles & 3D Depth",
        summary = "Crisp density-aware city labels across 1–10 km radar zoom steps and perspective wireframe depth.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFF5B9BFF
    ),
    TimelineReleaseMilestone(
        version = "v3.13.25",
        buildLabel = "BUILD 85",
        statusLabel = "Diagnostics",
        title = "3-Tap Developer Options & Randomizer",
        summary = "Compact secret diagnostics menu with live previews, animation styles, and owner structure tools.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFF8B7AE6
    ),
    TimelineReleaseMilestone(
        version = "v3.13.24",
        buildLabel = "BUILD 84",
        statusLabel = "Telemetry",
        title = "Overhead Flight Telemetry Widget",
        summary = "Live callsign, route, altitude, heading, and radius alerts passing overhead.",
        dateLabel = "ARCHIVED",
        accentHex = 0xFFFB923C
    )
)

/**
 * Full-screen Version Timeline Easter Egg redesigned as vertical snap-scrolling Reels
 * styled in the ColourOS smoked-glass aesthetic with soft lavender/peach bokeh aurora
 * and a smooth synthesized ambient pad + gentle glass-swoosh sound on each Reel scroll.
 */
@Composable
fun VersionTimelineEasterEggScreen(
    onClose: () -> Unit,
    onOpenStructureEditor: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val mergedMilestones = remember(context) {
        DeveloperPreferences.recordCurrentVersionIfNeeded(
            context,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE
        )
        val saved = DeveloperPreferences.getSavedVersionHistory(context)
        val curatedByNorm = WorldPulseMilestones.associateBy { it.version.removePrefix("v") }
        val dateFmt = SimpleDateFormat("MMM d", Locale.US)

        val merged = mutableListOf<TimelineReleaseMilestone>()
        val seenNorm = mutableSetOf<String>()

        val currentEntry = WorldPulseMilestones.first()
        merged += currentEntry
        seenNorm += currentEntry.version.removePrefix("v")

        saved.forEachIndexed { idx, entry ->
            val norm = entry.versionName.removePrefix("v")
            if (seenNorm.add(norm)) {
                val curated = curatedByNorm[norm]
                if (curated != null) {
                    merged += curated.copy(isCurrent = false)
                } else {
                    val savedDate = if (entry.recordedAtMillis > 0L) {
                        dateFmt.format(Date(entry.recordedAtMillis)).uppercase(Locale.US)
                    } else "SAVED"
                    val palette = listOf(0xFF5B9BFFL, 0xFFFB923CL, 0xFF8B7AE6L)
                    merged += TimelineReleaseMilestone(
                        version = "v$norm",
                        buildLabel = "BUILD ${entry.versionCode}",
                        statusLabel = "Saved Update",
                        title = "App Update · v$norm",
                        summary = "Automatically recorded inside your WorldPulse Reels version archive on this device.",
                        dateLabel = savedDate,
                        accentHex = palette[idx % palette.size],
                        isCurrent = false
                    )
                }
            }
        }

        WorldPulseMilestones.forEach { curated ->
            val norm = curated.version.removePrefix("v")
            if (seenNorm.add(norm)) {
                merged += curated.copy(isCurrent = false)
            }
        }
        merged
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { mergedMilestones.size })
    val audioPlayer = remember { SmoothReelsAudioPlayer() }
    var isMuted by remember { mutableStateOf(false) }
    var isAutoPlaying by remember { mutableStateOf(true) }

    BackHandler(onBack = {
        audioPlayer.release()
        onClose()
    })

    DisposableEffect(Unit) {
        audioPlayer.startAmbientLoop(scope)
        onDispose {
            audioPlayer.release()
        }
    }

    // Play silky glass-swoosh chime whenever a Reel settles into view
    LaunchedEffect(pagerState.settledPage) {
        audioPlayer.playReelTransition(scope, pagerState.settledPage)
    }

    // Smooth Reels auto-advance when playing
    LaunchedEffect(isAutoPlaying, pagerState.settledPage, mergedMilestones.size) {
        if (!isAutoPlaying || mergedMilestones.size <= 1) return@LaunchedEffect
        delay(4200L)
        if (isAutoPlaying) {
            val nextPage = (pagerState.settledPage + 1) % mergedMilestones.size
            runCatching {
                pagerState.animateScrollToPage(
                    page = nextPage,
                    animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val inf = rememberInfiniteTransition(label = "colour_os_reels_aurora")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
        label = "aurora_drift"
    )
    val hintBob by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "swipe_hint_bob"
    )

    val skyBlue = Color(0xFF5B9BFF)
    val amber = Color(0xFFFB923C)
    val lavender = Color(0xFF8B7AE6)
    val peach = Color(0xFFD9846B)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0D1B), Color(0xFF13112B), Color(0xFF1B1536))
                )
            )
            .testTag("version_timeline_easter_egg")
    ) {
        // ColourOS Bokeh Aurora Backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val peachCenter = Offset(
                x = w * (0.28f + 0.08f * sin(drift)),
                y = h * (0.62f + 0.05f * sin(drift + 1.2f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(peach.copy(alpha = 0.36f), peach.copy(alpha = 0.12f), Color.Transparent),
                    center = peachCenter,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = peachCenter
            )

            val lavenderCenter = Offset(
                x = w * (0.74f + 0.07f * sin(drift + 2.4f)),
                y = h * (0.36f + 0.06f * sin(drift + 0.5f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lavender.copy(alpha = 0.38f), skyBlue.copy(alpha = 0.12f), Color.Transparent),
                    center = lavenderCenter,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = lavenderCenter
            )

            val lowerGlow = Offset(
                x = w * (0.62f - 0.06f * sin(drift + 3.1f)),
                y = h * 0.88f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lavender.copy(alpha = 0.42f), Color.Transparent),
                    center = lowerGlow,
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = lowerGlow
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding()
        ) {
            // Top Controls Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlowingWorldPulseIcon(
                        size = 34.dp,
                        glowColor = skyBlue,
                        accentGold = amber,
                        contentDescription = "WorldPulse Reels emblem"
                    )
                    Column {
                        Text(
                            text = "Version Reels",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = if (isMuted) "Sound muted · ${mergedMilestones.size} releases"
                            else "Smooth audio · ${pagerState.settledPage + 1} / ${mergedMilestones.size}",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = Color(0xFFC7D2FE)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isAutoPlaying = !isAutoPlaying
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("easter_egg_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isAutoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isAutoPlaying) "Pause auto-scroll" else "Play auto-scroll",
                            tint = skyBlue
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenStructureEditor()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("easter_egg_structure_editor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Owner App Structure Editor",
                            tint = amber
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
                            contentDescription = if (isMuted) "Unmute ambient sound" else "Mute ambient sound",
                            tint = if (isMuted) Color(0xFF94A3B8) else skyBlue
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            audioPlayer.release()
                            onClose()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("easter_egg_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close version reels",
                            tint = Color.White
                        )
                    }
                }
            }

            // Vertical Snap-Scrolling Reels Stage with Right-Edge Progress Rail
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("easter_egg_reels_pager"),
                    beyondViewportPageCount = 1
                ) { page ->
                    val milestone = mergedMilestones[page]
                    val prevMilestone = mergedMilestones.getOrNull(page - 1)
                    val nextMilestone = mergedMilestones.getOrNull(page + 1)
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 18.dp, end = 28.dp, top = 10.dp, bottom = 24.dp)
                            .graphicsLayer {
                                val scale = lerp(1f, 0.90f, pageOffset.coerceIn(0f, 1f))
                                scaleX = scale
                                scaleY = scale
                                alpha = lerp(1f, 0.45f, pageOffset.coerceIn(0f, 1f))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Stacked ColourOS Ghost Card 1 (previous/archive peek)
                            if (prevMilestone != null) {
                                SmokedGlassPeekCard(
                                    statusLabel = prevMilestone.statusLabel,
                                    version = prevMilestone.version,
                                    accent = Color(prevMilestone.accentHex),
                                    widthFraction = 0.86f,
                                    alpha = 0.56f
                                )
                                Spacer(modifier = Modifier.height((-18).dp))
                            }

                            // Stacked ColourOS Ghost Card 2 (next release peek)
                            if (nextMilestone != null) {
                                SmokedGlassPeekCard(
                                    statusLabel = nextMilestone.statusLabel,
                                    version = nextMilestone.version,
                                    accent = amber,
                                    widthFraction = 0.93f,
                                    alpha = 0.72f
                                )
                                Spacer(modifier = Modifier.height((-16).dp))
                            }

                            // Hero Active Reel Smoked-Glass Card
                            HeroVersionReelCard(
                                milestone = milestone,
                                reelNumber = page + 1,
                                totalReels = mergedMilestones.size
                            )
                        }
                    }
                }

                // Right-edge minimal vertical Reel progress rail
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp)
                        .fillMaxHeight(0.45f),
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    mergedMilestones.forEachIndexed { idx, item ->
                        val isActive = idx == pagerState.settledPage
                        Box(
                            modifier = Modifier
                                .width(if (isActive) 4.dp else 3.dp)
                                .height(if (isActive) 20.dp else 7.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(
                                    if (isActive) Color(item.accentHex)
                                    else Color.White.copy(alpha = 0.28f)
                                )
                        )
                    }
                }

                // Subtle bottom swipe cue
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .graphicsLayer { translationY = hintBob },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (pagerState.settledPage < mergedMilestones.lastIndex) {
                            "Swipe up for next release"
                        } else {
                            "Swipe down to revisit latest"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SmokedGlassPeekCard(
    statusLabel: String,
    version: String,
    accent: Color,
    widthFraction: Float,
    alpha: Float
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(68.dp)
            .graphicsLayer { this.alpha = alpha }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF141A28).copy(alpha = 0.85f), Color(0xFF0C111B).copy(alpha = 0.72f))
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
                text = statusLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = version,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun HeroVersionReelCard(
    milestone: TimelineReleaseMilestone,
    reelNumber: Int,
    totalReels: Int
) {
    val shape = RoundedCornerShape(26.dp)
    val accent = Color(milestone.accentHex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF141A28).copy(alpha = 0.88f),
                        Color(0xFF0C111B).copy(alpha = 0.82f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        accent.copy(alpha = 0.22f),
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
            // Top Header matching ColorOS screenshot ("Boarding" + small rounded airplane chip)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = milestone.statusLabel,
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
                        text = "${milestone.buildLabel} · Reel $reelNumber of $totalReels",
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        color = Color(0xFFCBD5E1).copy(alpha = 0.85f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.48f),
                    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (milestone.isCurrent) Icons.Rounded.AutoAwesome else Icons.Rounded.Flight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // Release Title & Highlights
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = milestone.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 21.sp
                    ),
                    color = Color(0xFFDCE2F0).copy(alpha = 0.86f)
                )
            }

            // Dotted horizontal divider echoing ColorOS flight card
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

            // Bold Tabular Version & Date Footer echoing ETD/ETA layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = milestone.version,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            letterSpacing = (-0.6).sp
                        ).tabular(),
                        color = Color.White
                    )
                    Text(
                        text = "WorldPulse Release",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF94A3B8)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = milestone.dateLabel,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ).tabular(),
                        color = accent
                    )
                    Text(
                        text = if (milestone.isCurrent) "Installed Now" else "Saved Log",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}
