package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared silky Flow & Glow Aurora background canvas inspired by the App Updater screen:
 * - Soft drifting radial bokeh glow orbs (warm peach/coral, orchid lavender, sky blue)
 * - Three layered translucent sinusoidal aurora wave ribbons gliding gently across the screen
 * - Zero heavy textures or bitmaps — pure GPU-friendly Compose Canvas drawing
 */
@Composable
fun AuroraFlowGlowCanvas(
    primaryGlow: Color,
    secondaryGlow: Color,
    tertiaryGlow: Color,
    isLight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "aurora_flow_glow")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_flow_phase"
    )

    val orbScale = if (isLight) 0.55f else 1.0f
    val ribbonAlpha = if (isLight) 0.14f else 0.24f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Drifting glowing bokeh orb A (lower-left warm coral/peach)
        val orbA = Offset(
            x = w * (0.24f + 0.10f * sin(phase)),
            y = h * (0.64f + 0.06f * cos(phase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryGlow.copy(alpha = 0.34f * orbScale),
                    secondaryGlow.copy(alpha = 0.11f * orbScale),
                    Color.Transparent
                ),
                center = orbA,
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = orbA
        )

        // 2. Drifting glowing bokeh orb B (mid-right orchid lavender)
        val orbB = Offset(
            x = w * (0.78f + 0.08f * cos(phase + 1.4f)),
            y = h * (0.36f + 0.07f * sin(phase + 0.7f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryGlow.copy(alpha = 0.36f * orbScale),
                    tertiaryGlow.copy(alpha = 0.14f * orbScale),
                    Color.Transparent
                ),
                center = orbB,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = orbB
        )

        // 3. Soft breathing base bloom near lower horizon
        val orbC = Offset(
            x = w * (0.56f - 0.09f * sin(phase + 2.6f)),
            y = h * (0.90f + 0.04f * cos(phase * 1.2f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    tertiaryGlow.copy(alpha = 0.38f * orbScale),
                    primaryGlow.copy(alpha = 0.14f * orbScale),
                    Color.Transparent
                ),
                center = orbC,
                radius = w * 0.64f
            ),
            radius = w * 0.64f,
            center = orbC
        )

        // 4. Three layered flowing aurora light ribbons gliding smoothly across sections
        val ribbonConfigs = listOf(
            Triple(0.28f, 0.055f, 0f) to primaryGlow,
            Triple(0.54f, 0.068f, 1.9f) to tertiaryGlow,
            Triple(0.78f, 0.048f, 3.6f) to secondaryGlow
        )
        ribbonConfigs.forEachIndexed { idx, (params, color) ->
            val (yFrac, ampFrac, phaseShift) = params
            val baseY = h * yFrac
            val amp = h * ampFrac
            val path = Path()
            val fillPath = Path()
            val steps = 28
            for (i in 0..steps) {
                val u = i.toFloat() / steps
                val x = u * w
                val y = baseY +
                    sin(u * PI.toFloat() * (1.8f + idx * 0.35f) + phase + phaseShift) * amp +
                    cos(u * PI.toFloat() * 1.2f - phase * 0.7f + idx) * (amp * 0.38f)
                if (i == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(w, h)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = ribbonAlpha * 0.42f),
                        Color.Transparent
                    ),
                    startY = baseY - amp,
                    endY = (baseY + h * 0.24f).coerceAtMost(h)
                )
            )
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        color.copy(alpha = ribbonAlpha),
                        Color.White.copy(alpha = ribbonAlpha * 0.7f),
                        color.copy(alpha = ribbonAlpha * 0.75f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = (1.6f + idx * 0.35f).dp.toPx())
            )
        }
    }
}

/**
 * Shared animated Flow & Glow background applied to every section of WorldPulse.
 * Glass themes render rich flowing aurora ribbons and soft bokeh orbs in their palette;
 * other themes receive a subtle tinted flow wash so every screen shares a unified, calm glow.
 */
@Composable
fun ThemeAnimatedBackdrop(
    themeOption: AppTheme,
    isLightOverride: Boolean = themeOption.isLight,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val baseGradient = when (themeOption) {
        AppTheme.AURORA_FLOW -> Brush.verticalGradient(
            colors = if (isLightOverride) {
                listOf(Color(0xFFEEF2FC), Color(0xFFF3EEFA), Color(0xFFFDF2EC))
            } else {
                listOf(Color(0xFF070B18), Color(0xFF10132C), Color(0xFF191436))
            }
        )
        AppTheme.COLOUR_OS -> Brush.verticalGradient(
            colors = if (isLightOverride) {
                listOf(Color(0xFFF3F1FA), Color(0xFFEDE8F8), Color(0xFFFBF1EC))
            } else {
                listOf(Color(0xFF0A0D1B), Color(0xFF13112B), Color(0xFF1B1536))
            }
        )
        AppTheme.ORBIT_HUD -> Brush.verticalGradient(
            colors = if (isLightOverride) {
                listOf(Color(0xFFEFF6FF), bgColor, Color(0xFFDBEAFE))
            } else {
                listOf(Color(0xFF020713), bgColor, Color(0xFF072347))
            }
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                bgColor,
                bgColor,
                themeOption.nebulaGlowA.copy(alpha = if (isLightOverride) 0.08f else 0.16f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseGradient)
    ) {
        AuroraFlowGlowCanvas(
            primaryGlow = themeOption.nebulaGlowA,
            secondaryGlow = themeOption.nebulaGlowB,
            tertiaryGlow = themeOption.nebulaGlowC,
            isLight = isLightOverride
        )
    }
}
