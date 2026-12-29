package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class UpgradeFlightPhase(
    val shortTitle: String,
    val detailCaption: String
) {
    TAKEOFF("TAKEOFF 0–30%", "Spooling telemetry & climb out"),
    LANDING("CRUISE & APPROACH 30–65%", "Streaming packets & final alignment"),
    GATE("GATE 65–100%", "Taxiing to terminal gate & verification"),
    LANDED("LANDED · 100%", "Verified at gate & ready to install")
}

/**
 * Computes the active flight phase directly from 0f..1f download/preview progress.
 */
fun resolveUpgradeFlightPhase(progress: Float): UpgradeFlightPhase {
    val p = progress.coerceIn(0f, 1f)
    return when {
        p >= 0.995f -> UpgradeFlightPhase.LANDED
        p < 0.30f -> UpgradeFlightPhase.TAKEOFF
        p < 0.65f -> UpgradeFlightPhase.LANDING
        else -> UpgradeFlightPhase.GATE
    }
}

private data class TelemetryStreamParticle(
    val angleOffsetRad: Float,
    val phaseOffset: Float,
    val speedScale: Float,
    val spiralTwist: Float,
    val dotRadiusDp: Float,
    val useSecondaryColor: Boolean
)

/**
 * Pure Jetpack Compose multi-layer animated backdrop for the Automatic Update screen
 * (with zero background video):
 * 1. Precision orbital telemetry rings, degree tick marks & rotating radar sweep beam
 * 2. Expanding concentric sonar/pulse ripple shockwaves scaled by 0%–100% progress
 * 3. Inward glowing data stream particles converging into the center ring during 0%–99%
 * 4. Multi-harmonic dual-tone aurora sine ribbons flowing across the lower canvas
 * 5. Great-circle flight trajectory arc with runway waypoints & progress-locked jet beacon
 * 6. 100% completion starburst & celebration halo bloom
 */
