package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeOption
import com.example.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class UpdateParticleStyle(val label: String) {
    SNOWFLAKES("Frost Snow"),
    SPARKLES("Starlight Sparks"),
    DIAMONDS("Board Glints"),
    PETALS("Drifting Petals"),
    BUBBLES("Ocean Orbs"),
    AURORA("Aurora Streaks")
}

data class ThemeUpdateVisuals(
    val backdropColor: Color,
    val waveColor: Color,
    val waveSecondaryColor: Color,
    val trackColor: Color,
    val particleColor: Color,
    val particleStyle: UpdateParticleStyle,
    val waveCount: Int,
    val waveAmplitudeDp: Float,
    val speedMillis: Int
)

fun resolveThemeUpdateVisuals(theme: AppThemeOption): ThemeUpdateVisuals {
    val nothingObsidian = Color(0xFF09090B)
    val nothingTrack = Color.White.copy(alpha = 0.14f)

    return when (theme) {
        AppThemeOption.MONOCHROME,
        AppThemeOption.MINIMALIST_FLAT -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFFFFFFFF),
            waveSecondaryColor = Color(0xFFA1A1AA),
            trackColor = nothingTrack,
            particleColor = Color.White.copy(alpha = 0.42f),
            particleStyle = UpdateParticleStyle.SNOWFLAKES,
            waveCount = 16,
            waveAmplitudeDp = 4.6f,
            speedMillis = 2_800
        )
        AppThemeOption.OLED_DARK -> ThemeUpdateVisuals(
            backdropColor = Color.Black,
            waveColor = Color(0xFF2979FF),
            waveSecondaryColor = Color(0xFF60A5FA),
            trackColor = Color.White.copy(alpha = 0.16f),
            particleColor = Color(0xFF60A5FA).copy(alpha = 0.56f),
            particleStyle = UpdateParticleStyle.SPARKLES,
            waveCount = 18,
            waveAmplitudeDp = 5.6f,
            speedMillis = 2_200
        )
        AppThemeOption.CYBERPUNK_NEON -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFF00F0FF),
            waveSecondaryColor = Color(0xFFFF00C8),
            trackColor = nothingTrack,
            particleColor = Color(0xFF00F0FF).copy(alpha = 0.52f),
            particleStyle = UpdateParticleStyle.DIAMONDS,
            waveCount = 20,
            waveAmplitudeDp = 6.0f,
            speedMillis = 2_100
        )
        AppThemeOption.NEO_BRUTALISM -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFFFFE600),
            waveSecondaryColor = Color(0xFFFF3E9D),
            trackColor = nothingTrack,
            particleColor = Color(0xFFFF3E9D).copy(alpha = 0.48f),
            particleStyle = UpdateParticleStyle.DIAMONDS,
            waveCount = 16,
            waveAmplitudeDp = 5.4f,
            speedMillis = 2_300
        )
        AppThemeOption.RETRO_Y2K -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFFA3E635),
            waveSecondaryColor = Color(0xFFCBD5E1),
            trackColor = nothingTrack,
            particleColor = Color(0xFFA3E635).copy(alpha = 0.48f),
            particleStyle = UpdateParticleStyle.SPARKLES,
            waveCount = 18,
            waveAmplitudeDp = 5.6f,
            speedMillis = 2_350
        )
        AppThemeOption.PASTEL_COZY -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFFD6BCFA),
            waveSecondaryColor = Color(0xFFFED7AA),
            trackColor = nothingTrack,
            particleColor = Color(0xFFA7F3D0).copy(alpha = 0.46f),
            particleStyle = UpdateParticleStyle.PETALS,
            waveCount = 14,
            waveAmplitudeDp = 5.2f,
            speedMillis = 3_000
        )
        AppThemeOption.MATERIAL_YOU,
        AppThemeOption.WARM_EARTHY -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFF7CA48C),
            waveSecondaryColor = Color(0xFFC06040),
            trackColor = nothingTrack,
            particleColor = Color(0xFFB5CCBC).copy(alpha = 0.46f),
            particleStyle = UpdateParticleStyle.PETALS,
            waveCount = 14,
            waveAmplitudeDp = 5.2f,
            speedMillis = 3_000
        )
        AppThemeOption.GLASSMORPHISM -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFF60A5FA),
            waveSecondaryColor = Color(0xFFC084FC),
            trackColor = nothingTrack,
            particleColor = Color.White.copy(alpha = 0.42f),
            particleStyle = UpdateParticleStyle.AURORA,
            waveCount = 18,
            waveAmplitudeDp = 5.8f,
            speedMillis = 2_400
        )
        AppThemeOption.NEUMORPHISM,
        AppThemeOption.CORPORATE_FINTECH -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFF60A5FA),
            waveSecondaryColor = Color(0xFF0D9488),
            trackColor = nothingTrack,
            particleColor = Color.White.copy(alpha = 0.36f),
            particleStyle = UpdateParticleStyle.BUBBLES,
            waveCount = 16,
            waveAmplitudeDp = 5.0f,
            speedMillis = 2_700
        )
        AppThemeOption.EDITORIAL_MAGAZINE,
        AppThemeOption.ILLUSTRATED_STORYTELLING -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFFE86F51),
            waveSecondaryColor = Color(0xFFE9C46A),
            trackColor = nothingTrack,
            particleColor = Color(0xFFE9C46A).copy(alpha = 0.42f),
            particleStyle = UpdateParticleStyle.SPARKLES,
            waveCount = 15,
            waveAmplitudeDp = 5.0f,
            speedMillis = 2_650
        )
        AppThemeOption.GLASS_CRYSTAL_MIST -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFF38BDF8),
            waveSecondaryColor = Color(0xFFA5F3FC),
            trackColor = nothingTrack,
            particleColor = Color(0xFFBAE6FD).copy(alpha = 0.54f),
            particleStyle = UpdateParticleStyle.SNOWFLAKES,
            waveCount = 18,
            waveAmplitudeDp = 5.6f,
            speedMillis = 2_500
        )
        AppThemeOption.GLASS_OBSIDIAN_SMOKE -> ThemeUpdateVisuals(
            backdropColor = Color(0xFF090C12),
            waveColor = Color(0xFFE2E8F0),
            waveSecondaryColor = Color(0xFF64748B),
            trackColor = Color.White.copy(alpha = 0.16f),
            particleColor = Color(0xFFCBD5E1).copy(alpha = 0.42f),
            particleStyle = UpdateParticleStyle.AURORA,
            waveCount = 16,
            waveAmplitudeDp = 5.2f,
            speedMillis = 2_600
        )
        AppThemeOption.GLASS_OCEAN_ABYSS -> ThemeUpdateVisuals(
            backdropColor = Color(0xFF031522),
            waveColor = Color(0xFF00E5FF),
            waveSecondaryColor = Color(0xFF14B8A6),
            trackColor = nothingTrack,
            particleColor = Color(0xFF22D3EE).copy(alpha = 0.52f),
            particleStyle = UpdateParticleStyle.BUBBLES,
            waveCount = 18,
            waveAmplitudeDp = 5.8f,
            speedMillis = 2_300
        )
        AppThemeOption.GLASS_ROSE_QUARTZ -> ThemeUpdateVisuals(
            backdropColor = nothingObsidian,
            waveColor = Color(0xFFF472B6),
            waveSecondaryColor = Color(0xFFFBCFE8),
            trackColor = nothingTrack,
            particleColor = Color(0xFFF9A8D4).copy(alpha = 0.52f),
            particleStyle = UpdateParticleStyle.PETALS,
            waveCount = 16,
            waveAmplitudeDp = 5.4f,
            speedMillis = 2_750
        )
        AppThemeOption.GLASS_EMERALD_AURORA -> ThemeUpdateVisuals(
            backdropColor = Color(0xFF041914),
            waveColor = Color(0xFF34D399),
            waveSecondaryColor = Color(0xFF22D3EE),
            trackColor = nothingTrack,
            particleColor = Color(0xFF6EE7B7).copy(alpha = 0.50f),
            particleStyle = UpdateParticleStyle.AURORA,
            waveCount = 18,
            waveAmplitudeDp = 5.8f,
            speedMillis = 2_350
        )
        AppThemeOption.GLASS_SUNSET_AMBER -> ThemeUpdateVisuals(
            backdropColor = Color(0xFF1B0E0A),
            waveColor = Color(0xFFF59E0B),
            waveSecondaryColor = Color(0xFFFB7185),
            trackColor = nothingTrack,
            particleColor = Color(0xFFFDE68A).copy(alpha = 0.52f),
            particleStyle = UpdateParticleStyle.SPARKLES,
            waveCount = 18,
            waveAmplitudeDp = 5.8f,
            speedMillis = 2_400
        )
        AppThemeOption.ORBIT_HUD -> ThemeUpdateVisuals(
            backdropColor = Color(0xFF030A18),
            waveColor = Color(0xFF38BDF8),
            waveSecondaryColor = Color(0xFFFBBF24),
            trackColor = Color(0xFF16426E).copy(alpha = 0.45f),
            particleColor = Color(0xFF38BDF8).copy(alpha = 0.58f),
            particleStyle = UpdateParticleStyle.SPARKLES,
            waveCount = 18,
            waveAmplitudeDp = 5.6f,
            speedMillis = 2_200
        )
        AppThemeOption.COLOUR_OS -> ThemeUpdateVisuals(
            backdropColor = Color(0xFF0C101A),
            waveColor = Color(0xFF5B9BFF),
            waveSecondaryColor = Color(0xFFFB923C),
            trackColor = Color(0xFF263042).copy(alpha = 0.55f),
            particleColor = Color(0xFFA78BFA).copy(alpha = 0.45f),
            particleStyle = UpdateParticleStyle.SPARKLES,
            waveCount = 16,
            waveAmplitudeDp = 5.0f,
            speedMillis = 2_600
        )
        AppThemeOption.AURORA_FLOW -> ThemeUpdateVisuals(
            backdropColor = Color(0xFF070B18),
            waveColor = Color(0xFF60A5FA),
            waveSecondaryColor = Color(0xFFF59E72),
            trackColor = Color(0xFF1F2B47).copy(alpha = 0.58f),
            particleColor = Color(0xFFA78BFA).copy(alpha = 0.58f),
            particleStyle = UpdateParticleStyle.SPARKLES,
            waveCount = 18,
            waveAmplitudeDp = 5.6f,
            speedMillis = 2_400
        )
    }
}

