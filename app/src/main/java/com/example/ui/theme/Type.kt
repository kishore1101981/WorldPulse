package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Bundled local Google Fonts in app/src/main/res/font/
val RobotoFlexFamily = FontFamily(Font(R.font.roboto_flex, FontWeight.Normal))
val SpaceGroteskFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val JetBrainsMonoFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
val IbmPlexMonoFamily = FontFamily(Font(R.font.ibm_plex_mono, FontWeight.Normal))
val InterFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
val PlusJakartaSansFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val PlayfairDisplayFamily = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
val PoppinsFamily = FontFamily(Font(R.font.poppins, FontWeight.Normal))
val OutfitFamily = FontFamily(Font(R.font.outfit, FontWeight.Normal))
val MontserratFamily = FontFamily(Font(R.font.montserrat, FontWeight.Normal))

enum class AppFontOption(
    val id: String,
    val label: String,
    val family: FontFamily?
) {
    DEFAULT_THEME("default_theme", "Theme Default", null),
    ROBOTO_FLEX("roboto_flex", "Roboto Flex", RobotoFlexFamily),
    INTER("inter", "Inter", InterFamily),
    SPACE_GROTESK("space_grotesk", "Space Grotesk", SpaceGroteskFamily),
    OUTFIT("outfit", "Outfit", OutfitFamily),
    MONTSERRAT("montserrat", "Montserrat", MontserratFamily),
    POPPINS("poppins", "Poppins", PoppinsFamily),
    PLUS_JAKARTA("plus_jakarta", "Plus Jakarta Sans", PlusJakartaSansFamily),
    PLAYFAIR("playfair", "Playfair Display", PlayfairDisplayFamily),
    JETBRAINS_MONO("jetbrains_mono", "JetBrains Mono", JetBrainsMonoFamily),
    IBM_PLEX_MONO("ibm_plex_mono", "IBM Plex Mono", IbmPlexMonoFamily);

    companion object {
        fun fromId(id: String?): AppFontOption =
            entries.firstOrNull { it.id == id } ?: DEFAULT_THEME
    }
}

fun applyFontOverride(base: Typography, fontOption: AppFontOption): Typography {
    val overrideFamily = fontOption.family ?: return base
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = overrideFamily),
        displayMedium = base.displayMedium.copy(fontFamily = overrideFamily),
        displaySmall = base.displaySmall.copy(fontFamily = overrideFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = overrideFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = overrideFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = overrideFamily),
        titleLarge = base.titleLarge.copy(fontFamily = overrideFamily),
        titleMedium = base.titleMedium.copy(fontFamily = overrideFamily),
        titleSmall = base.titleSmall.copy(fontFamily = overrideFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = overrideFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = overrideFamily),
        bodySmall = base.bodySmall.copy(fontFamily = overrideFamily),
        labelLarge = base.labelLarge.copy(fontFamily = overrideFamily),
        labelMedium = base.labelMedium.copy(fontFamily = overrideFamily),
        labelSmall = base.labelSmall.copy(fontFamily = overrideFamily)
    )
}

/**
 * Applies tabular numerals (`tnum`) to any TextStyle so live clocks, countdowns,
 * flight gates, and currency figures remain fixed-width without horizontal jitter.
 */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

fun AppTheme.tabularNumericStyle(
    fontSizeSp: Float = 20f,
    fontWeight: FontWeight = FontWeight.SemiBold,
    letterSpacingSp: Float = 0f
): TextStyle {
    val family = when (this) {
        AppTheme.CYBERPUNK_NEON -> JetBrainsMonoFamily
        AppTheme.RETRO_Y2K,
        AppTheme.MONOCHROME -> IbmPlexMonoFamily
        AppTheme.GLASSMORPHISM,
        AppTheme.GLASS_OBSIDIAN_SMOKE,
        AppTheme.GLASS_EMERALD_AURORA,
        AppTheme.COLOUR_OS,
        AppTheme.NEUMORPHISM,
        AppTheme.WARM_EARTHY -> PlusJakartaSansFamily
        AppTheme.GLASS_CRYSTAL_MIST,
        AppTheme.GLASS_OCEAN_ABYSS,
        AppTheme.AURORA_FLOW,
        AppTheme.ORBIT_HUD -> OutfitFamily
        AppTheme.GLASS_ROSE_QUARTZ,
        AppTheme.PASTEL_COZY,
        AppTheme.ILLUSTRATED_STORYTELLING -> PoppinsFamily
        AppTheme.GLASS_SUNSET_AMBER,
        AppTheme.NEO_BRUTALISM -> SpaceGroteskFamily
        AppTheme.EDITORIAL_MAGAZINE,
        AppTheme.OLED_DARK,
        AppTheme.MINIMALIST_FLAT,
        AppTheme.CORPORATE_FINTECH -> InterFamily
        AppTheme.MATERIAL_YOU -> RobotoFlexFamily
    }
    return TextStyle(
        fontFamily = family,
        fontWeight = fontWeight,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * 1.2f).sp,
        letterSpacing = letterSpacingSp.sp,
        fontFeatureSettings = "tnum"
    )
}

