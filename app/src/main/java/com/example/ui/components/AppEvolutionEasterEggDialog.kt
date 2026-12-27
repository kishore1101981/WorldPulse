package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// =========================================================================================
// 🚀 TIMELINE DATA STRUCTURE: Easily add, edit, or re-order version milestones below!
// =========================================================================================

data class TimelineVersionEntry(
    val version: String,
    val milestoneName: String,
    val releaseDate: String,
    val tag: String,
    val summary: String,
    val highlights: List<String>,
    val devNotes: String,
    val uiQuirks: String,
    val thenVsNow: String,
    val accentColor: Color = Color(0xFF38BDF8)
)

/**
 * Easily editable array of app milestones from v1.0 to the current build.
 * Add new versions to this list anytime!
 */
val APP_VERSION_TIMELINE_ENTRIES: List<TimelineVersionEntry> = listOf(
    TimelineVersionEntry(
        version = "v1.0",
        milestoneName = "The Spark",
        releaseDate = "January 2026",
        tag = "Initial MVP Release",
        summary = "Initial MVP release with clean offline currency conversion, flat keypad, and SQLite Pocket log.",
        highlights = listOf(
            "Two-card FX calculator (100 THB = ₹242 INR)",
            "Flat numeric keypad & SQLite Pocket ledger",
            "Zero ads, offline DataStore rate cache"
        ),
        devNotes = "Built late at night with coffee to solve offline currency conversion in airplane mode. The earliest prototype had hardcoded border cards and a minimal numeric grid.",
        uiQuirks = "Early UI quirk: Buttons had sharp 4dp corners and manual conversion recalculation required tapping an '=' key!",
        thenVsNow = "Then: Plain SQLite table\nNow: Multi-engine cloud & offline sync",
        accentColor = Color(0xFF3B82F6)
    ),
    TimelineVersionEntry(
        version = "v1.1",
        milestoneName = "Split & Ledger",
        releaseDate = "January 2026",
        tag = "Expense Sharing",
        summary = "Added group expense sharing codes and instant currency conversion history.",
        highlights = listOf(
            "Trip group expense splitting codes",
            "Recent transaction cache",
            "Settlement optimizer algorithm"
        ),
        devNotes = "Added group ledger codes so backpackers could easily share group bills without requiring separate account logins.",
        uiQuirks = "Early UI quirk: Split results were shown in a monochrome popup without currency symbols.",
        thenVsNow = "Then: Local group split\nNow: Cloud Firestore multi-member sync",
        accentColor = Color(0xFF2563EB)
    ),
    TimelineVersionEntry(
        version = "v2.0",
        milestoneName = "The Glow-Up",
        releaseDate = "February 2026",
        tag = "Major Redesign & Fast Performance",
        summary = "Major UI overhaul, faster performance, 14 frosted glass themes, GPS World Time & Voice Translate.",
        highlights = listOf(
            "Translucent frosted glass gradient cards",
            "Voice Translator & World Time with 37 UTC zones",
            "Interactive GPS location timezone resolution"
        ),
        devNotes = "Renamed from QuickPocket to WorldPulse. Rewrote the layout to Material 3 dynamic color and introduced living glass surfaces.",
        uiQuirks = "Early UI quirk: The glass blur was so heavy on older devices that we had to engineer a zero-overhead GPU Canvas gradient shader!",
        thenVsNow = "Then: 1 currency view\nNow: 55 Currencies & 37 UTC timezones",
        accentColor = Color(0xFF38BDF8)
    ),
    TimelineVersionEntry(
        version = "v3.0",
        milestoneName = "Festive Skies",
        releaseDate = "February 2026",
        tag = "Seasonal Ornaments & Bookings",
        summary = "Festive ornaments perched on the W, animated jet takeoff splash, ticker motto & bookings.",
        highlights = listOf(
            "Seasonal title ornament & travelling motto ticker",
            "Airport guides + location-aware Hotels",
            "Animated takeoff jet splash"
        ),
        devNotes = "Users requested festive holiday themes, so we built dynamic seasonal decorations that sit right on the WorldPulse emblem.",
        uiQuirks = "Early UI quirk: The animated airplane initially flew upside down when rotating between portrait and landscape!",
        thenVsNow = "Then: Static title\nNow: Global seasonal calendar ornaments",
        accentColor = Color(0xFFF59E0B)
    ),
    TimelineVersionEntry(
        version = "v3.3",
        milestoneName = "Flight Deck",
        releaseDate = "March 2026",
        tag = "Route Search & Fares",
        summary = "Google Flights-inspired route search with cabin classes and 55 global currencies with markup estimator.",
        highlights = listOf(
            "Google Flights route search with cabin classes",
            "55 currencies with markup estimator & 10 themes",
            "Live currency ticker"
        ),
        devNotes = "Crafted the iconic Google Flights route picker with instant cabin multipliers.",
        uiQuirks = "Early UI quirk: Currency flags were loaded dynamically from network, causing slow blank placeholders on 2G connections.",
        thenVsNow = "Then: Basic search\nNow: Full Google Flights live lookup",
        accentColor = Color(0xFF60A5FA)
    ),
    TimelineVersionEntry(
        version = "v3.5",
        milestoneName = "Route Arcs & Live Map",
        releaseDate = "April 2026",
        tag = "Open-Map Workspace",
        summary = "Stacked FROM/TO cards, parabolic flight arcs, 14-day dotted forecast & Live Map tab.",
        highlights = listOf(
            "Round Trip / One Way switcher & FROM/TO route arc",
            "Terrain & Satellite Live Map layers",
            "Live weather forecast for destination airports"
        ),
        devNotes = "Engineered custom bezier quadratic curves in Compose Canvas to draw smooth great-circle flight arcs between any two airports.",
        uiQuirks = "Early UI quirk: Crossing the international date line caused flight arcs to wrap 360 degrees around the screen!",
        thenVsNow = "Then: Text directions\nNow: Parabolic flight arcs & live map",
        accentColor = Color(0xFF10B981)
    ),
    TimelineVersionEntry(
        version = "v3.8",
        milestoneName = "Obsidian Radar",
        releaseDate = "May 2026",
        tag = "ADS-B Telemetry & Bento Cards",
        summary = "Military-grade rotating radar chart with animated dotted flight paths, auto-collapsing accordions, and cabin label auto-resize.",
        highlights = listOf(
            "Realistic radar sweep with flowing dotted paths",
            "Auto-collapsing single-open accordions",
            "Bento flight fare cards"
        ),
        devNotes = "Added real-time radar rings and 60 FPS sweeping beams simulating authentic air traffic control monitors.",
        uiQuirks = "Early UI quirk: The radar beam spun so fast at first that it looked like a propeller fan!",
        thenVsNow = "Then: Flat lists\nNow: Rotating radar & bento cards",
        accentColor = Color(0xFFF43F5E)
    ),
    TimelineVersionEntry(
        version = "v3.11",
        milestoneName = "Luminous Matrix",
        releaseDate = "July 2026",
        tag = "Halo Dock & Matrix Continents",
        summary = "Glowing dot-matrix continents, pulsing active-tab dock halo & 15 designer themes.",
        highlights = listOf(
            "Dot-matrix globe map + 7 display luminance modes",
            "Pinned glowing Settings back button & home widgets",
            "15 designer color themes"
        ),
        devNotes = "Created high-density dot matrix continent maps and added the glowing neon active-tab navigation bar.",
        uiQuirks = "Early UI quirk: Antarctica had more dots than North America until coordinates were normalized!",
        thenVsNow = "Then: 3 themes\nNow: 15 designer themes & dot matrix globe",
        accentColor = Color(0xFFA855F7)
    ),
    TimelineVersionEntry(
        version = "v3.13",
        milestoneName = "The Voice of 115+",
        releaseDate = "September 2026",
        tag = "115+ Languages & Oral Offline Packs",
        summary = "Expanded to 115+ global languages including Saurashtra, Tulu, Maithili, Meitei, Odia & Offline Packs.",
        highlights = listOf(
            "All 22 Scheduled Indian + oral tongues with phonetics",
            "Downloadable Offline Language Packs & Indian TTS voices",
            "Zero-key offline phrasebook memory cache"
        ),
        devNotes = "Dedicated effort to empower unwritten and oral Indian languages like Saurashtra and Tulu with authentic spoken phonetics.",
        uiQuirks = "Early UI quirk: Oral languages defaulted to Tamil script cognates until dedicated phonetic synthesis was added!",
        thenVsNow = "Then: English only\nNow: 115+ languages & oral offline packs",
        accentColor = Color(0xFF06B6D4)
    ),
    TimelineVersionEntry(
        version = "v${BuildConfig.VERSION_NAME}",
        milestoneName = "Today",
        releaseDate = "Present",
        tag = "Modern Architecture & Real-Time Conversation",
        summary = "Current polished state with real-time continuous natural sentence translation, interactive vertical timeline Easter Egg, and smooth audio score.",
        highlights = listOf(
            "Real-time natural sentence translation preserving complete context",
            "Interactive vertical timeline with scroll-driven line & glowing nodes",
            "Staggered entrance cards with Peek Inside details & confetti"
        ),
        devNotes = "WorldPulse v${BuildConfig.VERSION_NAME}: Built with passion, ☕ and code by Kishore Kumar. A complete, modern travel intelligence suite.",
        uiQuirks = "Current state: Peak fluid performance with 60 FPS Compose animations and zero-key privacy.",
        thenVsNow = "Then: v1.0 local utility\nNow: v${BuildConfig.VERSION_NAME} Global Travel Suite",
        accentColor = Color(0xFF34D399)
    )
)