private data class AmbientParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val drift: Float,
    val alpha: Float,
    val rotationSeed: Float
)

/**
 * Full-bleed ambient falling/floating particle background matched to the active app theme.
 */
@Composable
fun ThemeAmbientParticleBackdrop(
    visuals: ThemeUpdateVisuals,
    modifier: Modifier = Modifier
) {
    val particles = remember(visuals.particleStyle) {
        val rng = Random(visuals.particleStyle.ordinal * 997 + 42)
        List(26) {
            AmbientParticle(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.55f,
                radiusDp = 2.2f + rng.nextFloat() * 5.2f,
                drift = (rng.nextFloat() - 0.5f) * 28f,
                alpha = 0.28f + rng.nextFloat() * 0.58f,
                rotationSeed = rng.nextFloat() * 360f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "update_particles")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_clock"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val rawProgress = (p.yOffset + clock * p.speed * 2f) % 1f
            val y = if (visuals.particleStyle == UpdateParticleStyle.BUBBLES) {
                h * (1.06f - rawProgress * 1.12f)
            } else {
                h * (-0.06f + rawProgress * 1.12f)
            }
            val x = w * p.xFraction + sin((rawProgress * 2.0 * PI + p.rotationSeed).toDouble()).toFloat() * p.drift
            val r = p.radiusDp.dp.toPx()
            val c = visuals.particleColor.copy(alpha = (visuals.particleColor.alpha * p.alpha).coerceIn(0.08f, 0.92f))
            val angle = p.rotationSeed + clock * 180f

            when (visuals.particleStyle) {
                UpdateParticleStyle.SNOWFLAKES -> drawSnowflakeParticle(Offset(x, y), r, c, angle)
                UpdateParticleStyle.SPARKLES -> drawSparkleParticle(Offset(x, y), r, c, angle)
                UpdateParticleStyle.DIAMONDS -> drawDiamondParticle(Offset(x, y), r, c, angle)
                UpdateParticleStyle.PETALS -> drawPetalParticle(Offset(x, y), r, c, angle)
                UpdateParticleStyle.BUBBLES -> drawBubbleParticle(Offset(x, y), r, c)
                UpdateParticleStyle.AURORA -> drawAuroraStreakParticle(Offset(x, y), r, c, visuals.waveSecondaryColor.copy(alpha = c.alpha * 0.7f))
            }
        }
    }
}

