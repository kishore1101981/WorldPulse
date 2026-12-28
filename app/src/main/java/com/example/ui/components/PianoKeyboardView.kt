package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.update.EasterEggAnimOption
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Chromatic note metadata for the 3-octave (36-key: C3 .. B5) keyboard
 * matching the attached reference layout (21 white keys + 15 black keys).
 */
data class PianoKeySpec(
    val index: Int,
    val isBlack: Boolean,
    val whiteSlot: Int, // 0..20 for white keys; left-adjacent white slot for black keys
    val primaryLabel: String,
    val secondaryLabel: String = ""
)

val THREE_OCTAVE_PIANO_KEYS: List<PianoKeySpec> by lazy {
    val whiteLabels = arrayOf("C", "D", "E", "F", "G", "A", "B")
    val semitoneIsBlack = booleanArrayOf(
        false, true, false, true, false, false, true, false, true, false, true, false
    )
    val sharpLabels = arrayOf("", "C#", "", "D#", "", "", "F#", "", "G#", "", "A#", "")
    val flatLabels = arrayOf("", "D♭", "", "E♭", "", "", "G♭", "", "A♭", "", "B♭", "")

    val keys = ArrayList<PianoKeySpec>(36)
    var whiteCounter = 0
    for (idx in 0 until 36) {
        val semi = idx % 12
        val isBlack = semitoneIsBlack[semi]
        if (isBlack) {
            keys.add(
                PianoKeySpec(
                    index = idx,
                    isBlack = true,
                    whiteSlot = (whiteCounter - 1).coerceAtLeast(0),
                    primaryLabel = sharpLabels[semi],
                    secondaryLabel = flatLabels[semi]
                )
            )
        } else {
            val whiteInOctave = when (semi) {
                0 -> 0
                2 -> 1
                4 -> 2
                5 -> 3
                7 -> 4
                9 -> 5
                else -> 6
            }
            keys.add(
                PianoKeySpec(
                    index = idx,
                    isBlack = false,
                    whiteSlot = whiteCounter,
                    primaryLabel = whiteLabels[whiteInOctave]
                )
            )
            whiteCounter++
        }
    }
    keys
}

/**
 * Interactive 3-octave (C..B × 3) piano keyboard modeled after the reference image.
 * Lights up and physically depresses each key smoothly from left to right in sync
 * with the horizontal version evolution timeline.
 */
