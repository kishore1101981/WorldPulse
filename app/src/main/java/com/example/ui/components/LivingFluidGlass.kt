package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared living translucent liquid glass styling:
 * - Deeply translucent frosted interior so backdrop glow flows cleanly through every card
 * - Animated iridescent liquid specular sheen sweeping subtly across the glass surface
 * - Tactile bouncy scale-on-press physics + haptic micro-click + Material ripple when clickable
 */
fun Modifier.livingFluidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    isLight: Boolean = false,
    accent: Color = Color(0xFF5AC8FA),
    interiorAlpha: Float = if (isLight) 0.44f else 0.34f,
    borderWidth: Dp = 0.9.dp,
    shimmerPhase: Float = 0f,
    highlightBorder: Boolean = false
): Modifier = composed {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val surface = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val topAlpha = if (isLight) {
        (interiorAlpha + 0.30f).coerceIn(0.68f, 0.90f)
    } else {
        (interiorAlpha + 0.32f).coerceIn(0.56f, 0.80f)
    }
    val bottomAlpha = if (isLight) {
        (interiorAlpha + 0.22f).coerceIn(0.60f, 0.84f)
    } else {
        (interiorAlpha + 0.28f).coerceIn(0.52f, 0.78f)
    }
    val baseTop = if (isLight) {
        surface.copy(alpha = topAlpha)
    } else {
        surfaceVariant.copy(alpha = topAlpha)
    }
    val baseBottom = if (isLight) {
        surfaceVariant.copy(alpha = bottomAlpha)
    } else {
        surface.copy(alpha = bottomAlpha)
    }

    val tokens = com.example.ui.theme.LocalTravelThemeTokens.current
    val isOrbitHud = tokens.theme == com.example.ui.theme.AppTheme.ORBIT_HUD
    val isColourOs = tokens.theme == com.example.ui.theme.AppTheme.COLOUR_OS ||
        tokens.theme == com.example.ui.theme.AppTheme.AURORA_FLOW
    val effectiveBorderWidth = if (isOrbitHud) 1.25.dp else if (isColourOs) 0.9.dp else borderWidth

    val glassTop = if (isColourOs && !isLight) {
        Color(0xFF111829).copy(alpha = 0.72f)
    } else baseTop
    val glassBottom = if (isColourOs && !isLight) {
        Color(0xFF0A0F1D).copy(alpha = 0.64f)
    } else baseBottom

    val borderBrush = if (isOrbitHud) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF7DD3FC).copy(alpha = if (isLight) 0.70f else 0.85f),
                Color(0xFF38BDF8).copy(alpha = if (isLight) 0.55f else 0.68f),
                Color(0xFF0EA5E9).copy(alpha = if (isLight) 0.45f else 0.58f)
            )
        )
    } else if (isColourOs && !isLight) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.24f),
                Color(0xFF93C5FD).copy(alpha = 0.16f),
                Color(0xFFA78BFA).copy(alpha = 0.10f)
            )
        )
    } else if (highlightBorder) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLight) 0.95f else 0.60f),
                primary.copy(alpha = 0.78f),
                secondary.copy(alpha = 0.48f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isLight) 0.92f else 0.46f),
                accent.copy(alpha = if (isLight) 0.24f else 0.26f),
                Color.White.copy(alpha = if (isLight) 0.30f else 0.12f)
            )
        )
    }

    this
        .clip(shape)
        .background(Brush.verticalGradient(listOf(glassTop, glassBottom)))
        .border(width = effectiveBorderWidth, brush = borderBrush, shape = shape)
}

/**
 * Adds tactile living spring press animation, haptic tick, and liquid ripple.
 */
@Composable
fun Modifier.alivePressable(
    onClick: () -> Unit,
    pressedScale: Float = 0.965f,
    rippleColor: Color = if (MaterialTheme.colorScheme.background.luminance() > 0.5f) {
        MaterialTheme.colorScheme.primary
    } else Color.White
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "alive_scale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = rippleColor),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
}

@Composable
fun rememberLivingShimmerPhase(durationMillis: Int = 5800): Float {
    val transition = rememberInfiniteTransition(label = "living_glass_flow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_phase"
    )
    return phase
}
