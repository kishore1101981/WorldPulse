package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.travelThemeDataStore by preferencesDataStore(name = "travel_theme_prefs")

enum class AppearanceMode(val id: String, val label: String) {
    SYSTEM("system", "Follow Phone Settings"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    OLED_DARK("oled_dark", "OLED Dark"),
    PITCH_BLACK("pitch_black", "Pitch Black"),
    HALF_LIGHT("half_light", "Half Light"),
    WARM_LIGHT("warm_light", "Warm Light");

    val isDarkOverride: Boolean?
        get() = when (this) {
            SYSTEM -> null
            LIGHT, HALF_LIGHT, WARM_LIGHT -> false
            DARK, OLED_DARK, PITCH_BLACK -> true
        }

    companion object {
        fun fromId(id: String?): AppearanceMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
    }
}

/**
 * 21 curated, deduplicated WorldPulse themes including 9 Glass Effect packs.
 */
enum class AppTheme(
    val id: String,
    val displayName: String,
    val shortTag: String,
    val subtitle: String,
    val fontSummary: String,
    val isLight: Boolean,
    val isDarkPreferred: Boolean,
    val isGlassEffect: Boolean,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchBg: Color,
    val logoLetterColor: Color,
    val logoAccentColor: Color,
    val nebulaGlowA: Color,
    val nebulaGlowB: Color,
    val nebulaGlowC: Color
) {
    MATERIAL_YOU(
        id = "material_you",
        displayName = "Material You",
        shortTag = "M3 SAGE",
        subtitle = "Sage dynamic colors, 24dp cards & pill navigation",
        fontSummary = "Roboto Flex",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF3E6A52),
        swatchSecondary = Color(0xFF5D7A68),
        swatchBg = Color(0xFFF3F6F2),
        logoLetterColor = Color(0xFF19211C),
        logoAccentColor = Color(0xFF3E6A52),
        nebulaGlowA = Color(0xFF4C8063),
        nebulaGlowB = Color(0xFF7CA48C),
        nebulaGlowC = Color(0xFFB5CCBC)
    ),
    OLED_DARK(
        id = "oled_dark",
        displayName = "OLED Dark Mode",
        shortTag = "OLED",
        subtitle = "Pitch-black #000000, #121212 cards & electric blue",
        fontSummary = "Inter",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF2979FF),
        swatchSecondary = Color(0xFF60A5FA),
        swatchBg = Color(0xFF000000),
        logoLetterColor = Color(0xFFFFFFFF),
        logoAccentColor = Color(0xFF2979FF),
        nebulaGlowA = Color(0xFF2979FF),
        nebulaGlowB = Color(0xFF00B0FF),
        nebulaGlowC = Color(0xFF1E3A8A)
    ),
    MINIMALIST_FLAT(
        id = "minimalist_flat",
        displayName = "Minimalist Flat",
        shortTag = "FLAT",
        subtitle = "Clean white, generous whitespace, thin dividers, no shadows",
        fontSummary = "Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF18181B),
        swatchSecondary = Color(0xFF64748B),
        swatchBg = Color(0xFFFFFFFF),
        logoLetterColor = Color(0xFF09090B),
        logoAccentColor = Color(0xFF18181B),
        nebulaGlowA = Color(0xFFE2E8F0),
        nebulaGlowB = Color(0xFFCBD5E1),
        nebulaGlowC = Color(0xFF94A3B8)
    ),
    GLASSMORPHISM(
        id = "glassmorphism",
        displayName = "Glassmorphism",
        shortTag = "GLASS",
        subtitle = "Frosted translucent cards & vibrant mesh gradients",
        fontSummary = "Plus Jakarta Sans",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF60A5FA),
        swatchSecondary = Color(0xFFC084FC),
        swatchBg = Color(0xFF0F172A),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF60A5FA),
        nebulaGlowA = Color(0xFF3B82F6),
        nebulaGlowB = Color(0xFFA855F7),
        nebulaGlowC = Color(0xFF2DD4BF)
    ),
    NEUMORPHISM(
        id = "neumorphism",
        displayName = "Neumorphism",
        shortTag = "SOFT UI",
        subtitle = "Matte gray #E0E5EC with soft extruded surfaces",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF4F6D9A),
        swatchSecondary = Color(0xFF7B93B5),
        swatchBg = Color(0xFFE0E5EC),
        logoLetterColor = Color(0xFF2D3748),
        logoAccentColor = Color(0xFF4F6D9A),
        nebulaGlowA = Color(0xFFFFFFFF),
        nebulaGlowB = Color(0xFFA3B1C6),
        nebulaGlowC = Color(0xFFCBD5E1)
    ),
    EDITORIAL_MAGAZINE(
        id = "editorial_magazine",
        displayName = "Editorial / Magazine",
        shortTag = "SERIF",
        subtitle = "Warm paper #FAF8F5, serif headlines & clean body text",
        fontSummary = "Playfair Display · Inter",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF8B3A2B),
        swatchSecondary = Color(0xFF2C2A29),
        swatchBg = Color(0xFFFAF8F5),
        logoLetterColor = Color(0xFF1F1D1B),
        logoAccentColor = Color(0xFF8B3A2B),
        nebulaGlowA = Color(0xFF8B3A2B),
        nebulaGlowB = Color(0xFFD9C5B2),
        nebulaGlowC = Color(0xFFEFE9E0)
    ),
    NEO_BRUTALISM(
        id = "neo_brutalism",
        displayName = "Neo-Brutalism",
        shortTag = "BRUTAL",
        subtitle = "Bright yellow & pink, 3dp black borders & bold type",
        fontSummary = "Space Grotesk",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFFF3E9D),
        swatchSecondary = Color(0xFFFFE600),
        swatchBg = Color(0xFFFFFBE6),
        logoLetterColor = Color(0xFF000000),
        logoAccentColor = Color(0xFFFF3E9D),
        nebulaGlowA = Color(0xFFFFE600),
        nebulaGlowB = Color(0xFFFF3E9D),
        nebulaGlowC = Color(0xFF000000)
    ),
    WARM_EARTHY(
        id = "warm_earthy",
        displayName = "Warm Earthy",
        shortTag = "EARTHY",
        subtitle = "Sand, terracotta & sage green with soft rounded cards",
        fontSummary = "Plus Jakarta Sans",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFC06040),
        swatchSecondary = Color(0xFF6B8568),
        swatchBg = Color(0xFFF6EFE6),
        logoLetterColor = Color(0xFF2D221B),
        logoAccentColor = Color(0xFFC06040),
        nebulaGlowA = Color(0xFFC06040),
        nebulaGlowB = Color(0xFF6B8568),
        nebulaGlowC = Color(0xFFDAB894)
    ),
    CYBERPUNK_NEON(
        id = "cyberpunk_neon",
        displayName = "Cyberpunk / Neon",
        shortTag = "CYBER",
        subtitle = "Midnight backdrop, cyan & magenta glow, monospace type",
        fontSummary = "JetBrains Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF00F0FF),
        swatchSecondary = Color(0xFFFF00C8),
        swatchBg = Color(0xFF0A0618),
        logoLetterColor = Color(0xFFF5F3FF),
        logoAccentColor = Color(0xFF00F0FF),
        nebulaGlowA = Color(0xFF00F0FF),
        nebulaGlowB = Color(0xFFFF00C8),
        nebulaGlowC = Color(0xFF7000FF)
    ),
    PASTEL_COZY(
        id = "pastel_cozy",
        displayName = "Pastel / Cozy",
        shortTag = "COZY",
        subtitle = "Soft lavender, peach & mint on creamy white",
        fontSummary = "Poppins",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF9F7AEA),
        swatchSecondary = Color(0xFFF6AD8F),
        swatchBg = Color(0xFFFFFBF7),
        logoLetterColor = Color(0xFF342E42),
        logoAccentColor = Color(0xFF9F7AEA),
        nebulaGlowA = Color(0xFFD6BCFA),
        nebulaGlowB = Color(0xFFFED7AA),
        nebulaGlowC = Color(0xFFA7F3D0)
    ),
    CORPORATE_FINTECH(
        id = "corporate_fintech",
        displayName = "Corporate / Fintech",
        shortTag = "FINTECH",
        subtitle = "Light slate, navy headers, crisp cards & tabular numbers",
        fontSummary = "Inter · Tabular",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFF0F2B5B),
        swatchSecondary = Color(0xFF0D9488),
        swatchBg = Color(0xFFF1F5F9),
        logoLetterColor = Color(0xFF0F172A),
        logoAccentColor = Color(0xFF0F2B5B),
        nebulaGlowA = Color(0xFF0F2B5B),
        nebulaGlowB = Color(0xFF0D9488),
        nebulaGlowC = Color(0xFF94A3B8)
    ),
    RETRO_Y2K(
        id = "retro_y2k",
        displayName = "Retro / Y2K",
        shortTag = "Y2K",
        subtitle = "Metallic chrome feel, glossy highlights & lime accents",
        fontSummary = "Space Grotesk · IBM Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFFA3E635),
        swatchSecondary = Color(0xFFCBD5E1),
        swatchBg = Color(0xFF1A1E26),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFFA3E635),
        nebulaGlowA = Color(0xFFA3E635),
        nebulaGlowB = Color(0xFFE2E8F0),
        nebulaGlowC = Color(0xFF64748B)
    ),
    MONOCHROME(
        id = "monochrome",
        displayName = "Monochrome",
        shortTag = "MONO",
        subtitle = "Pure black & white, bold typography & strict grid",
        fontSummary = "Space Grotesk · IBM Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFFFFFFF),
        swatchSecondary = Color(0xFF71717A),
        swatchBg = Color(0xFF000000),
        logoLetterColor = Color(0xFFFFFFFF),
        logoAccentColor = Color(0xFFFFFFFF),
        nebulaGlowA = Color(0xFF262626),
        nebulaGlowB = Color(0xFF737373),
        nebulaGlowC = Color(0xFFE5E5E5)
    ),
    ILLUSTRATED_STORYTELLING(
        id = "illustrated_storytelling",
        displayName = "Illustrated Storytelling",
        shortTag = "STORY",
        subtitle = "Overlapping white sheets, warm accents & rounded type",
        fontSummary = "Poppins",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = false,
        swatchPrimary = Color(0xFFE86F51),
        swatchSecondary = Color(0xFF2A9D8F),
        swatchBg = Color(0xFFF7F4EE),
        logoLetterColor = Color(0xFF264653),
        logoAccentColor = Color(0xFFE86F51),
        nebulaGlowA = Color(0xFFE86F51),
        nebulaGlowB = Color(0xFF2A9D8F),
        nebulaGlowC = Color(0xFFE9C46A)
    ),
    GLASS_CRYSTAL_MIST(
        id = "glass_crystal_mist",
        displayName = "Crystal Ice Glass",
        shortTag = "ICE GLASS",
        subtitle = "Translucent glacier acrylic panels & crisp sky refractions",
        fontSummary = "Outfit · Frosted",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF0284C7),
        swatchSecondary = Color(0xFF38BDF8),
        swatchBg = Color(0xFFEAF6FF),
        logoLetterColor = Color(0xFF082F49),
        logoAccentColor = Color(0xFF0284C7),
        nebulaGlowA = Color(0xFF38BDF8),
        nebulaGlowB = Color(0xFFA5F3FC),
        nebulaGlowC = Color(0xFF818CF8)
    ),
    GLASS_OBSIDIAN_SMOKE(
        id = "glass_obsidian_smoke",
        displayName = "Obsidian Smoked Glass",
        shortTag = "SMOKE GLASS",
        subtitle = "Tinted dark charcoal glass panes with brushed silver rims",
        fontSummary = "Plus Jakarta Sans",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFFE2E8F0),
        swatchSecondary = Color(0xFF64748B),
        swatchBg = Color(0xFF090C12),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF94A3B8),
        nebulaGlowA = Color(0xFF475569),
        nebulaGlowB = Color(0xFF94A3B8),
        nebulaGlowC = Color(0xFF1E293B)
    ),
    GLASS_OCEAN_ABYSS(
        id = "glass_ocean_abyss",
        displayName = "Ocean Abyss Glass",
        shortTag = "OCEAN GLASS",
        subtitle = "Deep cerulean glass depths with bioluminescent aqua glow",
        fontSummary = "Outfit · Luminous",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF00E5FF),
        swatchSecondary = Color(0xFF14B8A6),
        swatchBg = Color(0xFF031522),
        logoLetterColor = Color(0xFFECFEFF),
        logoAccentColor = Color(0xFF00E5FF),
        nebulaGlowA = Color(0xFF00E5FF),
        nebulaGlowB = Color(0xFF0D9488),
        nebulaGlowC = Color(0xFF1D4ED8)
    ),
    GLASS_ROSE_QUARTZ(
        id = "glass_rose_quartz",
        displayName = "Rose Quartz Glass",
        shortTag = "ROSE GLASS",
        subtitle = "Translucent blush crystal glass with warm rose highlights",
        fontSummary = "Poppins · Crystal",
        isLight = true,
        isDarkPreferred = false,
        isGlassEffect = true,
        swatchPrimary = Color(0xFFDB2777),
        swatchSecondary = Color(0xFFF472B6),
        swatchBg = Color(0xFFFFF0F6),
        logoLetterColor = Color(0xFF4A042E),
        logoAccentColor = Color(0xFFDB2777),
        nebulaGlowA = Color(0xFFF472B6),
        nebulaGlowB = Color(0xFFFBCFE8),
        nebulaGlowC = Color(0xFFC084FC)
    ),
    GLASS_EMERALD_AURORA(
        id = "glass_emerald_aurora",
        displayName = "Emerald Aurora Glass",
        shortTag = "AURORA GLASS",
        subtitle = "Frosted northern-lights glass over deep pine twilight",
        fontSummary = "Plus Jakarta Sans",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF34D399),
        swatchSecondary = Color(0xFF22D3EE),
        swatchBg = Color(0xFF041914),
        logoLetterColor = Color(0xFFECFDF5),
        logoAccentColor = Color(0xFF34D399),
        nebulaGlowA = Color(0xFF10B981),
        nebulaGlowB = Color(0xFF06B6D4),
        nebulaGlowC = Color(0xFF6366F1)
    ),
    GLASS_SUNSET_AMBER(
        id = "glass_sunset_amber",
        displayName = "Sunset Amber Glass",
        shortTag = "AMBER GLASS",
        subtitle = "Warm golden-hour smoked glass with glowing coral horizon",
        fontSummary = "Space Grotesk",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFFF59E0B),
        swatchSecondary = Color(0xFFFB7185),
        swatchBg = Color(0xFF1B0E0A),
        logoLetterColor = Color(0xFFFFFBEB),
        logoAccentColor = Color(0xFFF59E0B),
        nebulaGlowA = Color(0xFFF59E0B),
        nebulaGlowB = Color(0xFFFB7185),
        nebulaGlowC = Color(0xFF9333EA)
    ),
    ORBIT_HUD(
        id = "orbit_hud",
        displayName = "Orbit HUD",
        shortTag = "ORBIT HUD",
        subtitle = "Deep space navy HUD, glowing cyan glass wireframes & gold accents",
        fontSummary = "Outfit · IBM Mono",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF38BDF8),
        swatchSecondary = Color(0xFFFBBF24),
        swatchBg = Color(0xFF030A18),
        logoLetterColor = Color(0xFFF0F9FF),
        logoAccentColor = Color(0xFF38BDF8),
        nebulaGlowA = Color(0xFF0EA5E9),
        nebulaGlowB = Color(0xFF1D4ED8),
        nebulaGlowC = Color(0xFFFBBF24)
    ),
    COLOUR_OS(
        id = "colour_os",
        displayName = "ColourOS",
        shortTag = "COLOUR OS",
        subtitle = "Smoked frosted glass cards, soft bokeh aurora, sky blue & amber accents",
        fontSummary = "Plus Jakarta Sans · Tabular",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF5B9BFF),
        swatchSecondary = Color(0xFFFB923C),
        swatchBg = Color(0xFF0C101A),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF5B9BFF),
        nebulaGlowA = Color(0xFF8B7AE6),
        nebulaGlowB = Color(0xFFD9846B),
        nebulaGlowC = Color(0xFF3B82F6)
    ),
    AURORA_FLOW(
        id = "aurora_flow",
        displayName = "Aurora Flow",
        shortTag = "AURORA FLOW",
        subtitle = "Updater flow-and-glow aurora waves, luminous bokeh & frosted smoked glass",
        fontSummary = "Outfit · Luminous",
        isLight = false,
        isDarkPreferred = true,
        isGlassEffect = true,
        swatchPrimary = Color(0xFF60A5FA),
        swatchSecondary = Color(0xFFF59E72),
        swatchBg = Color(0xFF070B18),
        logoLetterColor = Color(0xFFF8FAFC),
        logoAccentColor = Color(0xFF60A5FA),
        nebulaGlowA = Color(0xFF8B7AE6),
        nebulaGlowB = Color(0xFFD9846B),
        nebulaGlowC = Color(0xFF5B9BFF)
    );

    companion object {
        /** Curated eye-friendly frosted glass themes shown in the picker & randomizer. */
        val eyeSafeGlassThemes: List<AppTheme> = listOf(
            AURORA_FLOW,
            COLOUR_OS,
            GLASS_OBSIDIAN_SMOKE,
            GLASSMORPHISM,
            GLASS_OCEAN_ABYSS,
            GLASS_EMERALD_AURORA,
            GLASS_CRYSTAL_MIST,
            GLASS_ROSE_QUARTZ,
            GLASS_SUNSET_AMBER,
            ORBIT_HUD
        )

        fun fromId(id: String?): AppTheme {
            val normalized = id?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == normalized } ?: when (normalized) {
                "amoled_neon", "red_eye_cockpit" -> OLED_DARK
                "minimal_vibrant", "gemini_tonal", "aero_minimalist", "high_contrast" -> MINIMALIST_FLAT
                "neomorphic_glass", "apple_ios" -> GLASSMORPHISM
                "glass_arctic_glacier" -> GLASS_CRYSTAL_MIST
                "glass_emerald_jade", "glass_alpine_moss" -> GLASS_EMERALD_AURORA
                "glass_coral_reef" -> GLASS_SUNSET_AMBER
                "pastel_dove", "glass_lavender_haze", "passport_postcard" -> PASTEL_COZY
                "retro_neon_80s", "departure_board", "interactive_3d" -> CYBERPUNK_NEON
                "editorial_ios", "first_class_lounge", "glass_champagne_silk" -> EDITORIAL_MAGAZINE
                "nature_seasonal" -> WARM_EARTHY
                "oem_stock_hub", "google_pixel", "material_you_native" -> MATERIAL_YOU
                "minimalist_mono", "nothing_os" -> MONOCHROME
                "samsung_one_ui", "huawei_harmonyos", "sony_xperia" -> CORPORATE_FINTECH
                "xiaomi_hyperos", "oneplus_oxygenos" -> NEO_BRUTALISM
                "oppo_coloros", "coloros", "colour_os", "vivo_funtouch" -> COLOUR_OS
                "aurora", "aurora_flow", "updater_flow" -> AURORA_FLOW
                else -> COLOUR_OS
            }
        }
    }
}

typealias AppThemeOption = AppTheme

class TravelThemePreferences(private val context: Context) {

    private object Keys {
        val SELECTED_THEME = stringPreferencesKey("selected_travel_theme")
        val APPEARANCE_MODE = stringPreferencesKey("travel_appearance_mode")
    }

    val themeFlow: Flow<AppTheme> = context.travelThemeDataStore.data.map { prefs ->
        AppTheme.fromId(prefs[Keys.SELECTED_THEME])
    }

    val appearanceModeFlow: Flow<AppearanceMode> = context.travelThemeDataStore.data.map { prefs ->
        AppearanceMode.fromId(prefs[Keys.APPEARANCE_MODE])
    }

    suspend fun setTheme(theme: AppTheme) {
        context.travelThemeDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = theme.id
        }
    }

    suspend fun setAppearanceMode(mode: AppearanceMode) {
        context.travelThemeDataStore.edit { prefs ->
            prefs[Keys.APPEARANCE_MODE] = mode.id
        }
    }
}
