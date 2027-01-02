package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Computes two interfering sinusoidal wave paths around a rounded-rect-like perimeter
 * for organic fluid distortion motion.
 */
private fun buildDistortionWavePaths(
    width: Float,
    height: Float,
    phase: Float,
    amplitudePx: Float,
    waveFrequency: Float
): Pair<Path, Path> {
    val primaryPath = Path()
    val secondaryPath = Path()
    if (width <= 2f || height <= 2f) return primaryPath to secondaryPath

    val perimeterSteps = 56
    val perimeter = 2f * (width + height)
    val twoPi = (2.0 * PI).toFloat()

    for (i in 0..perimeterSteps) {
        val frac = i.toFloat() / perimeterSteps.toFloat()
        val dist = frac * perimeter

        val bx: Float
        val by: Float
        val nx: Float
        val ny: Float

        when {
            dist <= width -> {
                bx = dist
                by = 0f
                nx = 0f
                ny = 1f
            }
            dist <= width + height -> {
                bx = width
                by = dist - width
                nx = -1f
                ny = 0f
            }
            dist <= 2f * width + height -> {
                bx = width - (dist - (width + height))
                by = height
                nx = 0f
                ny = -1f
            }
            else -> {
                bx = 0f
                by = height - (dist - (2f * width + height))
                nx = 1f
                ny = 0f
            }
        }

        val primaryWave = (
            sin(frac * waveFrequency * twoPi + phase) * 0.68f +
                cos(frac * (waveFrequency + 3.0f) * twoPi - phase * 1.35f) * 0.32f
            ) * amplitudePx

        val secondaryWave = (
            cos(frac * (waveFrequency - 1.2f).coerceAtLeast(2f) * twoPi - phase * 1.15f) * 0.65f +
                sin(frac * (waveFrequency + 1.5f) * twoPi + phase * 1.55f) * 0.35f
            ) * (amplitudePx * 0.85f)

        val inset = amplitudePx * 0.55f
        val px = (bx + nx * (inset + primaryWave)).coerceIn(0.5f, width - 0.5f)
        val py = (by + ny * (inset + primaryWave)).coerceIn(0.5f, height - 0.5f)

        val sx = (bx + nx * (inset + secondaryWave)).coerceIn(0.5f, width - 0.5f)
        val sy = (by + ny * (inset + secondaryWave)).coerceIn(0.5f, height - 0.5f)

        if (i == 0) {
            primaryPath.moveTo(px, py)
            secondaryPath.moveTo(sx, sy)
        } else {
            primaryPath.lineTo(px, py)
            secondaryPath.lineTo(sx, sy)
        }
    }

    primaryPath.close()
    secondaryPath.close()
    return primaryPath to secondaryPath
}

/**
 * Modifier that applies an animated sinusoidal fluid distortion wave border and
 * refractive touch-responsive ripple shimmer to any interactive component.
 */
