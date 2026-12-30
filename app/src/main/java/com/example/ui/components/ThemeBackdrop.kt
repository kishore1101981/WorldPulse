package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AppTheme

/**
 * Clean, zero-noise background surface matching the active WorldPulse theme.
 * All heavy animated wallpapers, stars, aurora waves, and background image overlays
 * have been removed for clarity and battery efficiency. Only the pitch-black AMOLED
 * theme stays pure black; Interactive 3D & Retro Neon apply a subtle static depth tint.
 */
@Composable
fun ThemeAnimatedBackdrop(
    themeOption: AppTheme,
    isLightOverride: Boolean = themeOption.isLight,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val hasMeshGradient = themeOption.isGlassEffect
    val hasSubtleDepth = themeOption == AppTheme.CYBERPUNK_NEON ||
        themeOption == AppTheme.RETRO_Y2K

    when {
        themeOption == AppTheme.COLOUR_OS -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isLightOverride) {
                                listOf(Color(0xFFF3F1FA), Color(0xFFEDE8F8), Color(0xFFFBF1EC))
                            } else {
                                listOf(Color(0xFF0A0D1B), Color(0xFF13112B), Color(0xFF1B1536))
                            }
                        )
                    )
                    // Soft warm peach-coral bokeh orb (like the lower-left glow in ColourOS)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFD9846B).copy(alpha = if (isLightOverride) 0.24f else 0.34f),
                                Color(0xFFA8556F).copy(alpha = if (isLightOverride) 0.12f else 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(260f, 1520f),
                            radius = 760f
                        )
                    )
                    // Luminous lavender-orchid sweep orb
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF8B7AE6).copy(alpha = if (isLightOverride) 0.22f else 0.32f),
                                Color(0xFF5B9BFF).copy(alpha = if (isLightOverride) 0.10f else 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(860f, 1780f),
                            radius = 900f
                        )
                    )
                    // Subtle upper cool twilight veil so header remains crisp and easy on the eyes
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF3B82F6).copy(alpha = if (isLightOverride) 0.10f else 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(540f, 220f),
                            radius = 780f
                        )
                    )
            )
        }
        themeOption == AppTheme.ORBIT_HUD -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF020713),
                                bgColor,
                                Color(0xFF072347).copy(alpha = if (isLightOverride) 0.20f else 0.72f)
                            )
                        )
                    )
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = if (isLightOverride) 0.14f else 0.28f),
                                Color(0xFF1D4ED8).copy(alpha = if (isLightOverride) 0.06f else 0.16f),
                                Color.Transparent
                            ),
                            center = androidx.compose.ui.geometry.Offset(540f, 1950f),
                            radius = 1200f
                        )
                    )
            )
        }
        hasMeshGradient -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                themeOption.nebulaGlowA.copy(alpha = if (isLightOverride) 0.14f else 0.24f),
                                bgColor.copy(alpha = 0.0f),
                                themeOption.nebulaGlowB.copy(alpha = if (isLightOverride) 0.12f else 0.20f)
                            )
                        )
                    )
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                themeOption.nebulaGlowC.copy(alpha = if (isLightOverride) 0.10f else 0.16f),
                                bgColor.copy(alpha = 0.0f)
                            )
                        )
                    )
            )
        }
        hasSubtleDepth -> {
            val topTint = themeOption.swatchPrimary.copy(alpha = if (isLightOverride) 0.06f else 0.14f)
            val bottomTint = themeOption.swatchSecondary.copy(alpha = if (isLightOverride) 0.05f else 0.10f)
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(topTint, bgColor, bottomTint)
                        )
                    )
            )
        }
        else -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(bgColor)
            )
        }
    }
}