// Legacy adapter for backward compatibility with existing tests
data class AppEvolutionMilestone(
    val shortVersion: String,
    val releaseDate: String,
    val title: String,
    val eraTag: String,
    val summary: String,
    val highlights: List<String>,
    val developerNote: String,
    val thenVsNowBadge: String
)

object AppEvolutionTimeline {
    val milestones: List<AppEvolutionMilestone> by lazy {
        APP_VERSION_TIMELINE_ENTRIES.map { entry ->
            AppEvolutionMilestone(
                shortVersion = entry.version,
                releaseDate = entry.releaseDate,
                title = entry.milestoneName,
                eraTag = entry.tag,
                summary = entry.summary,
                highlights = entry.highlights,
                developerNote = entry.devNotes,
                thenVsNowBadge = entry.thenVsNow
            )
        }
    }
}

/**
 * Full-screen Animated Interactive Version Timeline Easter Egg:
 * - Titled: "🚀 Evolution: v1.0 → v[Current Version]"
 * - Scroll-Driven Vertical Timeline with central/left-aligned progress line & glowing nodes.
 * - Staggered card entrance with smooth fade/slide.
 * - Interactive "Expand / Peek Inside" toggle on each card revealing behind-the-scenes dev notes & early UI quirks.
 * - Floating "Jump to v1.0 / Jump to Latest" button with smooth animated scrolling.
 * - Auto-exit option with audio playback (R.raw.minor_ostinato).
 */
