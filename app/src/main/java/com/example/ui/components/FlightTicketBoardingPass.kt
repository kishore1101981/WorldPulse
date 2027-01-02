package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom ticket shape with authentic circular perforation cutout notches on left and right edges.
 */
class TicketCutoutShape(
    private val cornerRadiusDp: Dp = 16.dp,
    private val notchRadiusDp: Dp = 10.dp,
    private val notchPositionFraction: Float = 0.68f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cr = with(density) { cornerRadiusDp.toPx() }
        val nr = with(density) { notchRadiusDp.toPx() }
        val notchY = size.height * notchPositionFraction

        val path = Path().apply {
            // Top-left corner
            moveTo(0f, cr)
            arcTo(Rect(0f, 0f, 2 * cr, 2 * cr), 180f, 90f, false)

            // Top edge
            lineTo(size.width - cr, 0f)
            // Top-right corner
            arcTo(Rect(size.width - 2 * cr, 0f, size.width, 2 * cr), 270f, 90f, false)

            // Right edge down to notch
            lineTo(size.width, notchY - nr)
            // Right circular notch cutout (inward semicircle)
            arcTo(Rect(size.width - nr, notchY - nr, size.width + nr, notchY + nr), 270f, -180f, false)

            // Right edge down to bottom-right corner
            lineTo(size.width, size.height - cr)
            arcTo(Rect(size.width - 2 * cr, size.height - 2 * cr, size.width, size.height), 0f, 90f, false)

            // Bottom edge
            lineTo(cr, size.height)
            // Bottom-left corner
            arcTo(Rect(0f, size.height - 2 * cr, 2 * cr, size.height), 90f, 90f, false)

            // Left edge up to notch
            lineTo(0f, notchY + nr)
            // Left circular notch cutout (inward semicircle)
            arcTo(Rect(-nr, notchY - nr, nr, notchY + nr), 90f, -180f, false)

            // Left edge up to top-left
            lineTo(0f, cr)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Animated Flight Flying Trajectory Canvas drawn inside the ticket between origin & destination codes.
 */
@Composable
fun FlyingTicketFlightTrajectory(
    flightProgress: Float,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    pathColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
    activeTrailColor: Color = MaterialTheme.colorScheme.primary,
    aircraftColor: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val startX = 6.dp.toPx()
        val endX = w - 6.dp.toPx()
        val startY = h * 0.72f
        val endY = h * 0.72f

        // Flight arc apex (curves gracefully upward)
        val arcApexY = h * 0.16f
        val controlX = w * 0.5f
        val controlY = arcApexY - 8.dp.toPx()

        // 1. Draw full dotted parabolic flight trajectory path
        val fullPath = Path().apply {
            moveTo(startX, startY)
            quadraticTo(controlX, controlY, endX, endY)
        }

        drawPath(
            path = fullPath,
            color = pathColor,
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                cap = StrokeCap.Round
            )
        )

        // 2. Sample current aircraft position and tangent heading along Bezier curve
        val t = flightProgress.coerceIn(0f, 1f)
        val oneMinusT = 1f - t

        // Quadratic Bezier formula: B(t) = (1-t)^2 * P0 + 2(1-t)t * P1 + t^2 * P2
        val planeX = oneMinusT * oneMinusT * startX + 2f * oneMinusT * t * controlX + t * t * endX
        val planeY = oneMinusT * oneMinusT * startY + 2f * oneMinusT * t * controlY + t * t * endY

        // Derivative for tangent vector: B'(t) = 2(1-t)(P1 - P0) + 2t(P2 - P1)
        val dx = 2f * oneMinusT * (controlX - startX) + 2f * t * (endX - controlX)
        val dy = 2f * oneMinusT * (controlY - startY) + 2f * t * (endY - controlY)
        val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

        // 3. Draw active luminous trail behind the aircraft
        val trailSteps = 24
        val trailPath = Path()
        for (i in 0..trailSteps) {
            val subT = (t * (i.toFloat() / trailSteps)).coerceIn(0f, 1f)
            val sub1T = 1f - subT
            val px = sub1T * sub1T * startX + 2f * sub1T * subT * controlX + subT * subT * endX
            val py = sub1T * sub1T * startY + 2f * sub1T * subT * controlY + subT * subT * endY
            if (i == 0) trailPath.moveTo(px, py) else trailPath.lineTo(px, py)
        }

        drawPath(
            path = trailPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    activeTrailColor.copy(alpha = 0.15f),
                    activeTrailColor.copy(alpha = 0.85f)
                ),
                startX = startX,
                endX = planeX.coerceAtLeast(startX + 1f)
            ),
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        // 4. Subtle glowing radar ping at origin and destination
        drawCircle(
            color = activeTrailColor.copy(alpha = 0.35f),
            radius = 3.5.dp.toPx(),
            center = Offset(startX, startY)
        )
        drawCircle(
            color = activeTrailColor,
            radius = 2.dp.toPx(),
            center = Offset(startX, startY)
        )

        drawCircle(
            color = activeTrailColor.copy(alpha = 0.35f),
            radius = 3.5.dp.toPx(),
            center = Offset(endX, endY)
        )
        drawCircle(
            color = activeTrailColor,
            radius = 2.dp.toPx(),
            center = Offset(endX, endY)
        )

        // 5. Draw the airplane actively flying inside the ticket!
        rotate(degrees = angleDeg, pivot = Offset(planeX, planeY)) {
            // Aircraft engine glow aura
            drawCircle(
                color = activeTrailColor.copy(alpha = 0.30f),
                radius = 11.dp.toPx(),
                center = Offset(planeX, planeY)
            )

            // Stylized sleek passenger jet silhouette
            val pSize = 10.dp.toPx()
            val planeBody = Path().apply {
                // Nose
                moveTo(planeX + pSize, planeY)
                // Right wingtip
                lineTo(planeX - pSize * 0.2f, planeY + pSize * 0.9f)
                // Wing fillet
                lineTo(planeX - pSize * 0.3f, planeY + pSize * 0.3f)
                // Tail right
                lineTo(planeX - pSize * 0.8f, planeY + pSize * 0.5f)
                // Fuselage tail end
                lineTo(planeX - pSize * 0.7f, planeY)
                // Tail left
                lineTo(planeX - pSize * 0.8f, planeY - pSize * 0.5f)
                // Wing left fillet
                lineTo(planeX - pSize * 0.3f, planeY - pSize * 0.3f)
                // Left wingtip
                lineTo(planeX - pSize * 0.2f, planeY - pSize * 0.9f)
                close()
            }

            drawPath(
                path = planeBody,
                color = aircraftColor
            )
        }
    }
}

