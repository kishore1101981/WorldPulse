package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.AppThemeOption

enum class BrandLogoModel {
    MODEL_1_CLASSIC_PILL,
    MODEL_2_NEON_RINGS,
    MODEL_3_PRISM_SHIELD,
    MODEL_4_KINETIC_HALO
}

/**
 * Floating Top Header Bar:
 * - App name "WorldPulse" + travelling motto ticker + seasonal event wishes
 * - Compact icon-only Home Screen Widgets button
 * - Settings icon with version pill aligned neatly underneath
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BrandHeaderBar(
    themeOption: AppThemeOption,
    isLight: Boolean = themeOption.isLight,
    isSettingsOpen: Boolean = false,
    compactLandscape: Boolean = false,
    onOpenWidgets: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onAppNameTap: () -> Unit = {},
    onVersionBadgeTap: () -> Unit = {},
    logoModel: BrandLogoModel = BrandLogoModel.MODEL_4_KINETIC_HALO,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val glassShape = RoundedCornerShape(percent = 50)
    val seasonalEvent = androidx.compose.runtime.remember { GlobalSeasonalCalendar.currentEvent() }
    val eventWish = androidx.compose.runtime.remember(seasonalEvent.id) { GlobalSeasonalCalendar.wishFor(seasonalEvent) }
    val isMono = themeOption == AppThemeOption.MONOCHROME ||
        themeOption == AppThemeOption.MINIMALIST_FLAT

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (compactLandscape) 12.dp else 16.dp,
                vertical = if (compactLandscape) 3.dp else 6.dp
            )
            .clip(glassShape)
            .background(
                if (isMono) {
                    if (isLight) Color.White.copy(alpha = 0.94f) else Color(0xFF101012).copy(alpha = 0.94f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = if (isLight) 0.82f else 0.78f)
                }
            )
            .border(
                width = if (themeOption == AppThemeOption.NEO_BRUTALISM) 2.5.dp
                else if (themeOption == AppThemeOption.ORBIT_HUD) 1.25.dp
                else if (themeOption.isGlassEffect) 1.1.dp
                else 0.9.dp,
                color = if (themeOption == AppThemeOption.NEO_BRUTALISM) {
                    if (isLight) Color.Black else Color.White
                } else if (themeOption == AppThemeOption.ORBIT_HUD) {
                    Color(0xFF38BDF8).copy(alpha = if (isLight) 0.55f else 0.72f)
                } else if (isMono) {
                    if (isLight) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.16f)
                } else if (themeOption.isGlassEffect) {
                    if (isLight) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.28f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isLight) 0.75f else 0.45f)
                },
                shape = glassShape
            )
            .testTag("brand_header_bar")
    ) {
        if (!isMono) {
            SeasonalTitleParticleOverlay(
                event = seasonalEvent,
                isLight = isLight,
                modifier = Modifier.matchParentSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 10.dp,
                    end = 10.dp,
                    top = if (compactLandscape) 4.dp else 7.dp,
                    bottom = if (compactLandscape) 4.dp else 6.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animated glowing golden orbit-jet app emblem
            val logoSize = if (compactLandscape) 36.dp else 44.dp
            GlowingWorldPulseIcon(
                size = logoSize,
                glowColor = if (isMono) MaterialTheme.colorScheme.primary else Color(0xFF38BDF8),
                accentGold = if (isMono) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f) else Color(0xFFFBBF24),
                contentDescription = "WorldPulse emblem",
                modifier = Modifier.testTag("brand_header_app_logo")
            )
            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                val titleBrush = when {
                    isMono -> null
                    themeOption == AppThemeOption.ORBIT_HUD || !isLight -> Brush.linearGradient(
                        colors = listOf(Color.White, Color(0xFF7DD3FC), Color(0xFFFDE68A))
                    )
                    else -> Brush.linearGradient(
                        colors = listOf(MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.primary)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAppNameTap()
                            }
                            .testTag("brand_title_tap_target"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val baseTitleStyle = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.7).sp,
                            fontSize = if (compactLandscape) 20.sp else 24.sp,
                            brush = titleBrush
                        )
                        if (isMono) {
                            Text(
                                text = "WorldPulse",
                                style = baseTitleStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.testTag("brand_title_worldpulse")
                            )
                        } else {
                            SeasonalBrandTitle(
                                text = "WorldPulse",
                                event = seasonalEvent,
                                style = baseTitleStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                                ornamentSize = if (compactLandscape) 14.dp else 17.dp,
                                offsetX = (-5).dp,
                                offsetY = if (compactLandscape) (-5).dp else (-7).dp,
                                textTestTag = "brand_title_worldpulse"
                            )
                        }
                    }

                    // Motto travelling like a compact bullet ticker next to the app title
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.08f else 0.14f)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (themeOption == AppThemeOption.ORBIT_HUD) Color(0xFFFBBF24)
                                    else MaterialTheme.colorScheme.primary
                                )
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "YOUR WORLD. ONE APP. • Track Live • Fly Smarter • Travel Connected • ",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compactLandscape) 8.5.sp else 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.25.sp
                            ),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.92f else 0.95f),
                            modifier = Modifier
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    velocity = 28.dp
                                )
                                .testTag("brand_motto_ticker")
                        )
                    }
                }

                if (!compactLandscape) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 1.dp)
                    ) {
                        Text(
                            text = "${seasonalEvent.label} · $eventWish",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isMono) 10.sp else 11.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = if (isMono) 0.4.sp else 0.1.sp
                            ),
                            color = if (!isMono && seasonalEvent.isFestival) {
                                MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.90f else 0.96f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.92f)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    velocity = 24.dp
                                )
                                .testTag("brand_tagline")
                        )

                        // Version pill tucked neatly alongside the subtitle
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isLight) 0.12f else 0.16f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(
                                    width = 0.7.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (isMono) 0.26f else 0.38f),
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onVersionBadgeTap()
                                }
                                .testTag("brand_version_badge")
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                    letterSpacing = 0.35.sp,
                                    lineHeight = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Widgets & Settings aligned vertically on the top right, sharing equal space
            Column(
                modifier = Modifier
                    .align(Alignment.Top)
                    .width(48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenWidgets()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("header_widgets_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Widgets,
                        contentDescription = "Home Screen Widgets",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(0.7.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                )

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSettings()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("header_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = if (isSettingsOpen) "Close Settings" else "Open Settings",
                        tint = if (isSettingsOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}