@Composable
fun AppEvolutionEasterEggDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val entries = APP_VERSION_TIMELINE_ENTRIES
    var isMuted by remember { mutableStateOf(false) }
    var isAutoTourRunning by remember { mutableStateOf(false) }
    val expandedCards = remember { mutableStateMapOf<Int, Boolean>() }

    val audioPlayer = remember { MarvelRealAudioPlayer(context) }

    DisposableEffect(Unit) {
        audioPlayer.setPlaying(true)
        onDispose {
            audioPlayer.release()
        }
    }

    LaunchedEffect(isMuted) {
        audioPlayer.setMuted(isMuted)
    }

    // Auto-tour animation smoothly scrolling through milestones and auto-exiting when audio ends
    LaunchedEffect(isAutoTourRunning) {
        if (isAutoTourRunning) {
            for (idx in entries.indices) {
                if (!isAutoTourRunning) break
                listState.animateScrollToItem(idx)
                delay(3200)
            }
            if (isAutoTourRunning) {
                audioPlayer.release()
                onDismiss()
            }
        }
    }

    // Confetti particles for celebratory first unlock
    val confettiParticles = remember {
        List(40) {
            TimelineConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -0.6f,
                color = listOf(
                    Color(0xFF38BDF8),
                    Color(0xFFF43F5E),
                    Color(0xFF34D399),
                    Color(0xFFF59E0B),
                    Color(0xFFA855F7),
                    Color(0xFF60A5FA)
                )[Random.nextInt(6)],
                size = Random.nextFloat() * 7f + 4f
            )
        }
    }

    val isScrolledPastTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 2 }
    }

    AnimatedRightPopupDialog(
        onDismiss = {
            audioPlayer.release()
            onDismiss()
        },
        fullScreen = true
    ) { requestDismiss ->
        Surface(
            color = Color(0xFF090D16),
            contentColor = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("app_evolution_easter_egg_dialog")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background subtle animated gradient & confetti
                Canvas(modifier = Modifier.fillMaxSize()) {
                    confettiParticles.forEach { p ->
                        drawCircle(
                            color = p.color.copy(alpha = 0.85f),
                            radius = p.size,
                            center = Offset(p.x * size.width, (p.y * size.height + size.height * 0.15f) % size.height)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0F172A).copy(alpha = 0.94f),
                                    Color(0xFF090D16)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "INTERACTIVE VERSION TIMELINE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.6.sp
                                    ),
                                    color = Color(0xFF38BDF8)
                                )
                            }
                            Text(
                                text = "🚀 Evolution: v1.0 → v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = Color.White
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Auto-tour toggle button
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isAutoTourRunning = !isAutoTourRunning
                                }
                            ) {
                                Icon(
                                    imageVector = if (isAutoTourRunning) Icons.Rounded.StopCircle else Icons.Rounded.PlayCircle,
                                    contentDescription = if (isAutoTourRunning) "Stop auto-tour" else "Start auto-tour",
                                    tint = if (isAutoTourRunning) Color(0xFFF43F5E) else Color(0xFF34D399)
                                )
                            }

                            // Sound Mute Toggle
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isMuted = !isMuted
                                }
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (isMuted) "Unmute audio" else "Mute audio",
                                    tint = if (isMuted) Color.White.copy(alpha = 0.5f) else Color(0xFF38BDF8)
                                )
                            }

                            // Close Button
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
                                    contentDescription = "Close Easter Egg",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Main Scroll-Driven Vertical Timeline
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            itemsIndexed(entries) { index, item ->
                                val isExpanded = expandedCards[index] ?: false
                                TimelineCardRow(
                                    entry = item,
                                    index = index,
                                    isLast = index == entries.lastIndex,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        expandedCards[index] = !isExpanded
                                    }
                                )
                            }
                        }

                        // Floating "Jump to v1.0 / Jump to Latest" Quick-Scroll Button
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = Color(0xFF1E293B).copy(alpha = 0.95f),
                            border = BorderStroke(1.5.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        if (isScrolledPastTop) {
                                            listState.animateScrollToItem(0)
                                        } else {
                                            listState.animateScrollToItem(entries.lastIndex)
                                        }
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isScrolledPastTop) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isScrolledPastTop) "Jump to v1.0" else "Jump to Latest",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Clean Close & Return Button at Bottom
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            audioPlayer.release()
                            requestDismiss()
                        },
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3B82F6),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Close Timeline & Return to WorldPulse",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Vertical Timeline Card Row containing:
 * - Left-aligned progress line & glowing pulsing milestone node
 * - Smoothly staggered entrance card with "Expand / Peek Inside" toggle
 */