@Composable
fun UpgradeEffectsBackdropLayer(
    progress: Float,
    isActivelyAnimating: Boolean,
    isPaused: Boolean,
    visuals: ThemeUpdateVisuals,
    isLightBackground: Boolean,
    modifier: Modifier = Modifier
) {
    val p = progress.coerceIn(0f, 1f)
    val streamParticles = remember {
        val rng = Random(2026_1229)
        List(28) { idx ->
            TelemetryStreamParticle(
                angleOffsetRad = (idx.toFloat() / 28f) * (2f * PI.toFloat()) + rng.nextFloat() * 0.25f,
                phaseOffset = rng.nextFloat(),
                speedScale = 0.65f + rng.nextFloat() * 0.85f,
                spiralTwist = (rng.nextFloat() - 0.5f) * 0.55f,
                dotRadiusDp = 1.6f + rng.nextFloat() * 2.1f,
                useSecondaryColor = idx % 3 == 0
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "upgrade_effects_backdrop")
    val radarPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActivelyAnimating && !isPaused) 4_200 else 9_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep_phase"
    )
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActivelyAnimating && !isPaused) 2_600 else 5_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_pulse_phase"
    )
    val ribbonPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActivelyAnimating && !isPaused) 3_400 else 6_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_ribbon_phase"
    )

    val motionBoost = if (isActivelyAnimating && !isPaused) 1.0f else 0.52f
    val alphaTone = if (isLightBackground) 0.72f else 1.0f
    val primaryColor = visuals.waveColor
    val secondaryColor = visuals.waveSecondaryColor

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("upgrade_effects_backdrop_layer")
    ) {
        val w = size.width
        val h = size.height
        val ringCenter = Offset(w * 0.5f, h * 0.42f)
        val baseOrbitR = size.minDimension * 0.34f

        // 1. Subtle central aurora glow breathing with progress (0% -> 100%)
        val coreGlowRadius = baseOrbitR * (1.35f + p * 0.45f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = (0.14f + p * 0.14f) * motionBoost * alphaTone),
                    secondaryColor.copy(alpha = (0.06f + p * 0.06f) * motionBoost * alphaTone),
                    Color.Transparent
                ),
                center = ringCenter,
                radius = coreGlowRadius
            ),
            radius = coreGlowRadius,
            center = ringCenter
        )

        // 2. Expanding concentric sonar/pulse ripple shockwaves
        val rippleCount = 3
        for (i in 0 until rippleCount) {
            val waveT = (pulsePhase + i.toFloat() / rippleCount.toFloat()) % 1f
            val r = baseOrbitR * (0.72f + waveT * (1.15f + p * 0.35f))
            val waveAlpha = (1f - waveT) * (0.24f + p * 0.18f) * motionBoost * alphaTone
            drawCircle(
                color = (if (i % 2 == 0) primaryColor else secondaryColor).copy(alpha = waveAlpha),
                radius = r,
                center = ringCenter,
                style = Stroke(width = (1.8f - waveT * 1.1f).dp.toPx())
            )
        }

        // 3. Precision dashed orbital rings + degree ticks + radar sweep cone
        val outerRingR = baseOrbitR * 1.18f
        val innerRingR = baseOrbitR * 0.94f
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()), radarPhase * 60f)
        drawCircle(
            color = primaryColor.copy(alpha = 0.22f * motionBoost * alphaTone),
            radius = outerRingR,
            center = ringCenter,
            style = Stroke(width = 1.dp.toPx(), pathEffect = dashEffect)
        )
        drawCircle(
            color = secondaryColor.copy(alpha = 0.16f * motionBoost * alphaTone),
            radius = innerRingR,
            center = ringCenter,
            style = Stroke(width = 0.8.dp.toPx())
        )

        // 24 orbital compass ticks rotating gently
        val tickBaseDeg = radarPhase * 360f * 0.25f
        for (t in 0 until 24) {
            val deg = tickBaseDeg + t * 15f
            val rad = Math.toRadians(deg.toDouble())
            val isCardinal = t % 6 == 0
            val rIn = outerRingR + 3.dp.toPx()
            val rOut = outerRingR + (if (isCardinal) 10.dp else 5.dp).toPx()
            drawLine(
                color = (if (isCardinal) secondaryColor else primaryColor).copy(
                    alpha = (if (isCardinal) 0.45f else 0.20f) * motionBoost * alphaTone
                ),
                start = Offset(ringCenter.x + (cos(rad) * rIn).toFloat(), ringCenter.y + (sin(rad) * rIn).toFloat()),
                end = Offset(ringCenter.x + (cos(rad) * rOut).toFloat(), ringCenter.y + (sin(rad) * rOut).toFloat()),
                strokeWidth = (if (isCardinal) 1.5.dp else 0.9.dp).toPx(),
                cap = StrokeCap.Round
            )
        }

        // Translucent rotating radar sweep sector during active progress or preview
        val sweepStartDeg = -90f + radarPhase * 360f
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    primaryColor.copy(alpha = 0.04f * motionBoost * alphaTone),
                    primaryColor.copy(alpha = 0.18f * motionBoost * alphaTone),
                    secondaryColor.copy(alpha = 0.24f * motionBoost * alphaTone)
                ),
                center = ringCenter
            ),
            startAngle = sweepStartDeg,
            sweepAngle = 68f,
            useCenter = true,
            topLeft = Offset(ringCenter.x - outerRingR, ringCenter.y - outerRingR),
            size = Size(outerRingR * 2f, outerRingR * 2f)
        )

        // 4. Inward high-speed telemetry data stream converging into the progress ring (0% -> 99%)
        if (isActivelyAnimating && p < 0.995f) {
            val streamIntensity = (0.35f + p * 0.65f) * motionBoost * alphaTone
            val maxSpawnR = size.maxDimension * 0.62f
            val minTargetR = baseOrbitR * 0.78f

            streamParticles.forEach { sp ->
                val travel = (sp.phaseOffset + pulsePhase * sp.speedScale * 1.4f) % 1f
                // Travel inward from outer radius toward ring perimeter
                val currentR = maxSpawnR - travel * (maxSpawnR - minTargetR)
                val prevR = (currentR + 16.dp.toPx()).coerceAtMost(maxSpawnR)
                val angle = sp.angleOffsetRad + travel * sp.spiralTwist + radarPhase * 0.8f
                val prevAngle = sp.angleOffsetRad + (travel - 0.04f).coerceAtLeast(0f) * sp.spiralTwist + radarPhase * 0.8f

                val head = Offset(
                    ringCenter.x + cos(angle) * currentR,
                    ringCenter.y + sin(angle) * currentR
                )
                val tail = Offset(
                    ringCenter.x + cos(prevAngle) * prevR,
                    ringCenter.y + sin(prevAngle) * prevR
                )

                val envelope = sin(travel * PI).toFloat().coerceIn(0f, 1f)
                val color = (if (sp.useSecondaryColor) secondaryColor else primaryColor)
                    .copy(alpha = envelope * 0.78f * streamIntensity)

                drawLine(
                    color = color,
                    start = tail,
                    end = head,
                    strokeWidth = (sp.dotRadiusDp * 0.7f).dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = color.copy(alpha = (color.alpha * 1.15f).coerceAtMost(0.95f)),
                    radius = sp.dotRadiusDp.dp.toPx(),
                    center = head
                )
            }
        }

        // 5. Great-circle flight trajectory arc with runway waypoints & progress-locked jet beacon
        drawFlightTrajectoryArc(
            progress = p,
            w = w,
            h = h,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            alphaScale = motionBoost * alphaTone
        )

        // 6. Multi-harmonic live aurora / telemetry wave ribbons across lower-mid stage
        drawTelemetryWaveRibbons(
            progress = p,
            phase = ribbonPhase,
            w = w,
            h = h,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            alphaScale = motionBoost * alphaTone
        )

        // 7. 100% completion celebration burst & halo bloom
        if (p >= 0.995f) {
            val burstRadius = baseOrbitR * (1.28f + 0.14f * sin(ribbonPhase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryColor.copy(alpha = 0.24f * alphaTone),
                        primaryColor.copy(alpha = 0.10f * alphaTone),
                        Color.Transparent
                    ),
                    center = ringCenter,
                    radius = burstRadius
                ),
                radius = burstRadius,
                center = ringCenter
            )
            for (ray in 0 until 16) {
                val rayRad = Math.toRadians((ray * 22.5 + radarPhase * 45.0))
                val inner = baseOrbitR * 0.96f
                val outer = baseOrbitR * (1.16f + if (ray % 2 == 0) 0.14f else 0.05f)
                drawLine(
                    color = (if (ray % 2 == 0) secondaryColor else primaryColor).copy(alpha = 0.55f * alphaTone),
                    start = Offset(
                        ringCenter.x + (cos(rayRad) * inner).toFloat(),
                        ringCenter.y + (sin(rayRad) * inner).toFloat()
                    ),
                    end = Offset(
                        ringCenter.x + (cos(rayRad) * outer).toFloat(),
                        ringCenter.y + (sin(rayRad) * outer).toFloat()
                    ),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawFlightTrajectoryArc(
    progress: Float,
    w: Float,
    h: Float,
    primaryColor: Color,
    secondaryColor: Color,
    alphaScale: Float
) {
    val startPt = Offset(w * 0.08f, h * 0.24f)
    val ctrlPt = Offset(w * 0.50f, h * 0.11f)
    val endPt = Offset(w * 0.92f, h * 0.24f)

    // Muted planned corridor path
    val fullArc = Path().apply {
        moveTo(startPt.x, startPt.y)
        quadraticTo(ctrlPt.x, ctrlPt.y, endPt.x, endPt.y)
    }
    drawPath(
        path = fullArc,
        color = primaryColor.copy(alpha = 0.18f * alphaScale),
        style = Stroke(
            width = 1.4.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()), 0f)
        )
    )

    // Active completed arc portion up to progress (0f..1f)
    if (progress > 0.005f) {
        val activeArc = Path()
        val steps = 40
        for (i in 0..steps) {
            val t = (i.toFloat() / steps.toFloat()) * progress
            val pt = quadraticBezierPoint(startPt, ctrlPt, endPt, t)
            if (i == 0) activeArc.moveTo(pt.x, pt.y) else activeArc.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = activeArc,
            brush = Brush.horizontalGradient(listOf(primaryColor, secondaryColor)),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Milestone beacons at 0%, 30%, 65%, 100%
    listOf(0f, 0.30f, 0.65f, 1.0f).forEach { wp ->
        val pt = quadraticBezierPoint(startPt, ctrlPt, endPt, wp)
        val reached = progress >= wp
        drawCircle(
            color = (if (reached) secondaryColor else primaryColor).copy(
                alpha = (if (reached) 0.85f else 0.28f) * alphaScale
            ),
            radius = (if (reached) 3.4f else 2.2f).dp.toPx(),
            center = pt
        )
    }

    // Glowing aircraft chevron gliding strictly along the trajectory at `progress`
    val jetPos = quadraticBezierPoint(startPt, ctrlPt, endPt, progress)
    val aheadPos = quadraticBezierPoint(startPt, ctrlPt, endPt, (progress + 0.02f).coerceAtMost(1f))
    val behindPos = quadraticBezierPoint(startPt, ctrlPt, endPt, (progress - 0.02f).coerceAtLeast(0f))
    val headingDeg = Math.toDegrees(
        kotlin.math.atan2((aheadPos.y - behindPos.y).toDouble(), (aheadPos.x - behindPos.x).toDouble())
    ).toFloat()

    drawCircle(
        color = secondaryColor.copy(alpha = 0.26f * alphaScale),
        radius = 10.dp.toPx(),
        center = jetPos
    )
    rotate(degrees = headingDeg, pivot = jetPos) {
        val sz = 6.5.dp.toPx()
        val jetPath = Path().apply {
            moveTo(jetPos.x + sz * 1.1f, jetPos.y)
            lineTo(jetPos.x - sz * 0.8f, jetPos.y - sz * 0.72f)
            lineTo(jetPos.x - sz * 0.35f, jetPos.y)
            lineTo(jetPos.x - sz * 0.8f, jetPos.y + sz * 0.72f)
            close()
        }
        drawPath(jetPath, color = secondaryColor.copy(alpha = 0.95f * alphaScale))
    }
}

private fun DrawScope.drawTelemetryWaveRibbons(
    progress: Float,
    phase: Float,
    w: Float,
    h: Float,
    primaryColor: Color,
    secondaryColor: Color,
    alphaScale: Float
) {
    val baseY = h * 0.69f
    val dynamicAmp = (10.dp.toPx() + 14.dp.toPx() * sin(progress * PI).toFloat())
    val steps = 72

    // Primary luminous ribbon
    val path1 = Path()
    val path2 = Path()
    for (i in 0..steps) {
        val t = i.toFloat() / steps.toFloat()
        val x = t * w
        val env = sin(t * PI).toFloat()
        val y1 = baseY + sin(t * 5.0 * PI + phase).toFloat() * dynamicAmp * env
        val y2 = baseY + 6.dp.toPx() + cos(t * 3.8 * PI - phase * 1.3).toFloat() * (dynamicAmp * 0.75f) * env
        if (i == 0) {
            path1.moveTo(x, y1)
            path2.moveTo(x, y2)
        } else {
            path1.lineTo(x, y1)
            path2.lineTo(x, y2)
        }
    }

    drawPath(
        path = path1,
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                primaryColor.copy(alpha = 0.34f * alphaScale),
                secondaryColor.copy(alpha = 0.38f * alphaScale),
                Color.Transparent
            )
        ),
        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
    )
    drawPath(
        path = path2,
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                secondaryColor.copy(alpha = 0.24f * alphaScale),
                primaryColor.copy(alpha = 0.28f * alphaScale),
                Color.Transparent
            )
        ),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun quadraticBezierPoint(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(
        x = u * u * p0.x + 2f * u * t * p1.x + t * t * p2.x,
        y = u * u * p0.y + 2f * u * t * p1.y + t * t * p2.y
    )
}