@Composable
fun PianoKeyboardView(
    activeKeyIndex: Int,
    keyLocalProgress: Float,
    accentColor: Color,
    isFinished: Boolean,
    onTapKey: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val whiteKeys = THREE_OCTAVE_PIANO_KEYS.filter { !it.isBlack }
    val blackKeys = THREE_OCTAVE_PIANO_KEYS.filter { it.isBlack }
    val whiteCount = whiteKeys.size // 21

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0A0F1A),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f)),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("evolution_piano_keyboard")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            val whiteWidth = maxWidth / whiteCount
            val blackWidth = whiteWidth * 0.68f
            val blackHeight = maxHeight * 0.60f

            // White keys layer
            Row(modifier = Modifier.fillMaxSize()) {
                whiteKeys.forEach { key ->
                    val isActive = key.index == activeKeyIndex && !isFinished
                    val isPassed = key.index < activeKeyIndex || isFinished
                    val pressDepth = if (isActive) {
                        sin((keyLocalProgress * PI.toFloat()).coerceIn(0f, PI.toFloat())) * 3.5f
                    } else 0f

                    val keyBg = when {
                        isActive -> Brush.verticalGradient(
                            listOf(
                                lerp(accentColor, Color.White, 0.35f),
                                lerp(accentColor, Color.White, 0.68f)
                            )
                        )
                        isPassed -> Brush.verticalGradient(
                            listOf(Color(0xFFF1F5F9), lerp(accentColor, Color.White, 0.85f))
                        )
                        else -> Brush.verticalGradient(
                            listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
                        )
                    }

                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 0.6.dp)
                            .graphicsLayer { translationY = pressDepth }
                            .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(keyBg)
                            .border(
                                width = if (isActive) 1.dp else 0.5.dp,
                                color = if (isActive) accentColor else Color(0xFF94A3B8),
                                shape = RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)
                            )
                            .clickable { onTapKey(key.index) }
                            .padding(bottom = 3.dp)
                    ) {
                        Text(
                            text = key.primaryLabel,
                            fontSize = if (whiteWidth < 18.dp) 6.5.sp else 8.sp,
                            fontWeight = if (isActive) FontWeight.Black else FontWeight.SemiBold,
                            color = if (isActive) Color(0xFF04060D) else Color(0xFF1E293B),
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Black keys overlay layer
            blackKeys.forEach { key ->
                val isActive = key.index == activeKeyIndex && !isFinished
                val isPassed = key.index < activeKeyIndex || isFinished
                val pressDepth = if (isActive) {
                    sin((keyLocalProgress * PI.toFloat()).coerceIn(0f, PI.toFloat())) * 3.0f
                } else 0f
                val xOffset = whiteWidth * (key.whiteSlot + 1) - blackWidth / 2f

                val keyBg = when {
                    isActive -> Brush.verticalGradient(
                        listOf(accentColor, lerp(accentColor, Color(0xFF0F172A), 0.35f))
                    )
                    isPassed -> Brush.verticalGradient(
                        listOf(Color(0xFF1E293B), Color(0xFF0B1220))
                    )
                    else -> Brush.verticalGradient(
                        listOf(Color(0xFF111827), Color(0xFF020617))
                    )
                }

                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .offset(x = xOffset)
                        .width(blackWidth)
                        .height(blackHeight)
                        .graphicsLayer { translationY = pressDepth }
                        .shadow(if (isActive) 2.dp else 4.dp, RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                        .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                        .background(keyBg)
                        .border(
                            width = if (isActive) 1.dp else 0.5.dp,
                            color = if (isActive) Color.White else Color(0xFF334155),
                            shape = RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)
                        )
                        .clickable { onTapKey(key.index) }
                        .padding(bottom = 3.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy((-1).dp)
                    ) {
                        Text(
                            text = key.primaryLabel,
                            fontSize = if (blackWidth < 12.dp) 4.8.sp else 5.6.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) Color(0xFF04060D) else Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = key.secondaryLabel,
                            fontSize = if (blackWidth < 12.dp) 4.6.sp else 5.4.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isActive) Color(0xFF04060D) else Color.White.copy(alpha = 0.82f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Editorial alternating horizontal timeline inspired by the attached reference:
 * crisp center horizontal axis with glowing milestone dots, alternating dark-header
 * preview cards above and below the axis, bold version labels opposite each card,
 * and continuous left-to-right scrolling synced precisely to the piano keyboard.
 */
@Composable
fun AlternatingEvolutionTimeline(
    entries: List<VersionEvolutionEntry>,
    scrollProgress: Float,
    activeIndex: Int,
    fxClockSec: Float,
    isPaused: Boolean,
    flippedIndices: Set<Int>,
    animStyle: EasterEggAnimOption = EasterEggAnimOption.ALTERNATING_HORIZON,
    compactHeight: Boolean = false,
    onToggleFlip: (Int) -> Unit,
    onSelectVersion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("evolution_alternating_timeline")
    ) {
        val viewportW = maxWidth
        val slotWidth: Dp = when {
            compactHeight -> 146.dp
            viewportW >= 560.dp -> 236.dp
            else -> 208.dp
        }
        val startPad = (viewportW / 2f - slotWidth / 2f).coerceAtLeast(16.dp)
        val endPad = (viewportW / 2f - slotWidth / 2f).coerceAtLeast(16.dp)
        val totalTrackW = startPad + slotWidth * entries.size + endPad
        val maxScrollPx = with(density) { (slotWidth * (entries.size - 1).coerceAtLeast(0)).toPx() }
        val axisColor = Color(0xFFE2E8F0).copy(alpha = 0.56f)
        val dotAccent = Color(0xFFEF4444)

        // Drive smooth left-to-right scroll directly from master progress while playing
        LaunchedEffect(scrollProgress, maxScrollPx, isPaused) {
            if (maxScrollPx > 0f) {
                val targetPx = (scrollProgress.coerceIn(0f, 1f) * maxScrollPx).toInt()
                if (!isPaused || abs(scrollState.value - targetPx) > 4) {
                    scrollState.scrollTo(targetPx)
                }
            }
        }

        val trackHeight = if (compactHeight) {
            maxHeight.coerceIn(202.dp, 240.dp)
        } else {
            maxHeight.coerceIn(340.dp, 520.dp)
        }
        val cardAreaH = (trackHeight - if (compactHeight) 32.dp else 48.dp) / 2f

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .horizontalScroll(scrollState, enabled = true)
        ) {
            Box(
                modifier = Modifier
                    .width(totalTrackW)
                    .height(trackHeight)
            ) {
                // Continuous horizontal center timeline axis
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(axisColor)
                )
                // Illuminated progress sweep along the center axis (left -> right)
                val litWidth = startPad + slotWidth * (scrollProgress.coerceIn(0f, 1f) * (entries.size - 1).coerceAtLeast(0))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(litWidth.coerceAtMost(totalTrackW))
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFF34D399))
                            )
                        )
                )

                // Alternating version milestone columns
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = startPad, end = endPad),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    entries.forEachIndexed { idx, entry ->
                        val isCardOnTop = idx % 2 == 0
                        val isActive = idx == activeIndex
                        val isPassed = idx < activeIndex
                        val isFlipped = idx in flippedIndices
                        val pulse = 0.5f + 0.5f * sin(fxClockSec * 5.0f)

                        Column(
                            modifier = Modifier
                                .width(slotWidth)
                                .fillMaxHeight()
                                .zIndex(10f - abs(idx - activeIndex).coerceAtMost(8).toFloat())
                                .padding(horizontal = 6.dp)
                                .clickable { onSelectVersion(idx) }
                                .testTag("timeline_node_${entry.version}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top half
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(cardAreaH),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (isCardOnTop) {
                                    TimelineEditorialCard(
                                        entry = entry,
                                        slotIndex = idx,
                                        activeIndex = activeIndex,
                                        isActive = isActive,
                                        isFlipped = isFlipped,
                                        fxClockSec = fxClockSec,
                                        animStyle = animStyle,
                                        compactHeight = compactHeight,
                                        onToggleFlip = { onToggleFlip(idx) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = if (compactHeight) 5.dp else 10.dp)
                                    )
                                } else {
                                    TimelineTextOpposite(
                                        entry = entry,
                                        isActive = isActive,
                                        isTop = true,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                            }

                            // Center axis node dot (larger luminous halo glow & focus frame)
                            Box(
                                modifier = Modifier.size(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .size((30f + 8f * pulse).dp)
                                            .clip(CircleShape)
                                            .background(entry.accentColor.copy(alpha = 0.34f))
                                    )
                                    if (idx == entries.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .border(1.6.dp, Color.White.copy(alpha = 0.90f), RoundedCornerShape(5.dp))
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(if (isActive) 18.dp else 12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isActive -> entry.accentColor
                                                isPassed -> dotAccent
                                                else -> Color(0xFF991B1B)
                                            }
                                        )
                                        .border(
                                            width = if (isActive) 2.2.dp else 1.dp,
                                            color = if (isActive) Color.White else Color.White.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                )
                            }

                            // Bottom half
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(cardAreaH),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                if (!isCardOnTop) {
                                    TimelineEditorialCard(
                                        entry = entry,
                                        slotIndex = idx,
                                        activeIndex = activeIndex,
                                        isActive = isActive,
                                        isFlipped = isFlipped,
                                        fxClockSec = fxClockSec,
                                        animStyle = animStyle,
                                        compactHeight = compactHeight,
                                        onToggleFlip = { onToggleFlip(idx) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = if (compactHeight) 5.dp else 10.dp)
                                    )
                                } else {
                                    TimelineTextOpposite(
                                        entry = entry,
                                        isActive = isActive,
                                        isTop = false,
                                        modifier = Modifier.padding(top = 12.dp)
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

@Composable
private fun TimelineTextOpposite(
    entry: VersionEvolutionEntry,
    isActive: Boolean,
    isTop: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        if (isTop) {
            Text(
                text = entry.tagline,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = if (isActive) Color.White.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.68f),
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.version,
                fontSize = if (isActive) 27.sp else 20.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = if (isActive) lerp(entry.accentColor, Color.White, 0.35f) else Color.White.copy(alpha = 0.90f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = entry.releaseDate,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.White.copy(alpha = 0.60f)
            )
        } else {
            Text(
                text = entry.version,
                fontSize = if (isActive) 27.sp else 20.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = if (isActive) lerp(entry.accentColor, Color.White, 0.35f) else Color.White.copy(alpha = 0.90f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = entry.releaseDate,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.White.copy(alpha = 0.60f)
            )
            Text(
                text = entry.tagline,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = if (isActive) Color.White.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.68f),
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TimelineEditorialCard(
    entry: VersionEvolutionEntry,
    slotIndex: Int,
    activeIndex: Int,
    isActive: Boolean,
    isFlipped: Boolean,
    fxClockSec: Float,
    animStyle: EasterEggAnimOption,
    compactHeight: Boolean = false,
    onToggleFlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = entry.accentColor
    val delta = slotIndex - activeIndex
    val absDelta = abs(delta).coerceAtMost(4)
    val phase = fxClockSec * 3.8f + slotIndex * 0.85f
    val borderColor = if (animStyle == EasterEggAnimOption.PRISM_SHIMMER && isActive) {
        val hueMix = 0.5f + 0.5f * sin(fxClockSec * 4.5f)
        lerp(Color(0xFF38BDF8), Color(0xFFF43F5E), hueMix)
    } else if (isActive) {
        accent
    } else {
        Color.White.copy(alpha = 0.22f)
    }

    val specularBias = when (animStyle) {
        EasterEggAnimOption.ALTERNATING_HORIZON -> -delta * 0.14f + sin(fxClockSec * 1.6f) * 0.12f
        EasterEggAnimOption.CAROUSEL_3D -> -delta * 0.28f
        EasterEggAnimOption.WARP_TUNNEL -> sin(fxClockSec * 3.0f + slotIndex) * 0.35f
        EasterEggAnimOption.PRISM_SHIMMER -> cos(fxClockSec * 3.2f + slotIndex) * 0.45f
        else -> -delta * 0.18f + sin(fxClockSec * 2.1f + slotIndex * 0.4f) * 0.18f
    }.coerceIn(-0.9f, 0.9f)

    Surface(
        shape = RoundedCornerShape(if (compactHeight) 14.dp else 18.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(
            width = if (isActive) 2.4.dp else 1.1.dp,
            color = borderColor
        ),
        shadowElevation = if (isActive) 24.dp else 6.dp,
        modifier = modifier
            .height(if (compactHeight) 92.dp else 186.dp)
            .graphicsLayer {
                cameraDistance = 20f * density
                var sX = if (isActive) 1.12f else 0.90f
                var sY = if (isActive) 1.12f else 0.90f
                var tX = 0f
                var tY = 0f
                var rotX = if (isActive) 6f * sin(fxClockSec * 2.4f) else 0f
                var rotY = delta * -12f
                var rotZ = 0f
                var a = if (isActive) 1f else (0.86f - absDelta * 0.07f).coerceAtLeast(0.55f)

                when (animStyle) {
                    EasterEggAnimOption.ALTERNATING_HORIZON -> {
                        rotY = (delta * -18f).coerceIn(-42f, 42f)
                        rotX = if (isActive) 7f * sin(fxClockSec * 2.2f) else (if (slotIndex % 2 == 0) 10f else -10f)
                        tY = if (isActive) -7f * sin(fxClockSec * 2.5f) else 0f
                    }
                    EasterEggAnimOption.ZOOM_BURST -> {
                        val pop = if (isActive) 1.15f + 0.035f * sin(fxClockSec * 5.5f) else (0.84f - absDelta * 0.06f).coerceAtLeast(0.68f)
                        sX = pop
                        sY = pop
                        rotY = (delta * -22f).coerceIn(-44f, 44f)
                        rotX = if (isActive) 6f * cos(fxClockSec * 3.0f) else -10f
                        a = if (isActive) 1f else 0.70f
                    }
                    EasterEggAnimOption.CAROUSEL_3D -> {
                        val angleRad = (delta * 0.44f).coerceIn(-1.2f, 1.2f)
                        rotY = (delta * -26f).coerceIn(-56f, 56f)
                        rotX = 5f * sin(fxClockSec * 1.8f + slotIndex)
                        tX = -sin(angleRad) * (absDelta * 14f)
                        val s = if (isActive) 1.10f else (0.90f - absDelta * 0.06f).coerceAtLeast(0.70f)
                        sX = s
                        sY = s
                    }
                    EasterEggAnimOption.SINUSOIDAL_WAVE -> {
                        tY = sin(phase) * (if (isActive) 12f else 8f)
                        rotZ = cos(phase) * 5.5f
                        rotX = sin(phase) * 16f
                        rotY = cos(phase) * 18f
                    }
                    EasterEggAnimOption.ELASTIC_BOUNCE -> {
                        val bounce = abs(sin(fxClockSec * 4.2f + slotIndex * 0.6f))
                        tY = if (isActive) -15f * bounce else -6f * bounce
                        val s = if (isActive) 1.07f + 0.05f * bounce else 0.91f
                        sX = s
                        sY = s
                        rotX = (1f - bounce) * 14f
                        rotY = (delta * -12f).coerceIn(-30f, 30f)
                    }
                    EasterEggAnimOption.WARP_TUNNEL -> {
                        // 3D supersonic flight banking with wing roll & pitch
                        val zoomScale = if (isActive) 1.14f else (0.82f - absDelta * 0.06f).coerceAtLeast(0.64f)
                        sX = zoomScale
                        sY = zoomScale
                        tX = delta * -14f
                        rotZ = if (isActive) sin(fxClockSec * 2.6f) * 7f else (delta * -6f).coerceIn(-18f, 18f)
                        rotY = (delta * -24f).coerceIn(-48f, 48f)
                        rotX = if (isActive) 8f * cos(fxClockSec * 2.2f) else 12f
                        a = if (isActive) 1f else (0.78f - absDelta * 0.1f).coerceAtLeast(0.35f)
                    }
                    EasterEggAnimOption.FLIP_DECK -> {
                        rotX = if (isActive) sin(fxClockSec * 3.0f) * 14f else -22f
                        rotY = (delta * 22f).coerceIn(-52f, 52f)
                        tY = absDelta * 5f
                    }
                    EasterEggAnimOption.PARALLAX_GLIDE -> {
                        tX = delta * 14f
                        tY = absDelta * 8f
                        rotY = (delta * -18f).coerceIn(-38f, 38f)
                        rotX = if (isActive) 6f else -10f
                        val s = if (isActive) 1.08f else 0.89f
                        sX = s
                        sY = s
                    }
                    EasterEggAnimOption.HOLOGRAM_PULSE -> {
                        a = if (isActive) 0.92f + 0.08f * sin(fxClockSec * 9f) else 0.64f + 0.12f * sin(phase)
                        tY = sin(fxClockSec * 4.5f + slotIndex) * 5.5f
                        rotY = sin(fxClockSec * 2.2f + slotIndex) * 18f
                        rotX = cos(fxClockSec * 1.9f + slotIndex) * 12f
                    }
                    EasterEggAnimOption.HELIX_TWIST -> {
                        val dir = if (slotIndex % 2 == 0) 1f else -1f
                        val twist = fxClockSec * 2.2f + slotIndex * 0.75f
                        rotZ = if (isActive) sin(twist) * 6f else dir * 9f
                        rotY = (sin(twist) * 26f) + delta * -12f
                        rotX = cos(twist) * 14f
                        tY = sin(twist) * 7f
                    }
                    EasterEggAnimOption.ACCORDION_FAN -> {
                        sX = if (isActive) 1.06f else 0.82f
                        rotY = if (isActive) 4f * sin(fxClockSec * 2f) else (if (delta < 0) 38f else -38f)
                        rotX = if (isActive) 0f else 10f
                    }
                    EasterEggAnimOption.DOMINO_CASCADE -> {
                        tY = (delta * 7f).coerceIn(-20f, 20f)
                        rotZ = (delta * 4.8f).coerceIn(-14f, 14f)
                        rotY = (delta * -20f).coerceIn(-44f, 44f)
                        rotX = (delta * 7f).coerceIn(-18f, 18f)
                    }
                    EasterEggAnimOption.RADAR_LOCK -> {
                        val lockScale = if (isActive) 1.10f + 0.03f * cos(fxClockSec * 6.5f) else 0.90f
                        sX = lockScale
                        sY = lockScale
                        rotY = (delta * -16f).coerceIn(-36f, 36f)
                        rotX = if (isActive) 5f * sin(fxClockSec * 3.5f) else 0f
                    }
                    EasterEggAnimOption.PRISM_SHIMMER -> {
                        val s = if (isActive) 1.09f else 0.92f
                        sX = s
                        sY = s
                        rotY = sin(fxClockSec * 2.4f + slotIndex) * 22f
                        rotX = cos(fxClockSec * 2.0f + slotIndex) * 12f
                    }
                }

                scaleX = sX
                scaleY = sY
                translationX = tX
                translationY = tY
                rotationX = rotX
                rotationY = rotY
                rotationZ = rotZ
                alpha = a
            }
            .clickable { onToggleFlip() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
        if (!isFlipped) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Dark highlighted title band (matches reference image card header!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF111827))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = entry.uniqueName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 13.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Era interface preview visual + corner flip icon badge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFF060B16)),
                    contentAlignment = Alignment.Center
                ) {
                    VersionUiMockup(
                        version = entry.version,
                        accentColor = accent,
                        timeSec = fxClockSec,
                        modifier = Modifier
                            .width(if (compactHeight) 104.dp else 128.dp)
                            .graphicsLayer {
                                val pX = (delta * -7f).coerceIn(-16f, 16f)
                                translationX = pX
                                val sc = if (compactHeight) {
                                    if (isActive) 0.80f else 0.72f
                                } else {
                                    if (isActive) 0.94f else 0.80f
                                }
                                scaleX = sc
                                scaleY = sc
                            }
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.62f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Flip,
                                contentDescription = "Flip ${entry.version} card for details",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        } else {
            // Back face revealing full NEW / BETTER / FIXED bullet highlights
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B1222))
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = entry.version,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = accent
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Flip,
                        contentDescription = "Flip back",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = "NEW: ${entry.newFeatures.joinToString(", ")}",
                    fontSize = 8.5.sp,
                    lineHeight = 11.sp,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.improvements.isNotEmpty()) {
                    Text(
                        text = "BETTER: ${entry.improvements.joinToString(", ")}",
                        fontSize = 8.5.sp,
                        lineHeight = 11.sp,
                        color = Color(0xFF7DD3FC),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (entry.fixes.isNotEmpty()) {
                    Text(
                        text = "FIXED: ${entry.fixes.joinToString(", ")}",
                        fontSize = 8.5.sp,
                        lineHeight = 11.sp,
                        color = Color(0xFF6EE7B7),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
            // Realistic 3D glass/metallic specular sheen glinting across tilted card face
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                (0.45f + specularBias * 0.35f).coerceIn(0.08f, 0.85f) to Color.White.copy(
                                    alpha = if (isActive) 0.14f else 0.07f
                                ),
                                (0.58f + specularBias * 0.35f).coerceIn(0.18f, 0.94f) to accent.copy(
                                    alpha = if (isActive) 0.12f else 0.04f
                                ),
                                1.0f to Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}