fun Modifier.distortionWaveEffect(
    waveColor: Color = Color.Unspecified,
    secondaryWaveColor: Color = Color.Unspecified,
    shape: Shape = RoundedCornerShape(14.dp),
    amplitudeDp: Dp = 2.0.dp,
    waveFrequency: Float = 5.0f,
    speedMillis: Int = 2800,
    isPressed: Boolean = false,
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this

    val primary = if (waveColor != Color.Unspecified) waveColor else MaterialTheme.colorScheme.primary
    val secondary = if (secondaryWaveColor != Color.Unspecified) secondaryWaveColor else MaterialTheme.colorScheme.tertiary

    val inf = rememberInfiniteTransition(label = "distortion_wave_mod")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isPressed) (speedMillis / 2).coerceAtLeast(700) else speedMillis,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "distortion_wave_mod_phase"
    )

    val ampMult by animateFloatAsState(
        targetValue = if (isPressed) 1.75f else 1.0f,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "distortion_wave_mod_amp"
    )

    this
        .clip(shape)
        .drawWithCache {
            val w = size.width
            val h = size.height
            val ampPx = amplitudeDp.toPx() * ampMult
            val strokeWidth = if (isPressed) 2.0.dp.toPx() else 1.25.dp.toPx()
            val (primaryWavePath, secondaryWavePath) = buildDistortionWavePaths(
                width = w,
                height = h,
                phase = phase,
                amplitudePx = ampPx,
                waveFrequency = waveFrequency
            )

            val shimmerCenter = Offset(
                x = w * (0.5f + 0.52f * sin(phase)),
                y = h * (0.5f + 0.28f * cos(phase * 0.8f))
            )
            val shimmerBrush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = if (isPressed) 0.34f else 0.14f),
                    secondary.copy(alpha = if (isPressed) 0.16f else 0.06f),
                    Color.Transparent
                ),
                center = shimmerCenter,
                radius = (w.coerceAtLeast(h) * 0.78f).coerceAtLeast(1f)
            )

            onDrawWithContent {
                drawContent()
                drawRect(brush = shimmerBrush)
                drawPath(
                    path = secondaryWavePath,
                    color = secondary.copy(alpha = if (isPressed) 0.62f else 0.30f),
                    style = Stroke(
                        width = strokeWidth * 1.35f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = primaryWavePath,
                    color = primary.copy(alpha = if (isPressed) 0.92f else 0.68f),
                    style = Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
}

/**
 * Composable drawing an animated sinusoidal distortion wave border and fluid shimmer
 * overlay on button components.
 */
@Composable
fun DistortionWaveBox(
    modifier: Modifier = Modifier,
    isPressed: Boolean = false,
    primaryWaveColor: Color = MaterialTheme.colorScheme.primary,
    secondaryWaveColor: Color = MaterialTheme.colorScheme.tertiary,
    shape: Shape = RoundedCornerShape(14.dp),
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "distortion_wave_motion")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPressed) 1400 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "distortion_wave_phase"
    )

    val pressedAmplitudeMultiplier by animateFloatAsState(
        targetValue = if (isPressed) 1.85f else 1.0f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "distortion_pressed_amp"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val amp = 2.2.dp.toPx() * pressedAmplitudeMultiplier
                val strokeWidth = if (isPressed) 2.2.dp.toPx() else 1.35.dp.toPx()
                val (primaryWavePath, secondaryWavePath) = buildDistortionWavePaths(
                    width = w,
                    height = h,
                    phase = phase,
                    amplitudePx = amp,
                    waveFrequency = 5.5f
                )

                val shimmerCenter = Offset(
                    x = w * (0.5f + 0.55f * sin(phase)),
                    y = h * (0.5f + 0.30f * cos(phase * 0.8f))
                )
                val shimmerBrush = Brush.radialGradient(
                    colors = listOf(
                        primaryWaveColor.copy(alpha = if (isPressed) 0.38f else 0.16f),
                        secondaryWaveColor.copy(alpha = if (isPressed) 0.18f else 0.08f),
                        Color.Transparent
                    ),
                    center = shimmerCenter,
                    radius = (w.coerceAtLeast(h) * 0.78f).coerceAtLeast(1f)
                )

                onDrawWithContent {
                    drawContent()

                    if (enabled) {
                        drawRect(brush = shimmerBrush)
                        drawPath(
                            path = secondaryWavePath,
                            color = secondaryWaveColor.copy(alpha = if (isPressed) 0.65f else 0.35f),
                            style = Stroke(
                                width = strokeWidth * 1.4f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                        drawPath(
                            path = primaryWavePath,
                            color = primaryWaveColor.copy(alpha = if (isPressed) 0.95f else 0.75f),
                            style = Stroke(
                                width = strokeWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
    ) {
        content()
    }
}

/**
 * Material 3 Button with fluid sinusoidal distortion wave borders,
 * tactile touch-surge ripples, and refractive shimmer.
 */
@Composable
fun DistortionWaveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(14.dp),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    primaryWaveColor: Color = MaterialTheme.colorScheme.primary,
    secondaryWaveColor: Color = MaterialTheme.colorScheme.tertiary,
    content: @Composable RowScope.() -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val containerColor = if (enabled) colors.containerColor else colors.disabledContainerColor
    val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor

    DistortionWaveBox(
        isPressed = isPressed,
        primaryWaveColor = primaryWaveColor,
        secondaryWaveColor = secondaryWaveColor,
        shape = shape,
        enabled = enabled,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .padding(contentPadding)
                .defaultMinSize(minHeight = 28.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(value = MaterialTheme.typography.labelLarge) {
                    content()
                }
            }
        }
    }
}

/**
 * Material 3 OutlinedButton with animated sinusoidal distortion wave borders.
 */
@Composable
fun DistortionWaveOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(14.dp),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
    contentColor: Color = colors.contentColor,
    primaryWaveColor: Color = MaterialTheme.colorScheme.primary,
    secondaryWaveColor: Color = MaterialTheme.colorScheme.secondary,
    content: @Composable RowScope.() -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val effectiveContent = if (enabled) contentColor else colors.disabledContentColor
    val effectiveBorder = border ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

    DistortionWaveBox(
        isPressed = isPressed,
        primaryWaveColor = primaryWaveColor,
        secondaryWaveColor = secondaryWaveColor,
        shape = shape,
        enabled = enabled,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (enabled) containerColor else colors.disabledContainerColor)
            .border(effectiveBorder, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = effectiveContent),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .padding(contentPadding)
                .defaultMinSize(minHeight = 28.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides effectiveContent) {
                ProvideTextStyle(value = MaterialTheme.typography.labelMedium) {
                    content()
                }
            }
        }
    }
}

/**
 * Material 3 TextButton with subtle animated sinusoidal distortion wave edge.
 */
@Composable
fun DistortionWaveTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(12.dp),
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    primaryWaveColor: Color = MaterialTheme.colorScheme.primary,
    secondaryWaveColor: Color = MaterialTheme.colorScheme.tertiary,
    content: @Composable RowScope.() -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor

    DistortionWaveBox(
        isPressed = isPressed,
        primaryWaveColor = primaryWaveColor.copy(alpha = if (isPressed) 0.85f else 0.45f),
        secondaryWaveColor = secondaryWaveColor.copy(alpha = if (isPressed) 0.55f else 0.22f),
        shape = shape,
        enabled = enabled,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .padding(contentPadding)
                .defaultMinSize(minHeight = 28.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(value = MaterialTheme.typography.labelLarge) {
                    content()
                }
            }
        }
    }
}

/**
 * Animated distortion wave halo for IconButtons (strictly preserves 48.dp touch target).
 */
@Composable
fun DistortionWaveIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    waveColor: Color = MaterialTheme.colorScheme.primary,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()

    DistortionWaveBox(
        isPressed = isPressed,
        primaryWaveColor = waveColor,
        secondaryWaveColor = MaterialTheme.colorScheme.tertiary,
        shape = CircleShape,
        enabled = enabled,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = waveColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