private fun DrawScope.drawSnowflakeParticle(center: Offset, r: Float, color: Color, angle: Float) {
    if (r < 3.6.dp.toPx()) {
        drawCircle(color = color, radius = r * 0.55f, center = center)
        return
    }
    rotate(degrees = angle * 0.35f, pivot = center) {
        for (i in 0 until 6) {
            val rad = i * (PI / 3.0)
            val end = Offset(center.x + (cos(rad) * r).toFloat(), center.y + (sin(rad) * r).toFloat())
            drawLine(color, center, end, strokeWidth = 1.1.dp.toPx(), cap = StrokeCap.Round)
            val branchStart = Offset(center.x + (cos(rad) * r * 0.55f).toFloat(), center.y + (sin(rad) * r * 0.55f).toFloat())
            for (delta in listOf(-0.55, 0.55)) {
                val bEnd = Offset(
                    branchStart.x + (cos(rad + delta) * r * 0.36f).toFloat(),
                    branchStart.y + (sin(rad + delta) * r * 0.36f).toFloat()
                )
                drawLine(color, branchStart, bEnd, strokeWidth = 0.8.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.drawSparkleParticle(center: Offset, r: Float, color: Color, angle: Float) {
    if (r < 3.4.dp.toPx()) {
        drawCircle(color = color, radius = r * 0.45f, center = center)
        return
    }
    rotate(degrees = angle * 0.2f, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y - r)
            quadraticTo(center.x, center.y, center.x + r, center.y)
            quadraticTo(center.x, center.y, center.x, center.y + r)
            quadraticTo(center.x, center.y, center.x - r, center.y)
            quadraticTo(center.x, center.y, center.x, center.y - r)
            close()
        }
        drawPath(path, color)
    }
}

private fun DrawScope.drawDiamondParticle(center: Offset, r: Float, color: Color, angle: Float) {
    rotate(degrees = angle * 0.4f, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y - r)
            lineTo(center.x + r * 0.68f, center.y)
            lineTo(center.x, center.y + r)
            lineTo(center.x - r * 0.68f, center.y)
            close()
        }
        drawPath(path, color)
    }
}

private fun DrawScope.drawPetalParticle(center: Offset, r: Float, color: Color, angle: Float) {
    rotate(degrees = angle * 0.6f, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y - r)
            quadraticTo(center.x + r * 0.9f, center.y, center.x, center.y + r)
            quadraticTo(center.x - r * 0.9f, center.y, center.x, center.y - r)
            close()
        }
        drawPath(path, color)
    }
}

