package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private const val THEME_TRANSITION_MS = 320

@Composable
private fun animateThemeColor(target: Color, label: String): Color =
    animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = THEME_TRANSITION_MS),
        label = label
    ).value

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme = target.copy(
    primary = animateThemeColor(target.primary, "primary"),
    onPrimary = animateThemeColor(target.onPrimary, "onPrimary"),
    primaryContainer = animateThemeColor(target.primaryContainer, "primaryContainer"),
    onPrimaryContainer = animateThemeColor(target.onPrimaryContainer, "onPrimaryContainer"),
    secondary = animateThemeColor(target.secondary, "secondary"),
    onSecondary = animateThemeColor(target.onSecondary, "onSecondary"),
    secondaryContainer = animateThemeColor(target.secondaryContainer, "secondaryContainer"),
    onSecondaryContainer = animateThemeColor(target.onSecondaryContainer, "onSecondaryContainer"),
    tertiary = animateThemeColor(target.tertiary, "tertiary"),
    onTertiary = animateThemeColor(target.onTertiary, "onTertiary"),
    background = animateThemeColor(target.background, "background"),
    onBackground = animateThemeColor(target.onBackground, "onBackground"),
    surface = animateThemeColor(target.surface, "surface"),
    onSurface = animateThemeColor(target.onSurface, "onSurface"),
    surfaceVariant = animateThemeColor(target.surfaceVariant, "surfaceVariant"),
    onSurfaceVariant = animateThemeColor(target.onSurfaceVariant, "onSurfaceVariant"),
    surfaceContainerHigh = animateThemeColor(target.surfaceContainerHigh, "surfaceContainerHigh"),
    outline = animateThemeColor(target.outline, "outline"),
    outlineVariant = animateThemeColor(target.outlineVariant, "outlineVariant")
)

@Composable
fun TravelAppTheme(
    theme: AppTheme = AppTheme.MATERIAL_YOU,
    darkTheme: Boolean = isSystemInDarkTheme(),
    appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    fontOption: AppFontOption = AppFontOption.DEFAULT_THEME,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = resolveColorScheme(
        theme = theme,
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        context = context
    )
    val targetScheme = applyAppearanceMode(baseScheme, appearanceMode)
    val animatedScheme = animatedColorScheme(targetScheme)
    val rawTokens = resolveThemeTokens(
        theme = theme,
        isDark = darkTheme,
        colorScheme = animatedScheme
    )
    val animatedTokens = rawTokens.copy(
        borderColor = animateThemeColor(rawTokens.borderColor, "borderColor"),
        dividerColor = animateThemeColor(rawTokens.dividerColor, "dividerColor"),
        flightAccent = animateThemeColor(rawTokens.flightAccent, "flightAccent"),
        timeAccent = animateThemeColor(rawTokens.timeAccent, "timeAccent"),
        currencyAccent = animateThemeColor(rawTokens.currencyAccent, "currencyAccent")
    )
    val resolvedTypography = applyFontOverride(typographyForTheme(theme), fontOption)

    CompositionLocalProvider(LocalTravelThemeTokens provides animatedTokens) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = resolvedTypography,
            shapes = shapesForTheme(theme),
            content = content
        )
    }
}

@Composable
fun QuickPocketTheme(
    themeOption: AppTheme = AppTheme.MATERIAL_YOU,
    useLightMode: Boolean = themeOption.isLight,
    appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    fontOption: AppFontOption = AppFontOption.DEFAULT_THEME,
    content: @Composable () -> Unit
) {
    TravelAppTheme(
        theme = themeOption,
        darkTheme = !useLightMode,
        appearanceMode = appearanceMode,
        fontOption = fontOption,
        dynamicColor = themeOption == AppTheme.MATERIAL_YOU,
        content = content
    )
}
