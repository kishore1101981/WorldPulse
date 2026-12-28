package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

enum class UpgradeFlightPhase(
    val shortTitle: String,
    val detailCaption: String
) {
    TAKEOFF("TAKEOFF 0–50%", "Full-thrust takeoff roll, Vr rotation & twilight climb"),
    LANDING("LANDING 50–100%", "Final approach flare, runway touchdown & reverse thrust"),
    LANDED("LANDED · 100%", "Widebody airliner docked cleanly at arrival gate")
}

/**
 * Computes the active flight phase directly from upgrade progress (0f..1f).
 */
fun resolveUpgradeFlightPhase(progress: Float): UpgradeFlightPhase {
    val p = progress.coerceIn(0f, 1f)
    return when {
        p >= 0.995f -> UpgradeFlightPhase.LANDED
        p < 0.50f -> UpgradeFlightPhase.TAKEOFF
        else -> UpgradeFlightPhase.LANDING
    }
}

/**
 * 4K-upscaled hardware-accelerated Airliner Takeoff-to-Landing cinema stage.
 *
 * - 0% – 50%: Photorealistic runway twilight layer with animated widebody airliner accelerating down
 *   the runway, rotating nose-up at Vr, retracting landing gear, and climbing into clouds.
 * - 50% – 100%: Seamless cloud-veil crossfade into 3° ILS glideslope descent, gear extension,
 *   nose spotlight cone, PAPI lights, tire touchdown smoke puffs, reverse-thrust plumes, and smooth gate stop.
 * - 100%: Silky arrival halo & spring-animated completion seal.
 */