private fun DrawScope.drawBubbleParticle(center: Offset, r: Float, color: Color) {
    drawCircle(color = color.copy(alpha = color.alpha * 0.28f), radius = r, center = center)
    drawCircle(color = color, radius = r, center = center, style = Stroke(width = 1.dp.toPx()))
}

private fun DrawScope.drawAuroraStreakParticle(center: Offset, r: Float, colorA: Color, colorB: Color) {
    drawLine(
        color = colorA,
        start = Offset(center.x - r * 1.4f, center.y - r * 0.6f),
        end = Offset(center.x + r * 1.4f, center.y + r * 0.6f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(color = colorB, radius = r * 0.35f, center = Offset(center.x + r * 1.2f, center.y + r * 0.5f))
}

/**
 * Large animated circular sinusoidal wave progress ring styled after the reference
 * patching screen, adapting its wave palette, amplitude, and cadence per theme.
 */
@Composable
fun WavyCircularUpdateRing(
    progress: Float,
    isIndeterminate: Boolean,
    visuals: ThemeUpdateVisuals,
    centerPrimaryText: String,
    centerSubText: String,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    ringSize: Dp = 260.dp,
    snapProgress: Boolean = false,
    modifier: Modifier = Modifier
) {
    val targetValue = if (isIndeterminate) 0.42f else progress.coerceIn(0f, 1f)
    val smoothProgress by animateFloatAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = if (snapProgress) 75 else 420),
        label = "wavy_ring_progress"
    )
    val animatedProgress = if (snapProgress && !isIndeterminate && targetValue < 0.04f) {
        targetValue
    } else {
        smoothProgress
    }

    val transition = rememberInfiniteTransition(label = "wavy_ring_motion")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = visuals.speedMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavy_phase"
    )
    val indeterminateStartDeg by transition.animateFloat(
        initialValue = -90f,
        targetValue = 270f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "indeterminate_rotation"
    )

    Box(
        modifier = modifier
            .size(ringSize)
            .testTag("wavy_update_progress_ring"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokePx = 6.5.dp.toPx()
            val amplitudePx = visuals.waveAmplitudeDp.dp.toPx()
            val baseRadius = (size.minDimension / 2f) - strokePx - amplitudePx - 4.dp.toPx()

            // Muted background circular track
            drawCircle(
                color = visuals.trackColor,
                radius = baseRadius,
                center = center,
                style = Stroke(width = strokePx)
            )

            // Active wavy sinusoidal progress arc + secondary counter-harmonic halo + comet tip
            val sweepDeg = (animatedProgress * 360f).coerceAtLeast(if (progress > 0f || isIndeterminate) 18f else 0f)
            if (sweepDeg > 0f) {
                val startDeg = if (isIndeterminate) indeterminateStartDeg else -90f
                val path = Path()
                val haloPath = Path()
                val steps = (sweepDeg * 1.6f).toInt().coerceIn(32, 360)
                var tipOffset = center
                for (i in 0..steps) {
                    val t = i.toFloat() / steps.toFloat()
                    val angleDeg = startDeg + t * sweepDeg
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    // Taper wave smoothly at start/end caps
                    val edgeEnvelope = sin(t * PI).toFloat().coerceIn(0.25f, 1f)
                    val waveOffset = sin((t * sweepDeg / 360f) * visuals.waveCount * 2.0 * PI + wavePhase).toFloat() *
                        amplitudePx * edgeEnvelope
                    val haloOffset = cos((t * sweepDeg / 360f) * (visuals.waveCount * 0.75) * 2.0 * PI - wavePhase * 1.35).toFloat() *
                        (amplitudePx * 0.75f) * edgeEnvelope

                    val r = baseRadius + waveOffset
                    val rHalo = baseRadius + haloOffset
                    val x = center.x + (cos(angleRad) * r).toFloat()
                    val y = center.y + (sin(angleRad) * r).toFloat()
                    val hx = center.x + (cos(angleRad) * rHalo).toFloat()
                    val hy = center.y + (sin(angleRad) * rHalo).toFloat()
                    if (i == 0) {
                        path.moveTo(x, y)
                        haloPath.moveTo(hx, hy)
                    } else {
                        path.lineTo(x, y)
                        haloPath.lineTo(hx, hy)
                    }
                    tipOffset = Offset(x, y)
                }

                drawPath(
                    path = haloPath,
                    color = visuals.waveSecondaryColor.copy(alpha = 0.42f),
                    style = Stroke(
                        width = strokePx * 1.35f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                drawPath(
                    path = path,
                    color = visuals.waveColor,
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                if (animatedProgress < 0.995f || isIndeterminate) {
                    drawCircle(
                        color = visuals.waveSecondaryColor.copy(alpha = 0.35f),
                        radius = strokePx * 1.7f,
                        center = tipOffset
                    )
                    drawCircle(
                        color = visuals.waveSecondaryColor,
                        radius = strokePx * 0.72f,
                        center = tipOffset
                    )
                }
            }
        }

        val innerTextMaxSize = (ringSize - 68.dp).coerceAtLeast(110.dp)
        val primaryFontSp = (ringSize.value * 0.165f).coerceIn(30f, 46f).sp
        val subFontSp = (ringSize.value * 0.050f).coerceIn(11f, 13.5f).sp

        Column(
            modifier = Modifier
                .sizeIn(maxWidth = innerTextMaxSize, maxHeight = innerTextMaxSize)
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = centerPrimaryText,
                style = MaterialTheme.typography.displayMedium.tabular().copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = primaryFontSp,
                    letterSpacing = (-1.0).sp
                ),
                color = primaryTextColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            if (centerSubText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = centerSubText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = subFontSp,
                        lineHeight = (subFontSp.value + 3f).sp
                    ),
                    color = secondaryTextColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
