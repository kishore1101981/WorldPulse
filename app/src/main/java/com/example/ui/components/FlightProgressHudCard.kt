package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Color accent palette for the glowing flight progress HUD card.
 * Lime matches on-time / en-route cruise; Orange matches scheduled / approaching / advisory states.
 */
enum class FlightHudTone {
    LIME,
    ORANGE
}

private val HudLimeLight = Color(0xFFEAFF6C)
private val HudLimeMain = Color(0xFFBDF02A)
private val HudLimeGlow = Color(0xFFC3F533)
private val HudOrangeLight = Color(0xFFFFD4AC)
private val HudOrangeMain = Color(0xFFFF8F33)
private val HudOrangeGlow = Color(0xFFFF9A3D)
private val HudObsidian = Color(0xFF060708)
private val HudTrackDark = Color(0xFF1A1C1E)
private val HudBoxFill = Color(0xFF0E1012)

/**
 * Glowing flight progress card styled after the futuristic dark obsidian flight tracker HUD:
 * - Oversized ORIGIN -> DESTINATION IATA codes with city names & local day/time
 * - Right framed telemetry box showing ETA, destination timezone, glowing status line & chevron badge
 * - Thick glowing rounded progress bar with leading airplane icon and -Xh Ym remaining countdown
 */
@Composable
fun FlightProgressHudCard(
    originIata: String,
    originCity: String,
    originDateTime: String,
    destIata: String,
    destCity: String,
    destDateTime: String,
    etaLabel: String,
    destTimezoneLabel: String,
    statusHighlightText: String,
    remainingLabel: String,
    progressFraction: Float,
    tone: FlightHudTone,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val shape = RoundedCornerShape(if (compact) 22.dp else 24.dp)
    val clampedProgress = progressFraction.coerceIn(0.16f, 0.96f)

    val barStartColor = if (tone == FlightHudTone.LIME) HudLimeLight else HudOrangeLight
    val barEndColor = if (tone == FlightHudTone.LIME) HudLimeMain else HudOrangeMain
    val glowColor = if (tone == FlightHudTone.LIME) HudLimeGlow else HudOrangeGlow
    val arrowColor = if (tone == FlightHudTone.LIME) Color(0xFFCEFA3A) else Color(0xFFFFA53B)
    // Complementary status text color matching the reference card contrast
    val highlightColor = if (tone == FlightHudTone.LIME) Color(0xFFFF9C33) else Color(0xFFC8F73B)

    val speckles = remember {
        // Deterministic subtle starlight/dust specks across the dark HUD backdrop
        List(72) { idx ->
            val a = (idx * 37.3) % 100.0 / 100.0
            val b = (idx * 61.7 + sin(idx.toDouble()) * 14.0).let { ((it % 100.0) + 100.0) % 100.0 / 100.0 }
            val r = 0.7f + (idx % 3) * 0.35f
            val alpha = 0.14f + (idx % 4) * 0.08f
            Triple(a.toFloat(), b.toFloat(), r to alpha)
        }
    }

    val clickableMod = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        modifier.clip(shape)
    }

    Box(
        modifier = clickableMod
            .fillMaxWidth()
            .background(HudObsidian)
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        glowColor.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
    ) {
        // Ambient radial glow + subtle micro-grain speckles behind card content
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            // Top ambient rim glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.32f, 0f),
                    radius = w * 0.65f
                )
            )
            // Progress bar bottom ambient bloom
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.19f),
                        Color.Transparent
                    ),
                    center = Offset(w * (clampedProgress * 0.65f), h * 0.85f),
                    radius = w * 0.55f
                )
            )
            // Subtle deterministic specks near top glow
            speckles.forEach { (fx, fy, meta) ->
                val yNorm = fy * 0.85f
                val fade = (1f - yNorm).coerceIn(0f, 1f)
                drawCircle(
                    color = glowColor.copy(alpha = meta.second * fade * 0.72f),
                    radius = meta.first * density * 0.55f,
                    center = Offset(fx * w, yNorm * h)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 12.dp else 14.dp,
                    vertical = if (compact) 7.dp else 12.dp
                ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 11.dp)
        ) {
            // Top Row: Route Endpoints + Right Framed ETA Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp)
                ) {
                    // Origin Column
                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = originIata,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = if (compact) 21.sp else 24.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp
                            ).tabular(),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = originCity,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 10.sp else 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = originDateTime,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 8.5.sp else 9.sp,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = Color(0xFF9EA4AB),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Route direction",
                        tint = arrowColor,
                        modifier = Modifier
                            .size(if (compact) 20.dp else 24.dp)
                            .offset(y = (-8).dp)
                    )

                    // Destination Column
                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = destIata,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = if (compact) 21.sp else 24.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp
                            ).tabular(),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = destCity,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 10.sp else 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = destDateTime,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 8.5.sp else 9.sp,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = Color(0xFF9EA4AB),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Framed ETA Telemetry Box
                Box(
                    modifier = Modifier
                        .weight(0.92f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(HudBoxFill.copy(alpha = 0.82f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 9.dp, vertical = 7.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = etaLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = if (compact) 10.5.sp else 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                ).tabular(),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF282B30)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.UnfoldMore,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.86f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Text(
                            text = destTimezoneLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 9.sp else 9.5.sp
                            ),
                            color = Color(0xFFA0A6AD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = statusHighlightText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 8.5.sp else 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.2.sp
                            ).tabular(),
                            color = highlightColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Bottom: Thick Glowing Rounded Flight Progress Bar
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 24.dp else 32.dp)
            ) {
                val barHeight = maxHeight
                val fullWidth = maxWidth
                val fillWidth = (fullWidth * clampedProgress).coerceAtLeast(barHeight * 1.4f)

                // Dark pill track + glowing filled bar drawn smoothly via Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val corner = CornerRadius(size.height / 2f, size.height / 2f)
                    val filledW = (size.width * clampedProgress).coerceAtLeast(size.height * 1.4f)

                    // Dark track background
                    drawRoundRect(
                        color = HudTrackDark,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = corner
                    )

                    // Soft layered outer glow around the filled pill
                    for (layer in 3 downTo 1) {
                        val spread = layer * 4.5.dp.toPx()
                        drawRoundRect(
                            color = glowColor.copy(alpha = 0.08f * (4 - layer)),
                            topLeft = Offset(-spread * 0.4f, -spread * 0.55f),
                            size = Size(
                                (filledW + spread * 0.85f).coerceAtMost(size.width + spread),
                                size.height + spread * 1.1f
                            ),
                            cornerRadius = CornerRadius(
                                (size.height + spread) / 2f,
                                (size.height + spread) / 2f
                            )
                        )
                    }

                    // Main glowing gradient progress pill
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(barStartColor, barEndColor),
                            startX = 0f,
                            endX = filledW
                        ),
                        topLeft = Offset.Zero,
                        size = Size(filledW, size.height),
                        cornerRadius = corner
                    )
                }

                // White airplane icon sitting inside the leading edge of the glowing fill
                Box(
                    modifier = Modifier
                        .width(fillWidth)
                        .height(barHeight)
                        .padding(end = 9.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flight,
                        contentDescription = "Flight progress ${(clampedProgress * 100).roundToInt()}%",
                        tint = Color.White,
                        modifier = Modifier
                            .size(if (compact) 15.dp else 17.dp)
                            .rotate(90f)
                    )
                }

                // Remaining time readout on the right side of the dark track
                if (clampedProgress < 0.80f && remainingLabel.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 12.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = remainingLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 10.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ).tabular(),
                            color = Color(0xFFB5BAC1),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