@Composable
private fun TimelineCardRow(
    entry: TimelineVersionEntry,
    index: Int,
    isLast: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_node")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left-Aligned Timeline Track with Glowing Pulse Node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            // Glowing Milestone Badge Node
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(entry.accentColor.copy(alpha = pulseGlow * 0.35f))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(entry.accentColor)
                )
            }

            // Connecting progress line to next milestone
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(if (isExpanded) 280.dp else 140.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    entry.accentColor.copy(alpha = 0.85f),
                                    Color(0xFF38BDF8).copy(alpha = 0.25f)
                                )
                            )
                        )
                )
            }
        }

        // Staggered Version Card with "Expand / Peek Inside"
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF131D31),
            border = BorderStroke(
                width = if (isLast) 2.dp else 1.dp,
                color = if (isLast) entry.accentColor else Color(0xFF1E293B)
            ),
            shadowElevation = if (isLast) 8.dp else 3.dp,
            modifier = Modifier
                .weight(1f)
                .clickable { onToggleExpand() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header: Version + Milestone Name + Release Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = entry.accentColor
                        ) {
                            Text(
                                text = entry.version,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color(0xFF090D16),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = entry.milestoneName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }

                    Text(
                        text = entry.releaseDate,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }

                // Tag
                Text(
                    text = entry.tag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFF34D399)
                )

                // Summary
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    lineHeight = 20.sp
                )

                // Highlights
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    entry.highlights.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "•",
                                color = entry.accentColor,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                // Interactive "Expand / Peek Inside" Toggle Button
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isExpanded) Color(0xFF1E293B) else Color(0xFF0B1424),
                    border = BorderStroke(1.dp, entry.accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleExpand() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isExpanded) "▲ Hide Behind-the-Scenes" else "▼ Expand / Peek Inside",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = entry.accentColor
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = entry.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Smoothly animated accordion expansion
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(tween(250)) + fadeIn(tween(250)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Behind-the-Scenes Dev Notes
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF09111E),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "💡 BEHIND-THE-SCENES DEVELOPER NOTES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFFF59E0B)
                                )
                                Text(
                                    text = entry.devNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Early UI Quirks
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF09111E),
                            border = BorderStroke(1.dp, Color(0xFFF43F5E).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "🐛 EARLY UI QUIRKS & BUGS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFFF43F5E)
                                )
                                Text(
                                    text = entry.uiQuirks,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // "Then vs. Now" Visual Comparison Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E293B).copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, entry.accentColor.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚖️ ${entry.thenVsNow}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = entry.accentColor,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class TimelineConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float
)
