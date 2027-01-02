package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConnectingAirports
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.LiveFlightOffer
import com.example.ui.theme.tabular
import kotlin.math.atan2

/**
 * Custom split boarding-pass silhouette with top and bottom circular perforation cutout notches
 * aligned along the vertical tear-off stub divider.
 */
class VerticalTicketCutoutShape(
    private val cornerRadiusDp: Dp = 18.dp,
    private val notchRadiusDp: Dp = 9.dp,
    private val splitFraction: Float = 0.72f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cr = with(density) { cornerRadiusDp.toPx() }
        val nr = with(density) { notchRadiusDp.toPx() }
        val notchX = (size.width * splitFraction).coerceIn(cr + nr + 4f, size.width - cr - nr - 4f)

        val path = Path().apply {
            moveTo(0f, cr)
            arcTo(Rect(0f, 0f, 2f * cr, 2f * cr), 180f, 90f, false)

            // Top edge to top perforation notch
            lineTo(notchX - nr, 0f)
            arcTo(Rect(notchX - nr, -nr, notchX + nr, nr), 180f, -180f, false)

            // Top edge to top-right corner
            lineTo(size.width - cr, 0f)
            arcTo(Rect(size.width - 2f * cr, 0f, size.width, 2f * cr), 270f, 90f, false)

            // Right edge
            lineTo(size.width, size.height - cr)
            arcTo(Rect(size.width - 2f * cr, size.height - 2f * cr, size.width, size.height), 0f, 90f, false)

            // Bottom edge to bottom perforation notch
            lineTo(notchX + nr, size.height)
            arcTo(Rect(notchX - nr, size.height - nr, notchX + nr, size.height + nr), 0f, -180f, false)

            // Bottom edge to bottom-left corner
            lineTo(cr, size.height)
            arcTo(Rect(0f, size.height - 2f * cr, 2f * cr, size.height), 90f, 90f, false)

            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Animated parabolic flight trajectory inside the boarding pass ticket.
 * When selected, the aircraft actively flies across the arc with a luminous trail,
 * radar pulses, and smooth heading rotation.
 */
@Composable
fun FlyingTicketFlightTrajectory(
    flightProgress: Float,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    pathColor: Color = Color(0xFF7B6A44).copy(alpha = 0.42f),
    activeTrailColor: Color = Color(0xFF9E5A00),
    aircraftColor: Color = Color(0xFF1F1C14)
) {
    val pulseTransition = rememberInfiniteTransition(label = "radar_pulse")
    val radarScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSelected) 2.2f else 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSelected) 1100 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_scale"
    )
    val radarAlpha by pulseTransition.animateFloat(
        initialValue = if (isSelected) 0.5f else 0.18f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSelected) 1100 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_alpha"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val startX = 6.dp.toPx()
        val endX = w - 6.dp.toPx()
        val startY = h * 0.72f
        val endY = h * 0.72f
        val controlX = w * 0.5f
        val controlY = (h * 0.08f) - 4.dp.toPx()

        // 1. Dashed parabolic flight corridor arc
        val fullPath = Path().apply {
            moveTo(startX, startY)
            quadraticTo(controlX, controlY, endX, endY)
        }
        drawPath(
            path = fullPath,
            color = pathColor,
            style = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 8f), 0f),
                cap = StrokeCap.Round
            )
        )

        val t = flightProgress.coerceIn(0f, 1f)
        val omt = 1f - t
        val planeX = omt * omt * startX + 2f * omt * t * controlX + t * t * endX
        val planeY = omt * omt * startY + 2f * omt * t * controlY + t * t * endY

        val dx = 2f * omt * (controlX - startX) + 2f * t * (endX - controlX)
        val dy = 2f * omt * (controlY - startY) + 2f * t * (endY - controlY)
        val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

        // 2. Active luminous jet trail behind the plane
        if (t > 0.01f) {
            val trailSteps = 26
            val trailPath = Path()
            for (i in 0..trailSteps) {
                val st = t * (i.toFloat() / trailSteps.toFloat())
                val somt = 1f - st
                val px = somt * somt * startX + 2f * somt * st * controlX + st * st * endX
                val py = somt * somt * startY + 2f * somt * st * controlY + st * st * endY
                if (i == 0) trailPath.moveTo(px, py) else trailPath.lineTo(px, py)
            }
            drawPath(
                path = trailPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        activeTrailColor.copy(alpha = 0.08f),
                        activeTrailColor.copy(alpha = if (isSelected) 0.92f else 0.55f)
                    ),
                    startX = startX,
                    endX = planeX.coerceAtLeast(startX + 1f)
                ),
                style = Stroke(
                    width = if (isSelected) 2.5.dp.toPx() else 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }

        // 3. Origin & destination airport dots + animated radar ring when selected
        if (isSelected) {
            drawCircle(
                color = activeTrailColor.copy(alpha = radarAlpha),
                radius = 4.dp.toPx() * radarScale,
                center = Offset(startX, startY)
            )
            drawCircle(
                color = activeTrailColor.copy(alpha = radarAlpha),
                radius = 4.dp.toPx() * radarScale,
                center = Offset(endX, endY)
            )
        }
        drawCircle(color = activeTrailColor, radius = 2.6.dp.toPx(), center = Offset(startX, startY))
        drawCircle(color = activeTrailColor, radius = 2.6.dp.toPx(), center = Offset(endX, endY))

        // 4. Jet silhouette flying along the arc
        rotate(degrees = angleDeg, pivot = Offset(planeX, planeY)) {
            if (isSelected) {
                drawCircle(
                    color = activeTrailColor.copy(alpha = 0.28f),
                    radius = 12.dp.toPx(),
                    center = Offset(planeX, planeY)
                )
            }
            val pSize = if (isSelected) 9.5.dp.toPx() else 7.5.dp.toPx()
            val planeBody = Path().apply {
                moveTo(planeX + pSize, planeY)
                lineTo(planeX - pSize * 0.18f, planeY + pSize * 0.88f)
                lineTo(planeX - pSize * 0.30f, planeY + pSize * 0.28f)
                lineTo(planeX - pSize * 0.82f, planeY + pSize * 0.50f)
                lineTo(planeX - pSize * 0.68f, planeY)
                lineTo(planeX - pSize * 0.82f, planeY - pSize * 0.50f)
                lineTo(planeX - pSize * 0.30f, planeY - pSize * 0.28f)
                lineTo(planeX - pSize * 0.18f, planeY - pSize * 0.88f)
                close()
            }
            drawPath(path = planeBody, color = aircraftColor)
        }
    }
}