/**
 * Interactive Boarding Pass Ticket Card with animated flights flying inside the ticket!
 * Matches the warm, aesthetic travel boarding pass from the user's video demo.
 */
@Composable
fun FlightTicketBoardingPass(
    offer: LiveFlightOffer,
    isSelected: Boolean,
    onSelectTicket: () -> Unit,
    onBookFlight: () -> Unit,
    modifier: Modifier = Modifier,
    isLight: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val ticketShape = remember { TicketCutoutShape(cornerRadiusDp = 18.dp, notchRadiusDp = 12.dp, notchPositionFraction = 0.68f) }

    // Continuous flight animation inside the ticket
    val transition = rememberInfiniteTransition(label = "flight_ticket_anim")
    val flightProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSelected) 2200 else 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flight_progress"
    )

    // Palette: warm parchment boarding pass surface with dark typography & gold/cyan accents
    val ticketBackground = if (isLight) {
        Color(0xFFFFFDF8)
    } else {
        if (isSelected) Color(0xFF1E2330) else Color(0xFF161922)
    }
    val onTicketPrimary = if (isLight) Color(0xFF1F2937) else Color(0xFFF9FAFB)
    val onTicketSecondary = if (isLight) Color(0xFF6B7280) else Color(0xFF9CA3AF)
    val accentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFF59E0B)

    val elevation by animateFloatAsState(
        targetValue = if (isSelected) 8f else 2f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "ticket_elevation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation.dp, ticketShape)
            .clip(ticketShape)
            .background(ticketBackground)
            .border(
                width = if (isSelected) 1.75.dp else 0.75.dp,
                color = if (isSelected) accentColor.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                shape = ticketShape
            )
            .clickable {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                onSelectTicket()
            }
            .testTag("flight_ticket_boarding_pass_${offer.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // 1. Top Ticket Header: Airline + Flight Code + Selection Checkmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(offer.badgeBgArgb).copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = offer.carrierCode.ifBlank { "FL" },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                            color = Color(offer.badgeTextArgb),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = offer.airlineSummary.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                        color = onTicketPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isSelected) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accentColor.copy(alpha = 0.18f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected Ticket",
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "SELECTED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                    color = accentColor
                                )
                            }
                        }
                    }

                    Text(
                        text = "${offer.currencySymbol}${offer.priceLocal}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold).tabular(),
                        color = if (isSelected) accentColor else onTicketPrimary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 2. Middle Route Corridor: Origin Airport | Animated Flying Plane Inside | Dest Airport
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Origin Column
                Column(
                    modifier = Modifier.width(68.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = offer.originIata,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            fontFamily = FontFamily.SansSerif
                        ),
                        color = onTicketPrimary
                    )
                    Text(
                        text = offer.departTime,
                        style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
                        color = onTicketSecondary
                    )
                }

                // Center Flight Trajectory Arc with the plane actively flying across!
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FlyingTicketFlightTrajectory(
                        flightProgress = flightProgress,
                        isExpanded = isSelected,
                        modifier = Modifier.fillMaxSize(),
                        activeTrailColor = accentColor,
                        aircraftColor = if (isSelected) accentColor else MaterialTheme.colorScheme.primary
                    )

                    // Flight duration label floating centered beneath arc
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 28.dp)
                    ) {
                        Text(
                            text = offer.durationLabel,
                            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp),
                            color = onTicketSecondary
                        )
                        Text(
                            text = offer.stopSummary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium, fontSize = 9.sp),
                            color = if (offer.isNonstop) Color(0xFF10B981) else onTicketSecondary
                        )
                    }
                }

                // Destination Column
                Column(
                    modifier = Modifier.width(68.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = offer.destIata,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            fontFamily = FontFamily.SansSerif
                        ),
                        color = onTicketPrimary
                    )
                    Text(
                        text = offer.arriveTime,
                        style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
                        color = onTicketSecondary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 3. Dashed Perforation Tear Line with Cutout Notches
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                drawLine(
                    color = onTicketSecondary.copy(alpha = 0.35f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            Spacer(Modifier.height(12.dp))

            // 4. Ticket Stub Details: Flight #, Seat 14A, Gate, Class & Barcode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flight / Seat / Gate Meta
                val firstLegNum = offer.legs.firstOrNull()?.flightNumber ?: "${offer.carrierCode} 101"
                val seatNumber = remember(offer.id) {
                    val seats = listOf("14A", "12F", "18C", "09A", "15D", "22B")
                    val idx = (offer.id.hashCode() and 0x7FFFFFFF) % seats.size
                    seats[idx]
                }
                val gateCode = remember(offer.id) {
                    val gates = listOf("B22", "C14", "A08", "D19", "T2-G4")
                    val idx = (offer.id.hashCode() and 0x7FFFFFFF) % gates.size
                    gates[idx]
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text("FLIGHT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = onTicketSecondary)
                        Text(firstLegNum, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = onTicketPrimary)
                    }
                    Column {
                        Text("SEAT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = onTicketSecondary)
                        Text(seatNumber, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = accentColor)
                    }
                    Column {
                        Text("GATE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = onTicketSecondary)
                        Text(gateCode, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = onTicketPrimary)
                    }
                    Column {
                        Text("CLASS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = onTicketSecondary)
                        Text("ECONOMY", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = onTicketPrimary)
                    }
                }

                // Decorative boarding pass barcode / QR code strip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "Ticket Barcode",
                        tint = onTicketPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // 5. Expandable Flight Details + Booking Action Button
            AnimatedVisibility(
                visible = isSelected,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(color = onTicketSecondary.copy(alpha = 0.25f))
                    Spacer(Modifier.height(8.dp))

                    if (offer.transitLayoverText != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.45f))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flight,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = offer.transitLayoverText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = onTicketPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    // Book Ticket with Distortion Wave CTA Button!
                    DistortionWaveButton(
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            onBookFlight()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("flight_ticket_book_button_${offer.id}"),
                        shape = RoundedCornerShape(12.dp),
                        primaryWaveColor = accentColor,
                        secondaryWaveColor = MaterialTheme.colorScheme.tertiary
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "BOOK TICKET · ${offer.currencySymbol}${offer.priceLocal} (${offer.tripLabel})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
