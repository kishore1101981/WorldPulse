package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin

/**
 * Real-time animated overhead flight pass-through radar strip for the in-app
 * Widgets dialog showing a jet flying across a pulsing user location beacon.
 */
@Composable
fun OverheadFlightRadarStrip(
    isActive: Boolean,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "overhead_flight_pass")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flight_x_progress"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_ring_pulse"
    )

    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(shape)
            .background(Color(0xFF060D1C))
            .border(0.75.dp, accentColor.copy(alpha = if (isActive) 0.45f else 0.18f), shape)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .padding(horizontal = 4.dp)
        ) {
            val midY = size.height * 0.54f
            val centerX = size.width * 0.5f

            // Subtle expanding radar ping around user's location
            val pingAlpha = if (isActive) (1f - pulse) * 0.45f else 0.12f
            drawCircle(
                color = accentColor.copy(alpha = pingAlpha),
                radius = 6.dp.toPx() + pulse * 18.dp.toPx(),
                center = Offset(centerX, midY),
                style = Stroke(width = 1.4.dp.toPx())
            )
            // Static range circle
            drawCircle(
                color = accentColor.copy(alpha = 0.22f),
                radius = 16.dp.toPx(),
                center = Offset(centerX, midY),
                style = Stroke(width = 1.dp.toPx())
            )

            // Dashed flight corridor path (gentle overhead arc)
            val startX = 12.dp.toPx()
            val endX = size.width - 12.dp.toPx()
            val corridorPath = Path().apply {
                moveTo(startX, midY + 4.dp.toPx())
                quadraticTo(centerX, midY - 12.dp.toPx(), endX, midY + 4.dp.toPx())
            }
            drawPath(
                path = corridorPath,
                color = Color.White.copy(alpha = 0.20f),
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
            )

            // User center beacon dot
            drawCircle(
                color = Color(0xFF38BDF8),
                radius = 3.2.dp.toPx(),
                center = Offset(centerX, midY)
            )
            drawCircle(
                color = Color.White,
                radius = 1.6.dp.toPx(),
                center = Offset(centerX, midY)
            )

            if (isActive) {
                // Quadratic Bezier position along flight arc
                val t = progress
                val oneMinusT = 1f - t
                val p0x = startX
                val p0y = midY + 4.dp.toPx()
                val p1x = centerX
                val p1y = midY - 12.dp.toPx()
                val p2x = endX
                val p2y = midY + 4.dp.toPx()

                val planeX = oneMinusT * oneMinusT * p0x + 2 * oneMinusT * t * p1x + t * t * p2x
                val planeY = oneMinusT * oneMinusT * p0y + 2 * oneMinusT * t * p1y + t * t * p2y

                // Contrail glow behind aircraft
                val trailStartT = (t - 0.24f).coerceAtLeast(0f)
                val ts1 = 1f - trailStartT
                val trailX = ts1 * ts1 * p0x + 2 * ts1 * trailStartT * p1x + trailStartT * trailStartT * p2x
                val trailY = ts1 * ts1 * p0y + 2 * ts1 * trailStartT * p1y + trailStartT * trailStartT * p2y
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.85f), Color.White),
                        start = Offset(trailX, trailY),
                        end = Offset(planeX, planeY)
                    ),
                    start = Offset(trailX, trailY),
                    end = Offset(planeX, planeY),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Overhead flash halo when jet passes closest to center
                val overheadProximity = (1f - abs(t - 0.5f) / 0.16f).coerceIn(0f, 1f)
                if (overheadProximity > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFBBF24).copy(alpha = 0.55f * overheadProximity),
                                Color.Transparent
                            ),
                            center = Offset(planeX, planeY),
                            radius = 12.dp.toPx()
                        ),
                        radius = 12.dp.toPx(),
                        center = Offset(planeX, planeY)
                    )
                }

                // Sleek heading-aligned airplane silhouette
                val slopeAngle = (t - 0.5f) * 20f
                translate(left = planeX, top = planeY) {
                    rotate(degrees = slopeAngle) {
                        val jet = Path().apply {
                            moveTo(8.dp.toPx(), 0f)
                            lineTo(2.dp.toPx(), -1.5.dp.toPx())
                            lineTo(-2.dp.toPx(), -6.5.dp.toPx())
                            lineTo(-4.dp.toPx(), -6.5.dp.toPx())
                            lineTo(-1.5.dp.toPx(), -1.5.dp.toPx())
                            lineTo(-6.dp.toPx(), -1.2.dp.toPx())
                            lineTo(-8.dp.toPx(), -3.5.dp.toPx())
                            lineTo(-9.dp.toPx(), -3.5.dp.toPx())
                            lineTo(-7.8.dp.toPx(), 0f)
                            lineTo(-9.dp.toPx(), 3.5.dp.toPx())
                            lineTo(-8.dp.toPx(), 3.5.dp.toPx())
                            lineTo(-6.dp.toPx(), 1.2.dp.toPx())
                            lineTo(-1.5.dp.toPx(), 1.5.dp.toPx())
                            lineTo(-4.dp.toPx(), 6.5.dp.toPx())
                            lineTo(-2.dp.toPx(), 6.5.dp.toPx())
                            lineTo(2.dp.toPx(), 1.5.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = jet,
                            color = if (overheadProximity > 0.35f) Color(0xFFFDE68A) else Color.White
                        )
                    }
                }
            }
        }
    }
}