/**
 * Clean decorative boarding pass barcode drawn with Canvas (no fake scan data encoded).
 */
@Composable
private fun BoardingPassBarcodeStrip(
    seedKey: String,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    val barWeights = remember(seedKey) {
        val h = seedKey.hashCode()
        List(18) { idx ->
            val bit = ((h ushr (idx % 16)) xor (idx * 7)) and 0x3
            when (bit) {
                0 -> 1.2f
                1 -> 2.1f
                2 -> 1.6f
                else -> 2.8f
            }
        }
    }

    Canvas(modifier = modifier) {
        val total = barWeights.sum() + (barWeights.size - 1) * 1.15f
        val unit = size.width / total.coerceAtLeast(1f)
        var x = 0f
        barWeights.forEachIndexed { idx, w ->
            val barW = w * unit
            if (idx % 2 == 0 || w > 1.8f) {
                drawRect(
                    color = inkColor.copy(alpha = if (idx % 3 == 0) 0.90f else 0.72f),
                    topLeft = Offset(x, 0f),
                    size = Size(barW.coerceAtLeast(1f), size.height)
                )
            }
            x += (w + 1.15f) * unit
        }
    }
}

/**
 * Split warm parchment/golden boarding pass ticket matching the reference demo video:
 * - Main left panel with airline, IATA codes, flying plane trajectory arc & real schedule metadata
 * - Vertical dashed perforation with top & bottom semicircle cutout notches
 * - Right tear-off stub with destination IATA code, real cabin class & stops code, and barcode
 * - Selecting a ticket triggers an unfold lift + launches the airplane flying across the ticket
 *   before revealing full leg-by-leg transit details and the DistortionWave booking button.
 */
