package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class GlanceThemeTokens(
    val containerColor: Color,
    val accentColor: Color,
    val onContainerColor: Color,
    val cornerRadiusDp: Int
)

/**
 * Theme-specific design tokens exposed via [LocalTravelThemeTokens].
 * Tuned distinctly for each of the 21 WorldPulse themes (including 9 Glass Effect packs).
 */
@Immutable
data class TravelThemeTokens(
    val theme: AppTheme,
    val isDark: Boolean,
    val isGlassEffect: Boolean,
    val cardCornerRadius: Dp,
    val cardShape: Shape,
    val pillShape: Shape,
    val chipShape: Shape,
    val tonalElevation: Dp,
    val shadowElevation: Dp,
    val borderWidth: Dp,
    val borderColor: Color,
    val dividerColor: Color,
    val motifBadge: String,
    val hasCenterSplitFlaps: Boolean,
    val hasPerforatedTicketEdge: Boolean,
    val hasGoldHairlineDividers: Boolean,
    val hasPassportStampBadges: Boolean,
    val hasGlowingArcs: Boolean,
    val isTonalNoShadow: Boolean,
    val usesPillNavBar: Boolean,
    val flightAccent: Color,
    val timeAccent: Color,
    val currencyAccent: Color,
    val sunriseGradient: List<Color>,
    val daylightGradient: List<Color>,
    val duskGradient: List<Color>,
    val nightGradient: List<Color>,
    val glanceTokens: GlanceThemeTokens
)

val LocalTravelThemeTokens = staticCompositionLocalOf {
    resolveThemeTokens(
        theme = AppTheme.MATERIAL_YOU,
        isDark = false,
        colorScheme = GeminiLightColorScheme
    )
}

fun shapesForTheme(theme: AppTheme): Shapes = when (theme) {
    AppTheme.NEO_BRUTALISM -> Shapes(
        small = RoundedCornerShape(6.dp),
        medium = RoundedCornerShape(10.dp),
        large = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(16.dp)
    )
    AppTheme.CORPORATE_FINTECH,
    AppTheme.EDITORIAL_MAGAZINE -> Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(18.dp),
        extraLarge = RoundedCornerShape(22.dp)
    )
    AppTheme.CYBERPUNK_NEON,
    AppTheme.RETRO_Y2K -> Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(18.dp),
        extraLarge = RoundedCornerShape(22.dp)
    )
    AppTheme.PASTEL_COZY,
    AppTheme.ILLUSTRATED_STORYTELLING,
    AppTheme.WARM_EARTHY,
    AppTheme.MATERIAL_YOU -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    else -> Shapes(
        small = RoundedCornerShape(percent = 50),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )
}

