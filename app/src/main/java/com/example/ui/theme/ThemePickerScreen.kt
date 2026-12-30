package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Standalone full-screen wrapper for [ThemePickerPreviewSection].
 */
@Composable
fun ThemePickerScreen(
    selectedTheme: AppTheme,
    appearanceMode: AppearanceMode,
    onSelectTheme: (AppTheme) -> Unit,
    onPickRandomTheme: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .testTag("theme_picker_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ThemePickerPreviewSection(
                selectedTheme = selectedTheme,
                appearanceMode = appearanceMode,
                onSelectTheme = onSelectTheme,
                onPickRandomTheme = onPickRandomTheme,
                onSelectAppearanceMode = onSelectAppearanceMode
            )
        }
    }
}

/**
 * Simplified theme & display mode picker:
 * - Compact active theme header with a small typography & color preview on the right
 * - Random Theme button
 * - All 7 display modes
 * - Full 21-theme deduplicated collection (including 9 Glass Effect packs)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemePickerPreviewSection(
    selectedTheme: AppTheme,
    appearanceMode: AppearanceMode,
    onSelectTheme: (AppTheme) -> Unit,
    onPickRandomTheme: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tokens = LocalTravelThemeTokens.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Small Right-Side Active Typography & Color Preview + Random Theme button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = "Themes",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedTheme.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${selectedTheme.fontSummary} · ${appearanceMode.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Compact typography + color preview badge on the right
            SmallThemePreviewBadge(
                theme = selectedTheme,
                modifier = Modifier.testTag("theme_live_preview_stage")
            )
        }

        // Compact Random Theme button + theme count indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Display Mode",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = tokens.pillShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(tokens.pillShape)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f), tokens.pillShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPickRandomTheme()
                    }
                    .testTag("settings_random_theme_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Casino,
                        contentDescription = "Pick random theme",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Random Theme",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // All 7 Display Modes
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("appearance_mode_group"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppearanceMode.entries.forEach { mode ->
                val active = appearanceMode == mode
                Surface(
                    shape = tokens.pillShape,
                    color = if (active) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.70f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(tokens.pillShape)
                        .border(
                            width = if (active) 1.dp else 0.6.dp,
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = tokens.pillShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectAppearanceMode(mode)
                        }
                        .testTag("appearance_mode_${mode.id}")
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Glass Themes (${AppTheme.eyeSafeGlassThemes.size} Eye-Safe Packs)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )

        // Vertical scrollable list of calm glass effect themes only (ColourOS first)
        val orderedThemes = remember {
            AppTheme.eyeSafeGlassThemes
        }
        val themeListScrollState = rememberScrollState()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp, max = 336.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.28f))
                .border(
                    0.75.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                    RoundedCornerShape(16.dp)
                )
                .padding(start = 6.dp, top = 6.dp, bottom = 6.dp, end = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(themeListScrollState)
                    .padding(end = 12.dp)
                    .testTag("theme_compact_grid"),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                orderedThemes.forEach { theme ->
                    val isSelected = theme == selectedTheme
                    ThemeSelectorRow(
                        theme = theme,
                        isSelected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTheme(theme)
                        }
                    )
                }
            }

            // Visible interactive scrollbar track & proportional thumb on right edge
            val viewportPx = themeListScrollState.viewportSize.toFloat().coerceAtLeast(1f)
            val maxScrollPx = themeListScrollState.maxValue.toFloat()
            if (maxScrollPx > 0f) {
                val trackHeightDp = (maxHeight - 12.dp).coerceAtLeast(120.dp)
                val fractionVisible = (viewportPx / (viewportPx + maxScrollPx)).coerceIn(0.14f, 0.85f)
                val thumbHeightDp = (trackHeightDp * fractionVisible).coerceAtLeast(28.dp)
                val scrollableTrackDp = (trackHeightDp - thumbHeightDp).coerceAtLeast(0.dp)
                val scrollProgress = (themeListScrollState.value.toFloat() / maxScrollPx).coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 2.dp, top = 4.dp, bottom = 4.dp)
                        .width(5.dp)
                        .height(trackHeightDp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                        .testTag("theme_list_scrollbar")
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = scrollableTrackDp * scrollProgress)
                            .fillMaxWidth()
                            .height(thumbHeightDp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.88f))
                    )
                }
            }
        }
    }
}

/**
 * Small right-side preview swatch focusing strictly on typography ("Aa") and theme colors.
 */
@Composable
private fun SmallThemePreviewBadge(
    theme: AppTheme,
    modifier: Modifier = Modifier
) {
    val typo = remember(theme) { typographyForTheme(theme) }
    val textColor = if (theme.swatchBg.luminance() > 0.5f) Color(0xFF111827) else Color(0xFFF8FAFC)
    val borderStroke = if (theme == AppTheme.NEO_BRUTALISM) 2.2.dp else if (theme.isGlassEffect) 1.2.dp else 0.9.dp
    val borderCol = when {
        theme == AppTheme.NEO_BRUTALISM -> Color.Black
        theme == AppTheme.ORBIT_HUD -> Color(0xFF38BDF8).copy(alpha = 0.85f)
        theme.isGlassEffect -> Color.White.copy(alpha = 0.55f)
        else -> theme.swatchPrimary.copy(alpha = 0.55f)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(theme.swatchBg)
            .border(borderStroke, borderCol, RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Aa",
            style = typo.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            ),
            color = textColor,
            maxLines = 1
        )
        Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(theme.swatchPrimary)
                    .border(0.6.dp, textColor.copy(alpha = 0.35f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(theme.swatchSecondary)
                    .border(0.6.dp, textColor.copy(alpha = 0.35f), CircleShape)
            )
        }
    }
}

@Composable
private fun ThemeSelectorRow(
    theme: AppTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTravelThemeTokens.current
    val rowShape = RoundedCornerShape(14.dp)
    val bg = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    val borderCol = if (isSelected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)

    Surface(
        shape = rowShape,
        color = bg,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(rowShape)
            .border(
                width = if (isSelected) 1.5.dp else 0.75.dp,
                color = borderCol,
                shape = rowShape
            )
            .clickable(onClick = onClick)
            .testTag("theme_option_${theme.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "${theme.displayName} active",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = theme.displayName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (theme == AppTheme.AURORA_FLOW) {
                            Text(
                                text = "FLOW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = Color(0xFF93C5FD),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(Color(0xFF111829))
                                    .border(0.6.dp, Color(0xFFA78BFA).copy(alpha = 0.65f), RoundedCornerShape(percent = 50))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        } else if (theme == AppTheme.COLOUR_OS) {
                            Text(
                                text = "DEFAULT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = Color(0xFF5B9BFF),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(Color(0xFF141A28))
                                    .border(0.6.dp, Color(0xFF5B9BFF).copy(alpha = 0.6f), RoundedCornerShape(percent = 50))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        } else if (theme == AppTheme.ORBIT_HUD) {
                            Text(
                                text = "HUD",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = Color(0xFFFBBF24),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(Color(0xFF0B2545))
                                    .border(0.6.dp, Color(0xFF38BDF8).copy(alpha = 0.65f), RoundedCornerShape(percent = 50))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        } else if (theme.isGlassEffect) {
                            Text(
                                text = "GLASS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                    .border(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(percent = 50))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = theme.fontSummary,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Small typography & color preview on the right
            SmallThemePreviewBadge(theme = theme)
        }
    }
}