private fun buildThemeTypography(
    displayFamily: FontFamily,
    bodyFamily: FontFamily,
    monoFamily: FontFamily,
    displayWeight: FontWeight = FontWeight.SemiBold,
    headlineWeight: FontWeight = FontWeight.SemiBold,
    bodyWeight: FontWeight = FontWeight.Normal,
    expressiveDisplaySize: Float = 42f
): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = displayFamily,
        fontWeight = displayWeight,
        fontSize = expressiveDisplaySize.sp,
        lineHeight = (expressiveDisplaySize + 6f).sp,
        letterSpacing = (-0.9).sp
    ),
    displayMedium = TextStyle(
        fontFamily = displayFamily,
        fontWeight = displayWeight,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = displayFamily,
        fontWeight = headlineWeight,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = displayFamily,
        fontWeight = headlineWeight,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = bodyWeight,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = bodyWeight,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = bodyWeight,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

fun typographyForTheme(theme: AppTheme): Typography = when (theme) {
    AppTheme.MATERIAL_YOU -> buildThemeTypography(
        displayFamily = RobotoFlexFamily,
        bodyFamily = RobotoFlexFamily,
        monoFamily = RobotoFlexFamily,
        displayWeight = FontWeight.Medium,
        headlineWeight = FontWeight.Medium
    )
    AppTheme.EDITORIAL_MAGAZINE -> buildThemeTypography(
        displayFamily = PlayfairDisplayFamily,
        bodyFamily = InterFamily,
        monoFamily = InterFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.Bold,
        expressiveDisplaySize = 42f
    )
    AppTheme.CYBERPUNK_NEON -> buildThemeTypography(
        displayFamily = JetBrainsMonoFamily,
        bodyFamily = JetBrainsMonoFamily,
        monoFamily = JetBrainsMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.Bold,
        expressiveDisplaySize = 36f
    )
    AppTheme.NEO_BRUTALISM -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = SpaceGroteskFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.ExtraBold,
        headlineWeight = FontWeight.Bold,
        expressiveDisplaySize = 40f
    )
    AppTheme.RETRO_Y2K -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = InterFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.Bold,
        expressiveDisplaySize = 39f
    )
    AppTheme.MONOCHROME -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = InterFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold,
        expressiveDisplaySize = 38f
    )
    AppTheme.PASTEL_COZY,
    AppTheme.GLASS_ROSE_QUARTZ,
    AppTheme.ILLUSTRATED_STORYTELLING -> buildThemeTypography(
        displayFamily = PoppinsFamily,
        bodyFamily = PoppinsFamily,
        monoFamily = PoppinsFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.GLASS_CRYSTAL_MIST,
    AppTheme.GLASS_OCEAN_ABYSS -> buildThemeTypography(
        displayFamily = OutfitFamily,
        bodyFamily = PlusJakartaSansFamily,
        monoFamily = OutfitFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.ORBIT_HUD,
    AppTheme.AURORA_FLOW -> buildThemeTypography(
        displayFamily = OutfitFamily,
        bodyFamily = OutfitFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold,
        expressiveDisplaySize = 40f
    )
    AppTheme.GLASS_SUNSET_AMBER -> buildThemeTypography(
        displayFamily = SpaceGroteskFamily,
        bodyFamily = PlusJakartaSansFamily,
        monoFamily = IbmPlexMonoFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.GLASSMORPHISM,
    AppTheme.GLASS_OBSIDIAN_SMOKE,
    AppTheme.GLASS_EMERALD_AURORA,
    AppTheme.COLOUR_OS,
    AppTheme.NEUMORPHISM,
    AppTheme.WARM_EARTHY -> buildThemeTypography(
        displayFamily = PlusJakartaSansFamily,
        bodyFamily = PlusJakartaSansFamily,
        monoFamily = PlusJakartaSansFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
    AppTheme.OLED_DARK,
    AppTheme.MINIMALIST_FLAT,
    AppTheme.CORPORATE_FINTECH -> buildThemeTypography(
        displayFamily = InterFamily,
        bodyFamily = InterFamily,
        monoFamily = InterFamily,
        displayWeight = FontWeight.Bold,
        headlineWeight = FontWeight.SemiBold
    )
}

val QuickPocketTypography = typographyForTheme(AppTheme.MATERIAL_YOU)