fun resolveThemeTokens(
    theme: AppTheme,
    isDark: Boolean,
    colorScheme: ColorScheme
): TravelThemeTokens {
    val cardRadius = when (theme) {
        AppTheme.MATERIAL_YOU,
        AppTheme.PASTEL_COZY,
        AppTheme.ILLUSTRATED_STORYTELLING,
        AppTheme.WARM_EARTHY,
        AppTheme.GLASSMORPHISM,
        AppTheme.GLASS_CRYSTAL_MIST,
        AppTheme.GLASS_OBSIDIAN_SMOKE,
        AppTheme.GLASS_OCEAN_ABYSS,
        AppTheme.GLASS_ROSE_QUARTZ,
        AppTheme.GLASS_EMERALD_AURORA,
        AppTheme.GLASS_SUNSET_AMBER -> 24.dp
        AppTheme.COLOUR_OS,
        AppTheme.AURORA_FLOW -> 26.dp
        AppTheme.NEUMORPHISM,
        AppTheme.MINIMALIST_FLAT,
        AppTheme.OLED_DARK -> 20.dp
        AppTheme.ORBIT_HUD -> 22.dp
        AppTheme.EDITORIAL_MAGAZINE,
        AppTheme.CORPORATE_FINTECH,
        AppTheme.MONOCHROME -> 16.dp
        AppTheme.CYBERPUNK_NEON,
        AppTheme.RETRO_Y2K -> 14.dp
        AppTheme.NEO_BRUTALISM -> 8.dp
    }

    val chipShape = when (theme) {
        AppTheme.NEO_BRUTALISM -> RoundedCornerShape(6.dp)
        AppTheme.ORBIT_HUD -> RoundedCornerShape(12.dp)
        AppTheme.CYBERPUNK_NEON,
        AppTheme.RETRO_Y2K -> RoundedCornerShape(10.dp)
        AppTheme.EDITORIAL_MAGAZINE,
        AppTheme.CORPORATE_FINTECH -> RoundedCornerShape(10.dp)
        else -> RoundedCornerShape(percent = 50)
    }

    val borderWidth = when (theme) {
        AppTheme.NEO_BRUTALISM -> 3.dp
        AppTheme.ORBIT_HUD -> 1.25.dp
        AppTheme.CYBERPUNK_NEON,
        AppTheme.RETRO_Y2K -> 1.2.dp
        AppTheme.GLASSMORPHISM,
        AppTheme.GLASS_CRYSTAL_MIST,
        AppTheme.GLASS_OBSIDIAN_SMOKE,
        AppTheme.GLASS_OCEAN_ABYSS,
        AppTheme.GLASS_ROSE_QUARTZ,
        AppTheme.GLASS_EMERALD_AURORA,
        AppTheme.GLASS_SUNSET_AMBER,
        AppTheme.COLOUR_OS,
        AppTheme.AURORA_FLOW,
        AppTheme.MONOCHROME -> 1.05.dp
        AppTheme.MINIMALIST_FLAT -> 0.75.dp
        else -> 0.85.dp
    }

    val borderColor = when {
        theme == AppTheme.NEO_BRUTALISM -> if (isDark) colorScheme.primary else Color.Black
        theme == AppTheme.ORBIT_HUD -> Color(0xFF38BDF8).copy(alpha = if (isDark) 0.72f else 0.50f)
        theme == AppTheme.CYBERPUNK_NEON -> colorScheme.primary.copy(alpha = if (isDark) 0.58f else 0.42f)
        theme == AppTheme.RETRO_Y2K -> colorScheme.secondary.copy(alpha = 0.50f)
        theme.isGlassEffect -> if (isDark) Color.White.copy(alpha = 0.24f) else colorScheme.primary.copy(alpha = 0.28f)
        theme == AppTheme.MONOCHROME -> if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.14f)
        else -> colorScheme.outlineVariant.copy(alpha = if (isDark) 0.65f else 0.80f)
    }

    val dividerColor = when (theme) {
        AppTheme.MINIMALIST_FLAT -> colorScheme.outlineVariant
        AppTheme.MONOCHROME -> if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
        else -> colorScheme.outlineVariant.copy(alpha = 0.65f)
    }

    val isMono = theme == AppTheme.MONOCHROME || theme == AppTheme.MINIMALIST_FLAT
    val sunriseGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF141416), Color(0xFF1E1E22)) else listOf(Color(0xFFFFFFFF), Color(0xFFECECF0))
    } else if (isDark) {
        listOf(colorScheme.surface, Color(0xFF281F18).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFFFF8EC), Color(0xFFFCE9CF))
    }
    val daylightGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF141416), Color(0xFF232327)) else listOf(Color(0xFFFFFFFF), Color(0xFFE7E7EE))
    } else if (isDark) {
        listOf(colorScheme.surface, Color(0xFF152538).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFF2F8FF), Color(0xFFE0EEFD))
    }
    val duskGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF121214), Color(0xFF1C1C20)) else listOf(Color(0xFFFAFAFC), Color(0xFFE4E4EA))
    } else if (isDark) {
        listOf(colorScheme.surface, Color(0xFF281B33).copy(alpha = 0.90f))
    } else {
        listOf(Color(0xFFFDF2F4), Color(0xFFF2E2EC))
    }
    val nightGradient = if (isMono) {
        if (isDark) listOf(Color(0xFF0C0C0E), Color(0xFF18181B)) else listOf(Color(0xFFF4F4F7), Color(0xFFDCDCE4))
    } else if (isDark) {
        listOf(colorScheme.surface, Color(0xFF0D1422).copy(alpha = 0.95f))
    } else {
        listOf(Color(0xFFEEF2F9), Color(0xFFDDE5F2))
    }

    val tonalElevation = when (theme) {
        AppTheme.MATERIAL_YOU,
        AppTheme.ILLUSTRATED_STORYTELLING,
        AppTheme.CORPORATE_FINTECH -> 2.dp
        AppTheme.NEUMORPHISM,
        AppTheme.PASTEL_COZY,
        AppTheme.WARM_EARTHY -> 1.dp
        else -> 0.dp
    }

    val shadowElevation = when {
        theme == AppTheme.NEUMORPHISM || theme.isGlassEffect -> 3.dp
        theme == AppTheme.NEO_BRUTALISM -> 4.dp
        theme == AppTheme.ILLUSTRATED_STORYTELLING -> 2.dp
        else -> 0.dp
    }

    return TravelThemeTokens(
        theme = theme,
        isDark = isDark,
        isGlassEffect = theme.isGlassEffect,
        cardCornerRadius = cardRadius,
        cardShape = RoundedCornerShape(cardRadius),
        pillShape = RoundedCornerShape(percent = 50),
        chipShape = chipShape,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        borderWidth = borderWidth,
        borderColor = borderColor,
        dividerColor = dividerColor,
        motifBadge = theme.shortTag,
        hasCenterSplitFlaps = theme == AppTheme.RETRO_Y2K,
        hasPerforatedTicketEdge = theme == AppTheme.EDITORIAL_MAGAZINE || theme == AppTheme.MONOCHROME,
        hasGoldHairlineDividers = theme == AppTheme.EDITORIAL_MAGAZINE,
        hasPassportStampBadges = theme == AppTheme.PASTEL_COZY || theme == AppTheme.WARM_EARTHY || theme == AppTheme.ILLUSTRATED_STORYTELLING,
        hasGlowingArcs = theme == AppTheme.CYBERPUNK_NEON || theme == AppTheme.OLED_DARK || theme.isGlassEffect,
        isTonalNoShadow = theme == AppTheme.MINIMALIST_FLAT || theme == AppTheme.MONOCHROME,
        usesPillNavBar = true,
        flightAccent = colorScheme.primary,
        timeAccent = colorScheme.tertiary,
        currencyAccent = colorScheme.secondary,
        sunriseGradient = sunriseGradient,
        daylightGradient = daylightGradient,
        duskGradient = duskGradient,
        nightGradient = nightGradient,
        glanceTokens = GlanceThemeTokens(
            containerColor = colorScheme.surfaceContainerHigh,
            accentColor = colorScheme.primary,
            onContainerColor = colorScheme.onSurface,
            cornerRadiusDp = cardRadius.value.toInt()
        )
    )
}