@Composable
fun FlightTicketBoardingPass(
    offer: LiveFlightOffer,
    isSelected: Boolean,
    onSelectTicket: () -> Unit,
    onBookFlight: () -> Unit,
    modifier: Modifier = Modifier,
    cabinClassLabel: String = "Economy",
    isLight: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val splitFraction = 0.72f
    val ticketShape = remember {
        VerticalTicketCutoutShape(
            cornerRadiusDp = 18.dp,
            notchRadiusDp = 9.dp,
            splitFraction = splitFraction
        )
    }

    // Immediate takeoff launch animation whenever the ticket becomes selected
    val launchProgress = remember(offer.id) { Animatable(0.18f) }
    LaunchedEffect(isSelected) {
        if (isSelected) {
            launchProgress.snapTo(0.0f)
            launchProgress.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing)
            )
        } else {
            launchProgress.animateTo(
                targetValue = 0.18f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
    }

    // Gentle looping patrol flight while ticket remains selected
    val infTransition = rememberInfiniteTransition(label = "ticket_cruise")
    val cruiseProgress by infTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ticket_cruise_progress"
    )
    val effectiveFlightProgress = if (isSelected && launchProgress.value >= 0.99f) {
        cruiseProgress
    } else {
        launchProgress.value
    }

    // Subtle lift & unfold scale when selected
    val ticketScale by animateFloatAsState(
        targetValue = if (isSelected) 1.012f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "ticket_scale"
    )
    val ticketElevation by animateDpAsState(
        targetValue = if (isSelected) 10.dp else 3.dp,
        animationSpec = tween(220),
        label = "ticket_elevation"
    )

    // Warm cream-to-gold boarding pass palette matching the Santorini demo video
    val mainBrush = if (isSelected) {
        Brush.linearGradient(
            colors = listOf(Color(0xFFFFF8E5), Color(0xFFF6E3AE), Color(0xFFECCF8A))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFFF7EED6), Color(0xFFEAD7A7))
        )
    }
    val stubBrush = if (isSelected) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFEED592), Color(0xFFE1BE6B))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE9D39D), Color(0xFFDDC17E))
        )
    }

    val inkPrimary = Color(0xFF1F1B12)
    val inkSecondary = Color(0xFF5C5035)
    val accentInk = if (isSelected) Color(0xFF9C5400) else Color(0xFF7D4B06)
    val selectedBorder = if (isSelected) Color(0xFFF5B742) else Color(0xFFBFA56B).copy(alpha = 0.55f)
    val cabinShort = remember(cabinClassLabel) {
        when {
            cabinClassLabel.contains("First", ignoreCase = true) -> "FIRST"
            cabinClassLabel.contains("Bus", ignoreCase = true) -> "BUS"
            cabinClassLabel.contains("Prem", ignoreCase = true) -> "PREM"
            else -> "ECON"
        }
    }
    val firstLegNum = offer.legs.firstOrNull()?.flightNumber?.takeIf { it.isNotBlank() }
        ?: offer.carrierCode.ifBlank { "—" }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = ticketScale
                scaleY = ticketScale
            }
            .shadow(ticketElevation, ticketShape)
            .clip(ticketShape)
            .border(
                width = if (isSelected) 1.75.dp else 0.85.dp,
                color = selectedBorder,
                shape = ticketShape
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectTicket()
            }
            .testTag("flight_ticket_boarding_pass_${offer.id}")
    ) {
        // Two-panel perforated boarding pass top card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // LEFT MAIN PANEL (72%)
            Box(
                modifier = Modifier
                    .weight(splitFraction)
                    .fillMaxHeight()
                    .background(mainBrush)
                    .padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Airline header + price badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flight,
                                contentDescription = null,
                                tint = accentInk,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = offer.airlineSummary.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp,
                                    fontSize = 10.sp
                                ),
                                color = inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected Ticket",
                                tint = accentInk,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Route Corridor: Origin | Flying Plane Arc Inside | Dest
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = offer.originIata,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 26.sp,
                                    letterSpacing = 0.4.sp,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                color = inkPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = offer.departTime,
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = inkSecondary,
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            FlyingTicketFlightTrajectory(
                                flightProgress = effectiveFlightProgress,
                                isSelected = isSelected,
                                modifier = Modifier.fillMaxSize(),
                                pathColor = inkSecondary.copy(alpha = 0.35f),
                                activeTrailColor = accentInk,
                                aircraftColor = if (isSelected) accentInk else inkPrimary
                            )
                            Text(
                                text = offer.durationLabel,
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = inkSecondary,
                                maxLines = 1,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 0.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = offer.destIata,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 26.sp,
                                    letterSpacing = 0.4.sp,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                color = inkPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = offer.arriveTime,
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = inkSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Real flight metadata row at bottom of main panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "FARE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                color = inkSecondary.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${offer.currencySymbol}${offer.priceLocal}",
                                style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Black, fontSize = 13.sp),
                                color = inkPrimary,
                                maxLines = 1
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "FLIGHT",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                color = inkSecondary.copy(alpha = 0.8f)
                            )
                            Text(
                                text = firstLegNum,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                                color = inkPrimary,
                                maxLines = 1
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "STOPS",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                color = inkSecondary.copy(alpha = 0.8f)
                            )
                            Text(
                                text = offer.stopSummary,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                                color = if (offer.isNonstop) Color(0xFF0E6F3C) else accentInk,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // VERTICAL DASHED PERFORATION LINE
            Canvas(
                modifier = Modifier
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFE7D097))
            ) {
                drawLine(
                    color = inkSecondary.copy(alpha = 0.45f),
                    start = Offset(size.width / 2f, 10.dp.toPx()),
                    end = Offset(size.width / 2f, size.height - 10.dp.toPx()),
                    strokeWidth = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f), 0f)
                )
            }

            // RIGHT TEAR-OFF STUB (28%)
            Column(
                modifier = Modifier
                    .weight(1f - splitFraction)
                    .fillMaxHeight()
                    .background(stubBrush)
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = offer.destIata,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        letterSpacing = 0.5.sp,
                        fontFamily = FontFamily.SansSerif
                    ),
                    color = inkPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "CABIN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = inkSecondary.copy(alpha = 0.85f)
                    )
                    Text(
                        text = cabinShort,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        ),
                        color = accentInk,
                        maxLines = 1
                    )
                }

                BoardingPassBarcodeStrip(
                    seedKey = "${offer.id}_${offer.originIata}_${offer.destIata}",
                    inkColor = inkPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
            }
        }

        // EXPANDED TICKET DETAILS & DISTORTION WAVE BOOK BUTTON (unfolds on selection!)
        AnimatedVisibility(
            visible = isSelected,
            enter = expandVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(animationSpec = tween(220)),
            exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(140))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A1710))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (offer.transitLayoverText != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2B2518))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConnectingAirports,
                            contentDescription = null,
                            tint = Color(0xFFF5C45E),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = offer.transitLayoverText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFFAF0D7),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                offer.legs.forEach { leg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flight,
                            contentDescription = null,
                            tint = Color(0xFFF5C45E),
                            modifier = Modifier.size(14.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${leg.fromIata} ${leg.departTime} → ${leg.toIata} ${leg.arriveTime}",
                                style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFF8E5)
                            )
                            Text(
                                text = "${leg.airline} ${leg.flightNumber} · ${leg.durationText}" +
                                    if (leg.aircraft.isNotBlank()) " · ${leg.aircraft}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBB98F),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (offer.emissionsDeltaPct != 0) {
                    Text(
                        text = if (offer.emissionsDeltaPct < 0) {
                            "${offer.emissionsDeltaPct}% emissions vs typical for this route"
                        } else {
                            "+${offer.emissionsDeltaPct}% emissions vs typical for this route"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (offer.emissionsDeltaPct < 0) Color(0xFF6EE7B7) else Color(0xFFCBB98F)
                    )
                }

                HorizontalDivider(color = Color(0xFFF5C45E).copy(alpha = 0.22f))

                DistortionWaveButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBookFlight()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("flight_ticket_book_button_${offer.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF5B742),
                        contentColor = Color(0xFF1A1710)
                    ),
                    primaryWaveColor = Color(0xFFFFE599),
                    secondaryWaveColor = Color(0xFF5B9BFF)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "BOOK TICKET · ${offer.currencySymbol}${offer.priceLocal} (${offer.tripLabel})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