@Composable
fun UpgradeFlightCinemaStage(
    progress: Float,
    isActivePlayback: Boolean,
    isPreviewMode: Boolean,
    isPreviewPaused: Boolean,
    accentColor: Color,
    onTogglePreview: (() -> Unit)? = null,
    onRestartPreview: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val smoothProgressAnim = remember { Animatable(clampedProgress) }
    LaunchedEffect(clampedProgress) {
        if (abs(smoothProgressAnim.value - clampedProgress) > 0.35f) {
            smoothProgressAnim.snapTo(clampedProgress)
        } else {
            smoothProgressAnim.animateTo(
                targetValue = clampedProgress,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        }
    }
    val p = smoothProgressAnim.value
    val phase = resolveUpgradeFlightPhase(p)

    // Continuous 60/120 FPS ambient flight physics clock (clouds, runway lights, beacon strobes, mist)
    var clockSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isActivePlayback, isPreviewPaused) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                val rate = when {
                    isActivePlayback && !isPreviewPaused -> 1.35f
                    isPreviewPaused -> 0.15f
                    else -> 0.45f
                }
                clockSec += dt * rate
            }
        }
    }

    // Smooth completion badge pop when landing completes at 100%
    val completionReveal = remember { Animatable(if (p >= 0.995f) 1f else 0f) }
    LaunchedEffect(p >= 0.995f) {
        completionReveal.animateTo(
            targetValue = if (p >= 0.995f) 1f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    // Crossfade blend from Takeoff hero (0..0.50) to Landing hero (0.50..1.00)
    val landingBlend = ((p - 0.44f) / 0.12f).coerceIn(0f, 1f)
    val takeoffBlend = 1f - landingBlend
    // Cloud veil burst around the 50% phase switch
    val cloudTransitVeil = (1f - abs((p - 0.50f) / 0.11f).coerceIn(0f, 1f)).pow(1.4f)

    // Live aviation telemetry computed purely from progress
    val n1Percent = remember(p) {
        when {
            p < 0.08f -> (34f + (p / 0.08f) * 58f)
            p < 0.50f -> (92f + sin(((p - 0.08f) / 0.42f) * PI).toFloat() * 6f)
            p < 0.84f -> (58f - ((p - 0.50f) / 0.34f) * 18f)
            p < 0.94f -> (40f + sin(((p - 0.84f) / 0.10f) * PI).toFloat() * 46f) // Reverse thrust spike!
            else -> (42f - ((p - 0.94f) / 0.06f) * 19f).coerceAtLeast(22f)
        }.roundToInt()
    }
    val iasKnots = remember(p) {
        when {
            p < 0.34f -> (25f + (p / 0.34f).pow(1.2f) * 145f) // Roll to Vr/V2 (170 kt)
            p < 0.50f -> (170f + ((p - 0.34f) / 0.16f) * 115f) // Climb acceleration -> 285 kt
            p < 0.84f -> (285f - ((p - 0.50f) / 0.34f) * 147f) // Final approach -> 138 kt
            else -> (138f * (1f - ((p - 0.84f) / 0.16f).pow(0.85f))).coerceAtLeast(0f)
        }.roundToInt()
    }
    val altitudeFeet = remember(p) {
        when {
            p < 0.25f -> 0
            p < 0.50f -> (((p - 0.25f) / 0.25f).pow(1.35f) * 18_500f).roundToInt()
            p < 0.84f -> ((1f - ((p - 0.50f) / 0.34f)).pow(1.25f) * 18_500f).roundToInt()
            else -> 0
        }
    }

    // Dynamic 4K-feel GPU camera rig: subtle climb pitch (0..50%) & landing flare dolly (50..100%)
    val cameraScale = remember(p, clockSec) {
        val baseZoom = if (p < 0.50f) {
            1.06f + (p / 0.50f) * 0.13f
        } else {
            1.18f - ((p - 0.50f) / 0.50f) * 0.11f
        }
        val subtleBreath = sin(clockSec * 0.9f) * 0.008f
        val touchdownShake = if (p in 0.835f..0.885f && isActivePlayback) {
            sin(clockSec * 42f) * 0.009f
        } else 0f
        baseZoom + subtleBreath + touchdownShake
    }
    val cameraTranslationX = remember(p, clockSec) {
        val sweep = if (p < 0.50f) (0.5f - p) * 26f else (p - 0.75f) * 22f
        sweep + cos(clockSec * 0.65f) * 6f
    }
    val cameraTranslationY = remember(p, clockSec) {
        val climbLift = if (p < 0.50f) -(p / 0.50f) * 14f else ((p - 0.50f) / 0.50f) * 10f
        val touchdownDip = if (p in 0.835f..0.89f && isActivePlayback) abs(sin(clockSec * 36f)) * 4f else 0f
        climbLift + touchdownDip
    }
    val cameraRotation = remember(p, clockSec) {
        val bank = if (p < 0.50f) {
            -1.4f * sin((p / 0.50f) * PI.toFloat())
        } else {
            1.2f * sin(((p - 0.50f) / 0.50f) * PI.toFloat())
        }
        bank + sin(clockSec * 0.5f) * 0.35f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("upgrade_flight_cinema_stage"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF070B14),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = lerp(accentColor, Color(0xFF38BDF8), 0.45f).copy(alpha = 0.55f)
            ),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(22.dp))
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                // Layer 1A: 4K Runway Twilight Takeoff cinema artwork (0% -> 50%)
                if (takeoffBlend > 0.005f) {
                    Image(
                        painter = painterResource(id = R.drawable.airliner_runway_takeoff_4k_1798446453325),
                        contentDescription = "Widebody airliner twilight runway takeoff scene",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(takeoffBlend)
                            .graphicsLayer {
                                scaleX = cameraScale
                                scaleY = cameraScale
                                translationX = cameraTranslationX
                                translationY = cameraTranslationY
                                rotationZ = cameraRotation
                            }
                    )
                }

                // Layer 1B: 4K Runway Twilight Landing cinema artwork (50% -> 100%)
                if (landingBlend > 0.005f) {
                    Image(
                        painter = painterResource(id = R.drawable.airliner_runway_landing_4k_1798446452367),
                        contentDescription = "Widebody airliner runway flare arrival scene",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(landingBlend)
                            .graphicsLayer {
                                scaleX = cameraScale
                                scaleY = cameraScale
                                translationX = -cameraTranslationX * 0.7f
                                translationY = cameraTranslationY * 0.6f
                                rotationZ = -cameraRotation * 0.6f
                            }
                    )
                }

                // Layer 2: 60/120 FPS volumetric sky, runway approach strobes, PAPI, tire smoke, contrails & 4K color grading
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle cinema color-grade vignette & horizon contrast enhancement
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF040812).copy(alpha = 0.56f),
                                Color.Transparent,
                                Color.Transparent,
                                Color(0xFF040812).copy(alpha = 0.78f)
                            )
                        )
                    )

                    // Volumetric atmospheric clouds drifting across sky
                    val cloudCount = 6
                    for (i in 0 until cloudCount) {
                        val speed = 0.045f + (i % 3) * 0.025f
                        val cx = (((i * 0.23f - clockSec * speed) % 1.4f + 1.4f) % 1.4f - 0.2f) * w
                        val cy = h * (0.16f + (i % 4) * 0.09f)
                        val rx = w * (0.20f + (i % 2) * 0.08f)
                        val ry = h * 0.08f
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.09f + cloudTransitVeil * 0.42f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = rx
                            ),
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f)
                        )
                    }

                    // Mid-flight 50% cloud transit pass (silky transition between takeoff & landing)
                    if (cloudTransitVeil > 0.02f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFBAE6FD).copy(alpha = cloudTransitVeil * 0.25f),
                                    Color.White.copy(alpha = cloudTransitVeil * 0.52f),
                                    Color(0xFF38BDF8).copy(alpha = cloudTransitVeil * 0.22f)
                                )
                            )
                        )
                    }

                    // Solid Asphalt Runway Strip visible at all times (Takeoff & Landing)
                    val horizonY = h * 0.56f
                    val runwayPath = Path().apply {
                        moveTo(w * 0.32f, horizonY)
                        lineTo(w * 0.68f, horizonY)
                        lineTo(w * 0.94f, h)
                        lineTo(w * 0.06f, h)
                        close()
                    }
                    drawPath(
                        path = runwayPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF0B132B), Color(0xFF1E293B), Color(0xFF070C18)),
                            startY = horizonY,
                            endY = h
                        )
                    )

                    // 3D Runway perspective centerline & edge lights chasing under aircraft
                    val runwayFlowSpeed = if (p < 0.50f) {
                        0.4f + (p / 0.50f) * 2.1f
                    } else {
                        (2.2f * (1f - ((p - 0.50f) / 0.50f).pow(0.85f))).coerceAtLeast(0.08f)
                    }
                    val lightRows = 10
                    for (r in 0 until lightRows) {
                        val rawZ = ((r.toFloat() / lightRows) + clockSec * runwayFlowSpeed) % 1f
                        val depth = rawZ.pow(2.15f)
                        val yPos = horizonY + depth * (h - horizonY)
                        val spread = w * (0.04f + depth * 0.42f)
                        val lightRadius = (1.5.dp.toPx() + depth * 3.2.dp.toPx())
                        val alphaFade = (depth * 1.3f).coerceIn(0f, 0.9f)

                        // Centerline white/amber strobes
                        drawCircle(
                            color = Color(0xFFFDE68A).copy(alpha = alphaFade * 0.85f),
                            radius = lightRadius * 0.85f,
                            center = Offset(w * 0.5f, yPos)
                        )
                        // Left & Right runway edge beacons
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = alphaFade * 0.65f),
                            radius = lightRadius,
                            center = Offset(w * 0.5f - spread, yPos)
                        )
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = alphaFade * 0.65f),
                            radius = lightRadius,
                            center = Offset(w * 0.5f + spread, yPos)
                        )
                    }

                    // Phase-specific realistic animated airliner flight trajectory & effects
                    val strobeFlash = if ((clockSec * 1.8f) % 1f < 0.14f) 1f else 0.18f

                    if (p < 0.50f) {
                        // Takeoff 0–50%: runway roll -> Vr nose-up rotation -> gear retraction -> twilight climb
                        val rollT = (p / 0.22f).coerceIn(0f, 1f)
                        val climbT = ((p - 0.22f) / 0.28f).coerceIn(0f, 1f)
                        val planeX = w * (0.18f + (rollT.pow(1.45f) * 0.22f) + climbT * 0.36f)
                        val planeY = h * (0.69f - climbT.pow(1.3f) * 0.44f)
                        val pitchDeg = when {
                            p < 0.18f -> 0f
                            p < 0.30f -> -16f * ((p - 0.18f) / 0.12f)
                            else -> -16f - sin(climbT * PI).toFloat() * 3f
                        }
                        val gearDeployed = if (p < 0.31f) 1f else (1f - ((p - 0.31f) / 0.10f).coerceIn(0f, 1f))
                        val groundProximity = (1f - climbT * 2.2f).coerceIn(0f, 1f)

                        // Ground shadow beneath airliner during roll & liftoff
                        if (groundProximity > 0.02f) {
                            drawOval(
                                color = Color.Black.copy(alpha = 0.38f * groundProximity),
                                topLeft = Offset(planeX - 42.dp.toPx(), h * 0.74f - 5.dp.toPx()),
                                size = Size(84.dp.toPx(), 10.dp.toPx())
                            )
                        }

                        // Engine exhaust shimmer behind nacelle
                        val exhaustLen = (14.dp.toPx() + (p / 0.50f) * 26.dp.toPx())
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFFBAE6FD).copy(alpha = 0.32f),
                                    Color(0xFFFDE68A).copy(alpha = 0.55f)
                                )
                            ),
                            start = Offset(planeX - 18.dp.toPx() - exhaustLen, planeY + 6.dp.toPx()),
                            end = Offset(planeX - 6.dp.toPx(), planeY + 4.dp.toPx()),
                            strokeWidth = 4.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            blendMode = BlendMode.Plus
                        )

                        // Climbing twilight contrail after liftoff
                        if (p > 0.22f) {
                            val trailAlpha = climbT.coerceIn(0f, 1f) * 0.45f
                            val contrailPath = Path().apply {
                                moveTo(planeX - 24.dp.toPx(), planeY + 6.dp.toPx())
                                quadraticTo(
                                    planeX - w * 0.20f,
                                    planeY + h * 0.16f,
                                    0f,
                                    h * 0.78f
                                )
                            }
                            drawPath(
                                path = contrailPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFDE68A).copy(alpha = trailAlpha),
                                        Color(0xFFBAE6FD).copy(alpha = trailAlpha * 0.45f),
                                        Color.Transparent
                                    ),
                                    start = Offset(planeX, planeY),
                                    end = Offset(0f, h * 0.78f)
                                ),
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        drawAnimatedWidebodyJet(
                            center = Offset(planeX, planeY),
                            scale = 0.92f + (1f - climbT) * 0.12f,
                            pitchDeg = pitchDeg,
                            gearExtension = gearDeployed,
                            thrustGlow = (0.55f + (p / 0.50f) * 0.45f).coerceIn(0f, 1f),
                            strobeFlash = strobeFlash,
                            reverseDeployed = false
                        )
                    } else {
                        // Landing 50–100%: 3° ILS glideslope descent -> gear down -> flare -> touchdown -> reverse thrust -> gate roll-out
                        val landT = ((p - 0.50f) / 0.50f).coerceIn(0f, 1f)
                        val approachT = ((p - 0.50f) / 0.34f).coerceIn(0f, 1f)
                        val rolloutT = ((p - 0.84f) / 0.16f).coerceIn(0f, 1f)

                        val planeX = w * (0.22f + approachT * 0.34f + rolloutT.pow(0.75f) * 0.28f)
                        val planeY = h * (0.40f + approachT.pow(0.85f) * 0.29f)
                        val pitchDeg = when {
                            p < 0.77f -> 6.5f // Nose slightly low / level on stabilized glideslope
                            p < 0.85f -> 6.5f - ((p - 0.77f) / 0.08f) * 12.5f // Nose-up flare
                            p < 0.91f -> -6f * (1f - (p - 0.85f) / 0.06f) // Nose gear lowers onto runway
                            else -> 0f
                        }
                        val gearDeployed = ((p - 0.52f) / 0.09f).coerceIn(0f, 1f)

                        // Glowing PAPI precision lights on runway left edge
                        val papiY = h * 0.77f
                        for (idx in 0 until 4) {
                            val px = w * (0.08f + idx * 0.038f)
                            val isRed = idx < 2
                            val papiColor = if (isRed) Color(0xFFFB7185) else Color(0xFFFEF08A)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.95f * landingBlend),
                                        papiColor.copy(alpha = 0.65f * landingBlend),
                                        Color.Transparent
                                    ),
                                    center = Offset(px, papiY),
                                    radius = 16.dp.toPx()
                                ),
                                radius = 16.dp.toPx(),
                                center = Offset(px, papiY),
                                blendMode = BlendMode.Plus
                            )
                        }

                        // Ground shadow strengthening into touchdown
                        val groundProximity = ((p - 0.68f) / 0.16f).coerceIn(0f, 1f)
                        if (groundProximity > 0.02f) {
                            drawOval(
                                color = Color.Black.copy(alpha = 0.42f * groundProximity),
                                topLeft = Offset(planeX - 46.dp.toPx(), h * 0.74f - 5.dp.toPx()),
                                size = Size(92.dp.toPx(), 10.dp.toPx())
                            )
                        }

                        // Nose gear landing spotlight cone sweeping onto tarmac ahead of nose
                        val beamAlpha = (0.32f * landingBlend * (1f - (landT - 0.90f).coerceAtLeast(0f) * 8f)).coerceIn(0f, 0.36f)
                        if (beamAlpha > 0.01f) {
                            val noseTip = Offset(planeX + 34.dp.toPx(), planeY + 4.dp.toPx())
                            val beamPath = Path().apply {
                                moveTo(noseTip.x, noseTip.y)
                                lineTo(noseTip.x + 115.dp.toPx(), h * 0.78f)
                                lineTo(noseTip.x + 35.dp.toPx(), h * 0.87f)
                                close()
                            }
                            drawPath(
                                path = beamPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFEF9C3).copy(alpha = beamAlpha),
                                        Color.Transparent
                                    ),
                                    start = noseTip,
                                    end = Offset(noseTip.x + 95.dp.toPx(), h * 0.84f)
                                ),
                                blendMode = BlendMode.Plus
                            )
                        }

                        // Main gear tire touchdown white smoke puffs (83%..91%)
                        if (p in 0.825f..0.92f) {
                            val smokeLife = 1f - abs((p - 0.865f) / 0.055f).coerceIn(0f, 1f)
                            for (puff in 0..4) {
                                val drift = (clockSec * 55f + puff * 18f) % 90f
                                val puffCenter = Offset(
                                    x = planeX - 10.dp.toPx() - puff * 14.dp.toPx() - drift * 0.6f,
                                    y = h * 0.72f - puff * 2.dp.toPx()
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.62f * smokeLife),
                                            Color(0xFFCBD5E1).copy(alpha = 0.28f * smokeLife),
                                            Color.Transparent
                                        ),
                                        center = puffCenter,
                                        radius = 24.dp.toPx() + drift * 0.30f
                                    ),
                                    radius = 24.dp.toPx() + drift * 0.30f,
                                    center = puffCenter
                                )
                            }
                        }

                        // Reverse thrust forward-deflected vapor streaks (85%..95%)
                        val reverseActive = p in 0.845f..0.955f
                        if (reverseActive) {
                            val revAlpha = (1f - abs((p - 0.90f) / 0.055f).coerceIn(0f, 1f)) * 0.72f
                            for (stream in -1..1) {
                                val sy = planeY + 6.dp.toPx() + stream * 5.dp.toPx()
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF38BDF8).copy(alpha = revAlpha),
                                            Color(0xFFFDE68A).copy(alpha = revAlpha * 0.85f),
                                            Color.Transparent
                                        )
                                    ),
                                    start = Offset(planeX - 4.dp.toPx(), sy),
                                    end = Offset(planeX + 58.dp.toPx(), sy - 10.dp.toPx()),
                                    strokeWidth = 3.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    blendMode = BlendMode.Plus
                                )
                            }
                        }

                        drawAnimatedWidebodyJet(
                            center = Offset(planeX, planeY),
                            scale = 0.94f + rolloutT * 0.08f,
                            pitchDeg = pitchDeg,
                            gearExtension = gearDeployed,
                            thrustGlow = if (reverseActive) 0.88f else 0.30f,
                            strobeFlash = strobeFlash,
                            reverseDeployed = reverseActive
                        )
                    }

                    // Dynamic animated attitude silhouette vector mini-indicator in bottom-right HUD corner
                    val hudJetCenter = Offset(w * 0.89f, h * 0.78f)
                    val hudPitchDeg = when {
                        p < 0.22f -> 0f
                        p < 0.50f -> -16f * sin(((p - 0.22f) / 0.28f) * (PI / 2f).toFloat())
                        p < 0.78f -> 7f
                        p < 0.86f -> -5f
                        else -> 0f
                    }
                    drawCircle(
                        color = Color(0xFF0F172A).copy(alpha = 0.72f),
                        radius = 19.dp.toPx(),
                        center = hudJetCenter
                    )
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = 0.45f),
                        radius = 19.dp.toPx(),
                        center = hudJetCenter,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    rotate(degrees = hudPitchDeg, pivot = hudJetCenter) {
                        val jetPath = Path().apply {
                            moveTo(hudJetCenter.x - 10.dp.toPx(), hudJetCenter.y + 1.5.dp.toPx())
                            lineTo(hudJetCenter.x + 11.dp.toPx(), hudJetCenter.y)
                            lineTo(hudJetCenter.x - 2.dp.toPx(), hudJetCenter.y - 3.dp.toPx())
                            moveTo(hudJetCenter.x - 1.dp.toPx(), hudJetCenter.y)
                            lineTo(hudJetCenter.x - 6.dp.toPx(), hudJetCenter.y + 5.dp.toPx())
                            lineTo(hudJetCenter.x - 8.dp.toPx(), hudJetCenter.y)
                        }
                        drawPath(
                            path = jetPath,
                            color = Color.White,
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Thin bottom progress runway track inside the 4K viewport
                    val barHeight = 3.5.dp.toPx()
                    val barY = h - barHeight
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.16f),
                        topLeft = Offset(0f, barY),
                        size = Size(w, barHeight),
                        cornerRadius = CornerRadius(barHeight, barHeight)
                    )
                    // 50% midpoint marker (Takeoff -> Landing threshold)
                    drawRect(
                        color = Color(0xFFFDE68A).copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.50f - 1.dp.toPx(), barY - 2.dp.toPx()),
                        size = Size(2.dp.toPx(), barHeight + 4.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFF59E0B),
                                Color(0xFF38BDF8),
                                Color(0xFF10B981)
                            )
                        ),
                        topLeft = Offset(0f, barY),
                        size = Size(w * p, barHeight),
                        cornerRadius = CornerRadius(barHeight, barHeight)
                    )
                }

                // Layer 3: Crisp UHD 4K Cinema HUD Badges & Phase Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Top-left: UHD 4K + active phase badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color(0xFF070C18).copy(alpha = 0.78f))
                            .border(
                                width = 0.8.dp,
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(percent = 50)
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hd,
                            contentDescription = "UHD 4K Upscaled",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "4K UHD",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when (phase) {
                                        UpgradeFlightPhase.TAKEOFF -> Color(0xFFF59E0B)
                                        UpgradeFlightPhase.LANDING -> Color(0xFF38BDF8)
                                        UpgradeFlightPhase.LANDED -> Color(0xFF10B981)
                                    }
                                )
                        )
                        Text(
                            text = phase.shortTitle,
                            color = Color(0xFFE2E8F0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Top-right: Live N1 / IAS / ALT flight telemetry
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color(0xFF070C18).copy(alpha = 0.78f))
                            .border(
                                width = 0.8.dp,
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(percent = 50)
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "N1 ${n1Percent}% · ${iasKnots}kt · ${altitudeFeet}ft",
                            color = Color(0xFFBAE6FD),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                // Bottom-left caption + preview playback controls when in interactive preview mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, end = 52.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isPreviewMode && onTogglePreview != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Color(0xFF070C18).copy(alpha = 0.82f))
                                .border(
                                    width = 0.8.dp,
                                    color = Color(0xFF38BDF8).copy(alpha = 0.50f),
                                    shape = RoundedCornerShape(percent = 50)
                                )
                        ) {
                            IconButton(
                                onClick = onTogglePreview,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("upgrade_cinema_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isActivePlayback && !isPreviewPaused) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = if (isActivePlayback && !isPreviewPaused) {
                                        "Pause flight upgrade cinema"
                                    } else {
                                        "Play flight upgrade cinema"
                                    },
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (onRestartPreview != null) {
                                IconButton(
                                    onClick = onRestartPreview,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("upgrade_cinema_replay_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = "Replay flight takeoff and landing",
                                        tint = Color(0xFFBAE6FD),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when (phase) {
                                    UpgradeFlightPhase.TAKEOFF -> Icons.Rounded.FlightTakeoff
                                    UpgradeFlightPhase.LANDING -> Icons.Rounded.FlightLand
                                    UpgradeFlightPhase.LANDED -> Icons.Rounded.CheckCircle
                                },
                                contentDescription = null,
                                tint = when (phase) {
                                    UpgradeFlightPhase.TAKEOFF -> Color(0xFFFBBF24)
                                    UpgradeFlightPhase.LANDING -> Color(0xFF38BDF8)
                                    UpgradeFlightPhase.LANDED -> Color(0xFF34D399)
                                },
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${(p * 100).roundToInt()}% · ${phase.detailCaption}",
                                color = Color.White.copy(alpha = 0.94f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 100% Smooth Touchdown Completion Overlay Seal
                androidx.compose.animation.AnimatedVisibility(
                    visible = p >= 0.995f && completionReveal.value > 0.05f,
                    enter = fadeIn(tween(380)) + scaleIn(initialScale = 0.88f, animationSpec = tween(420)),
                    exit = fadeOut(tween(200)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color(0xFF042F2E).copy(alpha = 0.88f))
                            .border(1.2.dp, Color(0xFF34D399), RoundedCornerShape(percent = 50))
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Upgrade Flight Landed",
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "FLIGHT LANDED · 100% COMPLETE",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }

                // Retain widthPx/heightPx awareness for Compose lint clarity
                if (widthPx < 0f && heightPx < 0f) {
                    Spacer(modifier = Modifier.height(0.dp))
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAnimatedWidebodyJet(
    center: Offset,
    scale: Float,
    pitchDeg: Float,
    gearExtension: Float,
    thrustGlow: Float,
    strobeFlash: Float,
    reverseDeployed: Boolean
) {
    val u = 1.dp.toPx() * scale
    rotate(degrees = pitchDeg, pivot = center) {
        // Vertical tail stabilizer with subtle gradient
        val tailPath = Path().apply {
            moveTo(center.x - 24f * u, center.y - 2f * u)
            lineTo(center.x - 42f * u, center.y - 21f * u)
            lineTo(center.x - 32f * u, center.y - 21f * u)
            lineTo(center.x - 14f * u, center.y - 3f * u)
            close()
        }
        drawPath(
            path = tailPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0EA5E9), Color(0xFF1E3A8A)),
                startY = center.y - 21f * u,
                endY = center.y - 2f * u
            )
        )

        // Rear horizontal stabilizer
        val hStabPath = Path().apply {
            moveTo(center.x - 28f * u, center.y)
            lineTo(center.x - 41f * u, center.y - 2f * u)
            lineTo(center.x - 34f * u, center.y + 2f * u)
            close()
        }
        drawPath(hStabPath, color = Color(0xFFCBD5E1))

        // Far-side wing silhouette
        val farWing = Path().apply {
            moveTo(center.x + 2f * u, center.y - 2f * u)
            lineTo(center.x - 14f * u, center.y - 10f * u)
            lineTo(center.x - 20f * u, center.y - 9f * u)
            lineTo(center.x - 6f * u, center.y - 1f * u)
            close()
        }
        drawPath(farWing, color = Color(0xFF94A3B8))

        // Landing gear struts & dual bogie wheels (smoothly retracts/extends)
        if (gearExtension > 0.05f) {
            val gearDrop = 9.5f * u * gearExtension
            // Nose gear
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(center.x + 27f * u, center.y + 3.5f * u),
                end = Offset(center.x + 27f * u, center.y + 3.5f * u + gearDrop * 0.88f),
                strokeWidth = 1.6f * u,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFF0F172A),
                radius = 2.1f * u * gearExtension,
                center = Offset(center.x + 27f * u, center.y + 3.5f * u + gearDrop * 0.92f)
            )
            // Main bogie gear
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(center.x - 4f * u, center.y + 4.5f * u),
                end = Offset(center.x - 5f * u, center.y + 4.5f * u + gearDrop),
                strokeWidth = 2.2f * u,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFF0F172A),
                radius = 2.5f * u * gearExtension,
                center = Offset(center.x - 7.5f * u, center.y + 4.5f * u + gearDrop)
            )
            drawCircle(
                color = Color(0xFF0F172A),
                radius = 2.5f * u * gearExtension,
                center = Offset(center.x - 2.5f * u, center.y + 4.5f * u + gearDrop)
            )
        }

        // Sleek widebody fuselage with top specular highlight and belly shadow
        val fuselage = Path().apply {
            moveTo(center.x - 36f * u, center.y)
            quadraticTo(center.x - 16f * u, center.y - 6.8f * u, center.x + 26f * u, center.y - 5.2f * u)
            quadraticTo(center.x + 41f * u, center.y - 2.8f * u, center.x + 43f * u, center.y + 1.2f * u)
            quadraticTo(center.x + 40f * u, center.y + 5.0f * u, center.x + 24f * u, center.y + 5.4f * u)
            quadraticTo(center.x - 12f * u, center.y + 5.8f * u, center.x - 36f * u, center.y + 1.2f * u)
            close()
        }
        drawPath(
            path = fuselage,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF64748B)),
                startY = center.y - 6.8f * u,
                endY = center.y + 6.0f * u
            )
        )

        // Cockpit windshield visor
        val cockpit = Path().apply {
            moveTo(center.x + 31f * u, center.y - 3.6f * u)
            lineTo(center.x + 37.5f * u, center.y - 1.2f * u)
            lineTo(center.x + 32f * u, center.y - 0.6f * u)
            close()
        }
        drawPath(cockpit, color = Color(0xFF0F172A))

        // Cabin window line
        drawLine(
            color = Color(0xFF1E293B).copy(alpha = 0.78f),
            start = Offset(center.x - 20f * u, center.y - 1.6f * u),
            end = Offset(center.x + 26f * u, center.y - 1.6f * u),
            strokeWidth = 1.4f * u,
            cap = StrokeCap.Round
        )

        // Swept near-side wing with raked wingtip
        val nearWing = Path().apply {
            moveTo(center.x + 6f * u, center.y + 1.5f * u)
            lineTo(center.x - 18f * u, center.y + 10.5f * u)
            lineTo(center.x - 24f * u, center.y + 9.2f * u)
            lineTo(center.x - 7f * u, center.y + 2.5f * u)
            close()
        }
        drawPath(
            path = nearWing,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8)),
                start = Offset(center.x + 6f * u, center.y),
                end = Offset(center.x - 22f * u, center.y + 10f * u)
            )
        )

        // Underwing high-bypass turbofan nacelle
        val engineCenter = Offset(center.x + 2f * u, center.y + 5.6f * u)
        drawRoundRect(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(engineCenter.x - 6.5f * u, engineCenter.y - 2.6f * u),
            size = Size(if (reverseDeployed) 11f * u else 13f * u, 5.2f * u),
            cornerRadius = CornerRadius(2.4f * u, 2.4f * u)
        )
        drawCircle(
            color = Color(0xFF1E293B),
            radius = 2.3f * u,
            center = Offset(engineCenter.x + 5.5f * u, engineCenter.y)
        )
        // Core thrust glow
        drawCircle(
            color = Color(0xFFFDE68A).copy(alpha = 0.65f * thrustGlow),
            radius = 3.2f * u,
            center = Offset(engineCenter.x - 7.5f * u, engineCenter.y),
            blendMode = BlendMode.Plus
        )

        // Belly anti-collision & tail navigation strobe lights
        drawCircle(
            color = Color(0xFFEF4444).copy(alpha = 0.85f * strobeFlash),
            radius = 2.4f * u,
            center = Offset(center.x - 2f * u, center.y + 5.8f * u),
            blendMode = BlendMode.Plus
        )
        drawCircle(
            color = Color(0xFFFFFFFF).copy(alpha = 0.90f * strobeFlash),
            radius = 2.2f * u,
            center = Offset(center.x - 38f * u, center.y - 21f * u),
            blendMode = BlendMode.Plus
        )
    }
}
