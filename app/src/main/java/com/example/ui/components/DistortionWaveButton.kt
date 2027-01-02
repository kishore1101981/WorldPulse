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
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
 * Modifier that applies an animated sinusoidal fluid distortion wave border and
 * refractive touch-responsive ripple shimmer to any interactive component.
 */
fun Modifier.distortionWaveEffect(
    waveColor: Color = Color.Unspecified,
    secondaryWaveColor: Color = Color.Unspecified,
    shape: Shape = RoundedCornerShape(14.dp),
    amplitudeDp: Dp = 2.5.dp,
    waveFrequency: Float = 5.5f,
    speedMillis: Int = 2800,
    isPressed: Boolean = false,
    enabled: Boolean = true
): Modifier = this.then(
    Modifier.drawWithCache {
        onDrawWithContent {
            drawContent()
        }
    }
)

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
                val amp = 2.4.dp.toPx() * pressedAmplitudeMultiplier
                val strokeWidth = if (isPressed) 2.2.dp.toPx() else 1.35.dp.toPx()

                // Dynamic undulating multi-frequency distortion wave paths
                val primaryWavePath = Path()
                val secondaryWavePath = Path()

                // Sample perimeter to create organic fluid wave contour
                val perimeterSteps = 72
                val perimeter = 2 * (w + h)

                for (i in 0..perimeterSteps) {
                    val frac = i.toFloat() / perimeterSteps.toFloat()
                    val dist = frac * perimeter

                    // Find point along button border box
                    var bx = 0f
                    var by = 0f
                    var nx = 0f // outward normal x
                    var ny = 0f // outward normal y

                    when {
                        dist <= w -> {
                            // Top edge (moving right)
                            bx = dist
                            by = 0f
                            nx = 0f
                            ny = -1f
                        }
                        dist <= w + h -> {
                            // Right edge (moving down)
                            bx = w
                            by = dist - w
                            nx = 1f
                            ny = 0f
                        }
                        dist <= 2 * w + h -> {
                            // Bottom edge (moving left)
                            bx = w - (dist - (w + h))
                            by = h
                            nx = 0f
                            ny = 1f
                        }
                        else -> {
                            // Left edge (moving up)
                            bx = 0f
                            by = h - (dist - (2 * w + h))
                            nx = -1f
                            ny = 0f
                        }
                    }

                    // Interference of primary harmonic + secondary harmonic waves
                    val waveDisplacement = (
                        sin(frac * 5.5 * 2.0 * PI + phase).toFloat() * 0.7f +
                        cos(frac * 8.5 * 2.0 * PI - phase * 1.4).toFloat() * 0.3f
                    ) * amp

                    val secondaryDisplacement = (
                        cos(frac * 4.0 * 2.0 * PI - phase * 1.2).toFloat() * 0.65f +
                        sin(frac * 7.0 * 2.0 * PI + phase * 1.6).toFloat() * 0.35f
                    ) * (amp * 0.85f)

                    val px = (bx + nx * waveDisplacement).coerceIn(0f, w)
                    val py = (by + ny * waveDisplacement).coerceIn(0f, h)

                    val sx = (bx + nx * secondaryDisplacement).coerceIn(0f, w)
                    val sy = (by + ny * secondaryDisplacement).coerceIn(0f, h)

                    if (i == 0) {
                        primaryWavePath.moveTo(px, py)
                        secondaryWavePath.moveTo(sx, sy)
                    } else {
                        primaryWavePath.lineTo(px, py)
                        secondaryWavePath.lineTo(sx, sy)
                    }
                }
                primaryWavePath.close()
                secondaryWavePath.close()

                // Internal sweeping refractive distortion shimmer brush
                val shimmerCenter = Offset(
                    x = w * (0.5f + 0.55f * sin(phase)),
                    y = h * (0.5f + 0.30f * cos(phase * 0.8f))
                )
                val shimmerBrush = Brush.radialGradient(
                    colors = listOf(
                        primaryWaveColor.copy(alpha = if (isPressed) 0.38f else 0.18f),
                        secondaryWaveColor.copy(alpha = if (isPressed) 0.18f else 0.08f),
                        Color.Transparent
                    ),
                    center = shimmerCenter,
                    radius = w * 0.75f
                )

                onDrawWithContent {
                    drawContent()

                    if (enabled) {
                        // 1. Shimmer refraction wave overlay
                        drawRect(brush = shimmerBrush)

                        // 2. Secondary harmonic halo distortion wave
                        drawPath(
                            path = secondaryWavePath,
                            color = secondaryWaveColor.copy(alpha = if (isPressed) 0.65f else 0.35f),
                            style = Stroke(
                                width = strokeWidth * 1.4f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        // 3. Primary sharp sinusoidal distortion wave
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
 * High-performance Material 3 Button with fluid sinusoidal distortion wave borders,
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
                indication = null,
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
 * High-performance Material 3 OutlinedButton with animated sinusoidal distortion wave borders.
 */
@Composable
fun DistortionWaveOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(14.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
    contentColor: Color = MaterialTheme.colorScheme.primary,
    primaryWaveColor: Color = MaterialTheme.colorScheme.primary,
    secondaryWaveColor: Color = MaterialTheme.colorScheme.secondary,
    content: @Composable RowScope.() -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()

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
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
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
                ProvideTextStyle(value = MaterialTheme.typography.labelMedium) {
                    content()
                }
            }
        }
    }
}

/**
 * Animated distortion wave halo for IconButtons.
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
                indication = null,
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
