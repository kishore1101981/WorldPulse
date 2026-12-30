package com.example.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Shared fallback helper referenced by ThemeTokens & tests
val GeminiLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF3E6A52),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E8DC),
    onPrimaryContainer = Color(0xFF123020),
    secondary = Color(0xFF5D7A68),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFEBE2),
    onSecondaryContainer = Color(0xFF1F3527),
    tertiary = Color(0xFF9C6B3B),
    onTertiary = Color.White,
    background = Color(0xFFF3F6F2),
    onBackground = Color(0xFF19211C),
    surface = Color(0xFFFAFDF9),
    onSurface = Color(0xFF19211C),
    surfaceVariant = Color(0xFFE5ECE6),
    onSurfaceVariant = Color(0xFF47544C),
    surfaceContainerHigh = Color(0xFFDCE5DD),
    outline = Color(0xFF748479),
    outlineVariant = Color(0xFFC8D4CA)
)

private val MaterialYouDark = darkColorScheme(
    primary = Color(0xFF9FD4B4), onPrimary = Color(0xFF0A3620),
    primaryContainer = Color(0xFF234D36), onPrimaryContainer = Color(0xFFCCF2DC),
    secondary = Color(0xFFB3CBB9), onSecondary = Color(0xFF1D3326),
    secondaryContainer = Color(0xFF344A3C), onSecondaryContainer = Color(0xFFD6EADF),
    tertiary = Color(0xFFE4B98A), onTertiary = Color(0xFF422708),
    background = Color(0xFF111613), onBackground = Color(0xFFE2E8E3),
    surface = Color(0xFF181F1B), onSurface = Color(0xFFE2E8E3),
    surfaceVariant = Color(0xFF232C26), onSurfaceVariant = Color(0xFFA7B5AB),
    surfaceContainerHigh = Color(0xFF202923), outline = Color(0xFF516156), outlineVariant = Color(0xFF2D3831)
)

private val OledDark = darkColorScheme(
    primary = Color(0xFF2979FF), onPrimary = Color.White,
    primaryContainer = Color(0xFF0D2E6B), onPrimaryContainer = Color(0xFFD2E4FF),
    secondary = Color(0xFF60A5FA), onSecondary = Color(0xFF051E42),
    secondaryContainer = Color(0xFF142A4A), onSecondaryContainer = Color(0xFFCEE5FF),
    tertiary = Color(0xFF38BDF8), onTertiary = Color(0xFF002438),
    background = Color(0xFF000000), onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF121212), onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1A1A1A), onSurfaceVariant = Color(0xFFB0B8C4),
    surfaceContainerHigh = Color(0xFF181818), outline = Color(0xFF3B4554), outlineVariant = Color(0xFF242424)
)

private val OledLight = lightColorScheme(
    primary = Color(0xFF1D4ED8), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0284C7), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE), onSecondaryContainer = Color(0xFF075985),
    tertiary = Color(0xFF2563EB), onTertiary = Color.White,
    background = Color(0xFFF6F8FC), onBackground = Color(0xFF0A0F1A),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0A0F1A),
    surfaceVariant = Color(0xFFEAF0F8), onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFE3ECF7), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFD6DFEB)
)

private val MinimalistFlatLight = lightColorScheme(
    primary = Color(0xFF18181B), onPrimary = Color.White,
    primaryContainer = Color(0xFFF4F4F5), onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF52525B), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF4F4F5), onSecondaryContainer = Color(0xFF27272A),
    tertiary = Color(0xFF71717A), onTertiary = Color.White,
    background = Color(0xFFFFFFFF), onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFF6F6F7), onSurfaceVariant = Color(0xFF52525B),
    surfaceContainerHigh = Color(0xFFF1F1F3), outline = Color(0xFFD4D4D8), outlineVariant = Color(0xFFE4E4E7)
)

private val MinimalistFlatDark = darkColorScheme(
    primary = Color(0xFFF4F4F5), onPrimary = Color(0xFF09090B),
    primaryContainer = Color(0xFF27272A), onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFA1A1AA), onSecondary = Color(0xFF09090B),
    secondaryContainer = Color(0xFF1F1F23), onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFF71717A), onTertiary = Color.White,
    background = Color(0xFF121214), onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF18181B), onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF222226), onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceContainerHigh = Color(0xFF1F1F24), outline = Color(0xFF3F3F46), outlineVariant = Color(0xFF2A2A2F)
)

private val GlassmorphismDark = darkColorScheme(
    primary = Color(0xFF60A5FA), onPrimary = Color(0xFF062044),
    primaryContainer = Color(0xFF1E3A6D), onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFC084FC), onSecondary = Color(0xFF2E0B52),
    secondaryContainer = Color(0xFF4A1D7A), onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = Color(0xFF2DD4BF), onTertiary = Color(0xFF042F2E),
    background = Color(0xFF0B1120), onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF141E35), onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E2B48), onSurfaceVariant = Color(0xFFB4C2DA),
    surfaceContainerHigh = Color(0xFF1D2944), outline = Color(0xFF64748B), outlineVariant = Color(0xFF334155)
)

private val GlassmorphismLight = lightColorScheme(
    primary = Color(0xFF2563EB), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF9333EA), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF), onSecondaryContainer = Color(0xFF581C87),
    tertiary = Color(0xFF0D9488), onTertiary = Color.White,
    background = Color(0xFFEEF2FF), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFF), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE5EBFA), onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFDDE6FA), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFCBD5E1)
)

private val NeumorphismLight = lightColorScheme(
    primary = Color(0xFF4F6D9A), onPrimary = Color.White,
    primaryContainer = Color(0xFFD5DEE9), onPrimaryContainer = Color(0xFF1E2D45),
    secondary = Color(0xFF647E9E), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E0EB), onSecondaryContainer = Color(0xFF233247),
    tertiary = Color(0xFF3B82A6), onTertiary = Color.White,
    background = Color(0xFFE0E5EC), onBackground = Color(0xFF2D3748),
    surface = Color(0xFFE0E5EC), onSurface = Color(0xFF2D3748),
    surfaceVariant = Color(0xFFD3DAE4), onSurfaceVariant = Color(0xFF526074),
    surfaceContainerHigh = Color(0xFFD6DDE7), outline = Color(0xFFA3B1C6), outlineVariant = Color(0xFFC2CCD9)
)

private val NeumorphismDark = darkColorScheme(
    primary = Color(0xFF8AA8D4), onPrimary = Color(0xFF132238),
    primaryContainer = Color(0xFF2A384D), onPrimaryContainer = Color(0xFFDCE7F7),
    secondary = Color(0xFFA0B3C9), onSecondary = Color(0xFF1B2430),
    secondaryContainer = Color(0xFF2C3440), onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF7BBCE0), onTertiary = Color(0xFF0E2938),
    background = Color(0xFF23272E), onBackground = Color(0xFFE2E6EC),
    surface = Color(0xFF292E36), onSurface = Color(0xFFE2E6EC),
    surfaceVariant = Color(0xFF323842), onSurfaceVariant = Color(0xFFA5AEBC),
    surfaceContainerHigh = Color(0xFF2D333C), outline = Color(0xFF4A5362), outlineVariant = Color(0xFF383F4B)
)

private val EditorialMagazineLight = lightColorScheme(
    primary = Color(0xFF8B3A2B), onPrimary = Color(0xFFFAF8F5),
    primaryContainer = Color(0xFFF0DFDA), onPrimaryContainer = Color(0xFF4A1910),
    secondary = Color(0xFF2C2A29), onSecondary = Color(0xFFFAF8F5),
    secondaryContainer = Color(0xFFECE7E1), onSecondaryContainer = Color(0xFF1F1D1B),
    tertiary = Color(0xFF6E5A47), onTertiary = Color.White,
    background = Color(0xFFFAF8F5), onBackground = Color(0xFF1F1D1B),
    surface = Color(0xFFFFFDFB), onSurface = Color(0xFF1F1D1B),
    surfaceVariant = Color(0xFFF2ECE4), onSurfaceVariant = Color(0xFF5D564E),
    surfaceContainerHigh = Color(0xFFECE5DB), outline = Color(0xFFB5ABA0), outlineVariant = Color(0xFFE0D7CC)
)

private val EditorialMagazineDark = darkColorScheme(
    primary = Color(0xFFE58C7A), onPrimary = Color(0xFF3D130B),
    primaryContainer = Color(0xFF5A251B), onPrimaryContainer = Color(0xFFFADBD4),
    secondary = Color(0xFFD6CEC4), onSecondary = Color(0xFF1E1B18),
    secondaryContainer = Color(0xFF34302B), onSecondaryContainer = Color(0xFFF0EAE3),
    tertiary = Color(0xFFCBB194), onTertiary = Color(0xFF342618),
    background = Color(0xFF181512), onBackground = Color(0xFFF5F0E9),
    surface = Color(0xFF211D19), onSurface = Color(0xFFF5F0E9),
    surfaceVariant = Color(0xFF2D2722), onSurfaceVariant = Color(0xFFB8AEA2),
    surfaceContainerHigh = Color(0xFF29231E), outline = Color(0xFF5E554B), outlineVariant = Color(0xFF3B342D)
)

private val NeoBrutalismLight = lightColorScheme(
    primary = Color(0xFFFF3E9D), onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFFFFE600), onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFFFFE600), onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFFFFC1E3), onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFF00D1FF), onTertiary = Color(0xFF000000),
    background = Color(0xFFFFFBE6), onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFFFF3B0), onSurfaceVariant = Color(0xFF1F1F1F),
    surfaceContainerHigh = Color(0xFFFFEC80), outline = Color(0xFF000000), outlineVariant = Color(0xFF000000)
)

private val NeoBrutalismDark = darkColorScheme(
    primary = Color(0xFFFF55AA), onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFFFFE600), onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFFFFE600), onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF3A2900), onSecondaryContainer = Color(0xFFFFE600),
    tertiary = Color(0xFF00E5FF), onTertiary = Color(0xFF000000),
    background = Color(0xFF111111), onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1B1B1B), onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF262626), onSurfaceVariant = Color(0xFFE5E5E5),
    surfaceContainerHigh = Color(0xFF222222), outline = Color(0xFFFFE600), outlineVariant = Color(0xFFFFFFFF)
)

private val WarmEarthyLight = lightColorScheme(
    primary = Color(0xFFC06040), onPrimary = Color.White,
    primaryContainer = Color(0xFFF6DDD3), onPrimaryContainer = Color(0xFF4D1E0E),
    secondary = Color(0xFF6B8568), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1EBE0), onSecondaryContainer = Color(0xFF223320),
    tertiary = Color(0xFFB58A4A), onTertiary = Color.White,
    background = Color(0xFFF6EFE6), onBackground = Color(0xFF2D221B),
    surface = Color(0xFFFFFBF5), onSurface = Color(0xFF2D221B),
    surfaceVariant = Color(0xFFEDE2D4), onSurfaceVariant = Color(0xFF614F42),
    surfaceContainerHigh = Color(0xFFE8DAC8), outline = Color(0xFFA8907E), outlineVariant = Color(0xFFDACBBE)
)

private val WarmEarthyDark = darkColorScheme(
    primary = Color(0xFFE59173), onPrimary = Color(0xFF421709),
    primaryContainer = Color(0xFF5D2A19), onPrimaryContainer = Color(0xFFFBDCD1),
    secondary = Color(0xFF9CB898), onSecondary = Color(0xFF182A16),
    secondaryContainer = Color(0xFF2D422A), onSecondaryContainer = Color(0xFFDDECD9),
    tertiary = Color(0xFFDDB77B), onTertiary = Color(0xFF392607),
    background = Color(0xFF18130F), onBackground = Color(0xFFF2E9DF),
    surface = Color(0xFF231C16), onSurface = Color(0xFFF2E9DF),
    surfaceVariant = Color(0xFF2F261E), onSurfaceVariant = Color(0xFFBCA998),
    surfaceContainerHigh = Color(0xFF2A211A), outline = Color(0xFF6E5B4D), outlineVariant = Color(0xFF40342A)
)

private val CyberpunkNeonDark = darkColorScheme(
    primary = Color(0xFF00F0FF), onPrimary = Color(0xFF001F24),
    primaryContainer = Color(0xFF003B45), onPrimaryContainer = Color(0xFFA6F8FF),
    secondary = Color(0xFFFF00C8), onSecondary = Color(0xFF300024),
    secondaryContainer = Color(0xFF520041), onSecondaryContainer = Color(0xFFFFC2F1),
    tertiary = Color(0xFFB388FF), onTertiary = Color(0xFF1F004D),
    background = Color(0xFF0A0618), onBackground = Color(0xFFF2F0FF),
    surface = Color(0xFF130C29), onSurface = Color(0xFFF2F0FF),
    surfaceVariant = Color(0xFF1D133B), onSurfaceVariant = Color(0xFFB5A8E0),
    surfaceContainerHigh = Color(0xFF1A1136), outline = Color(0xFF00F0FF).copy(alpha = 0.65f), outlineVariant = Color(0xFF312261)
)

private val CyberpunkNeonLight = lightColorScheme(
    primary = Color(0xFF007E91), onPrimary = Color.White,
    primaryContainer = Color(0xFFCCF6FC), onPrimaryContainer = Color(0xFF00343D),
    secondary = Color(0xFFB80090), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE2F6), onSecondaryContainer = Color(0xFF4D003C),
    tertiary = Color(0xFF6D28D9), onTertiary = Color.White,
    background = Color(0xFFF5F2FF), onBackground = Color(0xFF150B2E),
    surface = Color.White, onSurface = Color(0xFF150B2E),
    surfaceVariant = Color(0xFFEAE4FA), onSurfaceVariant = Color(0xFF4D3E7A),
    surfaceContainerHigh = Color(0xFFE1D8F7), outline = Color(0xFF8B73C4), outlineVariant = Color(0xFFCBBEEB)
)

private val PastelCozyLight = lightColorScheme(
    primary = Color(0xFF9F7AEA), onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE4FF), onPrimaryContainer = Color(0xFF3B1F7A),
    secondary = Color(0xFFED8965), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE7DD), onSecondaryContainer = Color(0xFF5E2813),
    tertiary = Color(0xFF4FB896), onTertiary = Color.White,
    background = Color(0xFFFFFBF7), onBackground = Color(0xFF342E42),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF342E42),
    surfaceVariant = Color(0xFFF7F0FC), onSurfaceVariant = Color(0xFF6A5F80),
    surfaceContainerHigh = Color(0xFFF0E8FA), outline = Color(0xFFC5B6E0), outlineVariant = Color(0xFFE5DAF5)
)

private val PastelCozyDark = darkColorScheme(
    primary = Color(0xFFD0BFFF), onPrimary = Color(0xFF2D1563),
    primaryContainer = Color(0xFF452E7A), onPrimaryContainer = Color(0xFFEDE4FF),
    secondary = Color(0xFFFFC1A6), onSecondary = Color(0xFF4F1D0A),
    secondaryContainer = Color(0xFF69311D), onSecondaryContainer = Color(0xFFFFE7DD),
    tertiary = Color(0xFF95E6C9), onTertiary = Color(0xFF0A3D2C),
    background = Color(0xFF1B1724), onBackground = Color(0xFFF6F1FA),
    surface = Color(0xFF252031), onSurface = Color(0xFFF6F1FA),
    surfaceVariant = Color(0xFF302A40), onSurfaceVariant = Color(0xFFBEB4D1),
    surfaceContainerHigh = Color(0xFF2B253A), outline = Color(0xFF6B5F85), outlineVariant = Color(0xFF3D3552)
)

private val CrystalMistGlassLight = lightColorScheme(
    primary = Color(0xFF0284C7), onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F0FF), onPrimaryContainer = Color(0xFF073B59),
    secondary = Color(0xFF38BDF8), onSecondary = Color(0xFF042B42),
    secondaryContainer = Color(0xFFE0F7FF), onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF6366F1), onTertiary = Color.White,
    background = Color(0xFFEAF6FF), onBackground = Color(0xFF082F49),
    surface = Color(0xFFF5FBFF), onSurface = Color(0xFF082F49),
    surfaceVariant = Color(0xFFD9EEFC), onSurfaceVariant = Color(0xFF355C75),
    surfaceContainerHigh = Color(0xFFCFE9FA), outline = Color(0xFF7CB7DB), outlineVariant = Color(0xFFB3DCF2)
)

private val CrystalMistGlassDark = darkColorScheme(
    primary = Color(0xFF38BDF8), onPrimary = Color(0xFF03283D),
    primaryContainer = Color(0xFF0A4A6E), onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF7DD3FC), onSecondary = Color(0xFF042F47),
    secondaryContainer = Color(0xFF123F5C), onSecondaryContainer = Color(0xFFE0F7FF),
    tertiary = Color(0xFFA5B4FC), onTertiary = Color(0xFF1E1B4B),
    background = Color(0xFF061624), onBackground = Color(0xFFF0F9FF),
    surface = Color(0xFF0C2236), onSurface = Color(0xFFF0F9FF),
    surfaceVariant = Color(0xFF14314A), onSurfaceVariant = Color(0xFF9AC5E3),
    surfaceContainerHigh = Color(0xFF102A40), outline = Color(0xFF3B6E94), outlineVariant = Color(0xFF1E4463)
)

private val ObsidianSmokeGlassDark = darkColorScheme(
    primary = Color(0xFFE2E8F0), onPrimary = Color(0xFF090C12),
    primaryContainer = Color(0xFF283142), onPrimaryContainer = Color(0xFFF8FAFC),
    secondary = Color(0xFF94A3B8), onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1F2736), onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF38BDF8), onTertiary = Color(0xFF04263B),
    background = Color(0xFF090C12), onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF121722), onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1C2332), onSurfaceVariant = Color(0xFFA8B3C5),
    surfaceContainerHigh = Color(0xFF181E2B), outline = Color(0xFF475569), outlineVariant = Color(0xFF2C3547)
)

private val ObsidianSmokeGlassLight = lightColorScheme(
    primary = Color(0xFF334155), onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8F0), onPrimaryContainer = Color(0xFF0F172A),
    secondary = Color(0xFF64748B), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F5F9), onSecondaryContainer = Color(0xFF1E293B),
    tertiary = Color(0xFF0284C7), onTertiary = Color.White,
    background = Color(0xFFEEF2F6), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFC), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0), onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFD9E1EB), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFCBD5E1)
)

private val OceanAbyssGlassDark = darkColorScheme(
    primary = Color(0xFF00E5FF), onPrimary = Color(0xFF00242B),
    primaryContainer = Color(0xFF004C5E), onPrimaryContainer = Color(0xFFCFFAFE),
    secondary = Color(0xFF14B8A6), onSecondary = Color(0xFF022C28),
    secondaryContainer = Color(0xFF0E4742), onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFF60A5FA), onTertiary = Color(0xFF08224A),
    background = Color(0xFF031522), onBackground = Color(0xFFECFEFF),
    surface = Color(0xFF082336), onSurface = Color(0xFFECFEFF),
    surfaceVariant = Color(0xFF0F324A), onSurfaceVariant = Color(0xFF8CD3E6),
    surfaceContainerHigh = Color(0xFF0C2A40), outline = Color(0xFF287296), outlineVariant = Color(0xFF154563)
)

private val OceanAbyssGlassLight = lightColorScheme(
    primary = Color(0xFF0891B2), onPrimary = Color.White,
    primaryContainer = Color(0xFFCFFAFE), onPrimaryContainer = Color(0xFF083344),
    secondary = Color(0xFF0D9488), onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1), onSecondaryContainer = Color(0xFF042F2E),
    tertiary = Color(0xFF2563EB), onTertiary = Color.White,
    background = Color(0xFFE6FAFE), onBackground = Color(0xFF062C3B),
    surface = Color(0xFFF3FDFF), onSurface = Color(0xFF062C3B),
    surfaceVariant = Color(0xFFD1F3FA), onSurfaceVariant = Color(0xFF2F5E6E),
    surfaceContainerHigh = Color(0xFFC5EEF7), outline = Color(0xFF6EBBD0), outlineVariant = Color(0xFFA7DFEC)
)

private val RoseQuartzGlassLight = lightColorScheme(
    primary = Color(0xFFDB2777), onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE7F3), onPrimaryContainer = Color(0xFF500724),
    secondary = Color(0xFFF472B6), onSecondary = Color(0xFF4A042E),
    secondaryContainer = Color(0xFFFDF2F8), onSecondaryContainer = Color(0xFF701A45),
    tertiary = Color(0xFF9333EA), onTertiary = Color.White,
    background = Color(0xFFFFF0F6), onBackground = Color(0xFF4A042E),
    surface = Color(0xFFFFF8FB), onSurface = Color(0xFF4A042E),
    surfaceVariant = Color(0xFFFCE1EE), onSurfaceVariant = Color(0xFF7A3859),
    surfaceContainerHigh = Color(0xFFFAD4E6), outline = Color(0xFFE58FB8), outlineVariant = Color(0xFFF5BBD6)
)

private val RoseQuartzGlassDark = darkColorScheme(
    primary = Color(0xFFF472B6), onPrimary = Color(0xFF4A042E),
    primaryContainer = Color(0xFF6E1245), onPrimaryContainer = Color(0xFFFCE7F3),
    secondary = Color(0xFFF9A8D4), onSecondary = Color(0xFF4D082D),
    secondaryContainer = Color(0xFF59173B), onSecondaryContainer = Color(0xFFFDF2F8),
    tertiary = Color(0xFFC084FC), onTertiary = Color(0xFF2E0B52),
    background = Color(0xFF1F0A16), onBackground = Color(0xFFFFF0F6),
    surface = Color(0xFF2D1221), onSurface = Color(0xFFFFF0F6),
    surfaceVariant = Color(0xFF3C1B2D), onSurfaceVariant = Color(0xFFDFB0C8),
    surfaceContainerHigh = Color(0xFF361628), outline = Color(0xFF8C456B), outlineVariant = Color(0xFF54253F)
)

private val EmeraldAuroraGlassDark = darkColorScheme(
    primary = Color(0xFF34D399), onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF0B4F3D), onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF22D3EE), onSecondary = Color(0xFF022B36),
    secondaryContainer = Color(0xFF0C4859), onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = Color(0xFF818CF8), onTertiary = Color(0xFF16194D),
    background = Color(0xFF041914), onBackground = Color(0xFFECFDF5),
    surface = Color(0xFF092921), onSurface = Color(0xFFECFDF5),
    surfaceVariant = Color(0xFF113930), onSurfaceVariant = Color(0xFF93D4BE),
    surfaceContainerHigh = Color(0xFF0E3229), outline = Color(0xFF2B7A64), outlineVariant = Color(0xFF194F41)
)

private val EmeraldAuroraGlassLight = lightColorScheme(
    primary = Color(0xFF059669), onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5), onPrimaryContainer = Color(0xFF022C22),
    secondary = Color(0xFF0891B2), onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE), onSecondaryContainer = Color(0xFF083344),
    tertiary = Color(0xFF4F46E5), onTertiary = Color.White,
    background = Color(0xFFEAFCF5), onBackground = Color(0xFF042F24),
    surface = Color(0xFFF4FEF9), onSurface = Color(0xFF042F24),
    surfaceVariant = Color(0xFFD7F7E9), onSurfaceVariant = Color(0xFF296150),
    surfaceContainerHigh = Color(0xFFCCF2E2), outline = Color(0xFF6BC4A6), outlineVariant = Color(0xFFA3E4CE)
)

private val SunsetAmberGlassDark = darkColorScheme(
    primary = Color(0xFFF59E0B), onPrimary = Color(0xFF2B1400),
    primaryContainer = Color(0xFF613103), onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = Color(0xFFFB7185), onSecondary = Color(0xFF3D0614),
    secondaryContainer = Color(0xFF691529), onSecondaryContainer = Color(0xFFFFE4E6),
    tertiary = Color(0xFFC084FC), onTertiary = Color(0xFF2E0B52),
    background = Color(0xFF1B0E0A), onBackground = Color(0xFFFFFBEB),
    surface = Color(0xFF291711), onSurface = Color(0xFFFFFBEB),
    surfaceVariant = Color(0xFF382019), onSurfaceVariant = Color(0xFFE5BBA6),
    surfaceContainerHigh = Color(0xFF311B14), outline = Color(0xFF8C4E37), outlineVariant = Color(0xFF522C20)
)

private val SunsetAmberGlassLight = lightColorScheme(
    primary = Color(0xFFD97706), onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7), onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFFE11D48), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4E6), onSecondaryContainer = Color(0xFF4C0519),
    tertiary = Color(0xFF7C3AED), onTertiary = Color.White,
    background = Color(0xFFFFF5EB), onBackground = Color(0xFF3D1C08),
    surface = Color(0xFFFFFAF5), onSurface = Color(0xFF3D1C08),
    surfaceVariant = Color(0xFFFDE6D2), onSurfaceVariant = Color(0xFF7A4E33),
    surfaceContainerHigh = Color(0xFFFADCC1), outline = Color(0xFFE3A87D), outlineVariant = Color(0xFFF4CBAE)
)

private val CorporateFintechLight = lightColorScheme(
    primary = Color(0xFF0F2B5B), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6F7), onPrimaryContainer = Color(0xFF091B3D),
    secondary = Color(0xFF0D9488), onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1), onSecondaryContainer = Color(0xFF043D38),
    tertiary = Color(0xFF2563EB), onTertiary = Color.White,
    background = Color(0xFFF1F5F9), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0), onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFE8EEF5), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFCBD5E1)
)

private val CorporateFintechDark = darkColorScheme(
    primary = Color(0xFF7AA7F0), onPrimary = Color(0xFF071B3D),
    primaryContainer = Color(0xFF173569), onPrimaryContainer = Color(0xFFDCE6F7),
    secondary = Color(0xFF2DD4BF), onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF0F4C46), onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFF60A5FA), onTertiary = Color(0xFF08234C),
    background = Color(0xFF0B1220), onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131C2E), onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1D2940), onSurfaceVariant = Color(0xFFA0B1C7),
    surfaceContainerHigh = Color(0xFF19243A), outline = Color(0xFF485A75), outlineVariant = Color(0xFF2A3852)
)

private val RetroY2kDark = darkColorScheme(
    primary = Color(0xFFA3E635), onPrimary = Color(0xFF142600),
    primaryContainer = Color(0xFF2F4D08), onPrimaryContainer = Color(0xFFE5FFBA),
    secondary = Color(0xFFCBD5E1), onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF334155), onSecondaryContainer = Color(0xFFF1F5F9),
    tertiary = Color(0xFF38BDF8), onTertiary = Color(0xFF00253A),
    background = Color(0xFF1A1E26), onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF252A34), onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF303744), onSurfaceVariant = Color(0xFFBAC4D4),
    surfaceContainerHigh = Color(0xFF2C323E), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFF444D5E)
)

private val RetroY2kLight = lightColorScheme(
    primary = Color(0xFF4D7C0F), onPrimary = Color.White,
    primaryContainer = Color(0xFFECFCCB), onPrimaryContainer = Color(0xFF1F3600),
    secondary = Color(0xFF475569), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0), onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF0284C7), onTertiary = Color.White,
    background = Color(0xFFE9EDF2), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFC), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFDDE3EC), onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFD5DDE8), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFC2CCD9)
)

private val MonochromeDark = darkColorScheme(
    primary = Color(0xFFFFFFFF), onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF262626), onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFD4D4D8), onSecondary = Color(0xFF09090B),
    secondaryContainer = Color(0xFF1C1C1E), onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFFA1A1AA), onTertiary = Color(0xFF09090B),
    background = Color(0xFF000000), onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF111113), onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF1C1C1F), onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceContainerHigh = Color(0xFF222226), outline = Color(0xFF52525B), outlineVariant = Color(0xFF27272A)
)

private val MonochromeLight = lightColorScheme(
    primary = Color(0xFF0A0A0A), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E7), onPrimaryContainer = Color(0xFF0A0A0A),
    secondary = Color(0xFF3F3F46), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4F4F5), onSecondaryContainer = Color(0xFF18181B),
    tertiary = Color(0xFF71717A), onTertiary = Color.White,
    background = Color(0xFFF3F3F5), onBackground = Color(0xFF0A0A0A),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFFEAEAEF), onSurfaceVariant = Color(0xFF52525B),
    surfaceContainerHigh = Color(0xFFE0E0E6), outline = Color(0xFF71717A), outlineVariant = Color(0xFFD4D4D8)
)

private val IllustratedLight = lightColorScheme(
    primary = Color(0xFFE86F51), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5DC), onPrimaryContainer = Color(0xFF5C1E0E),
    secondary = Color(0xFF2A9D8F), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7F2EE), onSecondaryContainer = Color(0xFF0B3F39),
    tertiary = Color(0xFFE9C46A), onTertiary = Color(0xFF264653),
    background = Color(0xFFF7F4EE), onBackground = Color(0xFF264653),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF264653),
    surfaceVariant = Color(0xFFEEE8DC), onSurfaceVariant = Color(0xFF4A636E),
    surfaceContainerHigh = Color(0xFFE7DFD0), outline = Color(0xFF8CA1AA), outlineVariant = Color(0xFFD6CEC0)
)

private val IllustratedDark = darkColorScheme(
    primary = Color(0xFFF4A28C), onPrimary = Color(0xFF47180B),
    primaryContainer = Color(0xFF662717), onPrimaryContainer = Color(0xFFFFE5DC),
    secondary = Color(0xFF73CEC2), onSecondary = Color(0xFF063631),
    secondaryContainer = Color(0xFF154E47), onSecondaryContainer = Color(0xFFD7F2EE),
    tertiary = Color(0xFFF2D488), onTertiary = Color(0xFF332606),
    background = Color(0xFF152229), onBackground = Color(0xFFF4F1EA),
    surface = Color(0xFF1F2F38), onSurface = Color(0xFFF4F1EA),
    surfaceVariant = Color(0xFF2A3E4A), onSurfaceVariant = Color(0xFFB3C5CE),
    surfaceContainerHigh = Color(0xFF253742), outline = Color(0xFF536F7D), outlineVariant = Color(0xFF344B57)
)

private val OrbitHudDark = darkColorScheme(
    primary = Color(0xFF38BDF8), onPrimary = Color(0xFF001E30),
    primaryContainer = Color(0xFF0B355E), onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFFFBBF24), onSecondary = Color(0xFF2E1B00),
    secondaryContainer = Color(0xFF543605), onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = Color(0xFF60A5FA), onTertiary = Color(0xFF062147),
    background = Color(0xFF030A18), onBackground = Color(0xFFF0F9FF),
    surface = Color(0xFF07142B), onSurface = Color(0xFFF0F9FF),
    surfaceVariant = Color(0xFF0D2142), onSurfaceVariant = Color(0xFF93C5FD),
    surfaceContainerHigh = Color(0xFF0B1C38), outline = Color(0xFF38BDF8), outlineVariant = Color(0xFF16426E)
)

private val OrbitHudLight = lightColorScheme(
    primary = Color(0xFF0284C7), onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F1FF), onPrimaryContainer = Color(0xFF072B47),
    secondary = Color(0xFFD97706), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7), onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFF2563EB), onTertiary = Color.White,
    background = Color(0xFFEAF4FF), onBackground = Color(0xFF061B33),
    surface = Color(0xFFF5FAFF), onSurface = Color(0xFF061B33),
    surfaceVariant = Color(0xFFDCEBFB), onSurfaceVariant = Color(0xFF2B4C73),
    surfaceContainerHigh = Color(0xFFD2E5F9), outline = Color(0xFF38BDF8), outlineVariant = Color(0xFFA9D3F5)
)

private val ColourOsDark = darkColorScheme(
    primary = Color(0xFF5B9BFF), onPrimary = Color(0xFF081426),
    primaryContainer = Color(0xFF162540), onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFFFB923C), onSecondary = Color(0xFF2A1203),
    secondaryContainer = Color(0xFF3A2012), onSecondaryContainer = Color(0xFFFFE4CE),
    tertiary = Color(0xFFA78BFA), onTertiary = Color(0xFF1D123A),
    background = Color(0xFF0C101A), onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF121723), onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1B2233), onSurfaceVariant = Color(0xFFCBD5E1),
    surfaceContainerHigh = Color(0xFF171E2E), outline = Color(0xFF334155), outlineVariant = Color(0xFF263042)
)

private val ColourOsLight = lightColorScheme(
    primary = Color(0xFF2563EB), onPrimary = Color.White,
    primaryContainer = Color(0xFFE0ECFF), onPrimaryContainer = Color(0xFF0F2957),
    secondary = Color(0xFFEA580C), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE9DB), onSecondaryContainer = Color(0xFF542006),
    tertiary = Color(0xFF7C3AED), onTertiary = Color.White,
    background = Color(0xFFF3F1FA), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFAF9FE), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEAE7F5), onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFE4E0F2), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFCBD5E1)
)

private val AuroraFlowDark = darkColorScheme(
    primary = Color(0xFF60A5FA), onPrimary = Color(0xFF061124),
    primaryContainer = Color(0xFF1A2B4C), onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFF59E72), onSecondary = Color(0xFF281104),
    secondaryContainer = Color(0xFF3E2216), onSecondaryContainer = Color(0xFFFFE5D5),
    tertiary = Color(0xFFA78BFA), onTertiary = Color(0xFF1E1042),
    background = Color(0xFF070B18), onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF111829), onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1B2338), onSurfaceVariant = Color(0xFFCBD5E1),
    surfaceContainerHigh = Color(0xFF161E32), outline = Color(0xFF475569), outlineVariant = Color(0xFF2B354D)
)

private val AuroraFlowLight = lightColorScheme(
    primary = Color(0xFF2563EB), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), onPrimaryContainer = Color(0xFF0E2A5C),
    secondary = Color(0xFFEA580C), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDD5), onSecondaryContainer = Color(0xFF4C1D05),
    tertiary = Color(0xFF7C3AED), onTertiary = Color.White,
    background = Color(0xFFF1F4FC), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF9FAFE), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE5EAF8), onSurfaceVariant = Color(0xFF475569),
    surfaceContainerHigh = Color(0xFFDEE4F5), outline = Color(0xFF94A3B8), outlineVariant = Color(0xFFCBD5E1)
)

fun resolveColorScheme(
    theme: AppTheme,
    darkTheme: Boolean,
    dynamicColor: Boolean,
    context: Context
): ColorScheme = when (theme) {
    AppTheme.MATERIAL_YOU -> {
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) MaterialYouDark else GeminiLightColorScheme
        }
    }
    AppTheme.OLED_DARK -> if (darkTheme) OledDark else OledLight
    AppTheme.MINIMALIST_FLAT -> if (darkTheme) MinimalistFlatDark else MinimalistFlatLight
    AppTheme.GLASSMORPHISM -> if (darkTheme) GlassmorphismDark else GlassmorphismLight
    AppTheme.NEUMORPHISM -> if (darkTheme) NeumorphismDark else NeumorphismLight
    AppTheme.EDITORIAL_MAGAZINE -> if (darkTheme) EditorialMagazineDark else EditorialMagazineLight
    AppTheme.NEO_BRUTALISM -> if (darkTheme) NeoBrutalismDark else NeoBrutalismLight
    AppTheme.WARM_EARTHY -> if (darkTheme) WarmEarthyDark else WarmEarthyLight
    AppTheme.CYBERPUNK_NEON -> if (darkTheme) CyberpunkNeonDark else CyberpunkNeonLight
    AppTheme.PASTEL_COZY -> if (darkTheme) PastelCozyDark else PastelCozyLight
    AppTheme.CORPORATE_FINTECH -> if (darkTheme) CorporateFintechDark else CorporateFintechLight
    AppTheme.RETRO_Y2K -> if (darkTheme) RetroY2kDark else RetroY2kLight
    AppTheme.MONOCHROME -> if (darkTheme) MonochromeDark else MonochromeLight
    AppTheme.ILLUSTRATED_STORYTELLING -> if (darkTheme) IllustratedDark else IllustratedLight
    AppTheme.GLASS_CRYSTAL_MIST -> if (darkTheme) CrystalMistGlassDark else CrystalMistGlassLight
    AppTheme.GLASS_OBSIDIAN_SMOKE -> if (darkTheme) ObsidianSmokeGlassDark else ObsidianSmokeGlassLight
    AppTheme.GLASS_OCEAN_ABYSS -> if (darkTheme) OceanAbyssGlassDark else OceanAbyssGlassLight
    AppTheme.GLASS_ROSE_QUARTZ -> if (darkTheme) RoseQuartzGlassDark else RoseQuartzGlassLight
    AppTheme.GLASS_EMERALD_AURORA -> if (darkTheme) EmeraldAuroraGlassDark else EmeraldAuroraGlassLight
    AppTheme.GLASS_SUNSET_AMBER -> if (darkTheme) SunsetAmberGlassDark else SunsetAmberGlassLight
    AppTheme.ORBIT_HUD -> if (darkTheme) OrbitHudDark else OrbitHudLight
    AppTheme.COLOUR_OS -> if (darkTheme) ColourOsDark else ColourOsLight
    AppTheme.AURORA_FLOW -> if (darkTheme) AuroraFlowDark else AuroraFlowLight
}

/**
 * Applies the user's selected [AppearanceMode] tuning on top of the theme ColorScheme.
 */
fun applyAppearanceMode(base: ColorScheme, mode: AppearanceMode): ColorScheme = when (mode) {
    AppearanceMode.OLED_DARK -> base.copy(
        background = Color(0xFF000000),
        surface = Color(0xFF0E0E10),
        surfaceVariant = Color(0xFF16161A),
        surfaceContainerHigh = Color(0xFF141418)
    )
    AppearanceMode.PITCH_BLACK -> base.copy(
        background = Color(0xFF000000),
        surface = Color(0xFF000000),
        surfaceVariant = Color(0xFF09090B),
        surfaceContainerHigh = Color(0xFF0D0D10),
        outlineVariant = Color(0xFF222226)
    )
    AppearanceMode.HALF_LIGHT -> base.copy(
        background = lerp(base.background, Color(0xFFCFD6E0), 0.55f),
        surface = lerp(base.surface, Color(0xFFDDE3EB), 0.50f),
        surfaceVariant = lerp(base.surfaceVariant, Color(0xFFC8D0DC), 0.50f),
        surfaceContainerHigh = lerp(base.surfaceContainerHigh, Color(0xFFC3CCD9), 0.50f)
    )
    AppearanceMode.WARM_LIGHT -> base.copy(
        background = lerp(base.background, Color(0xFFFBF0DC), 0.65f),
        surface = lerp(base.surface, Color(0xFFFFF8EB), 0.65f),
        surfaceVariant = lerp(base.surfaceVariant, Color(0xFFF3E4CA), 0.60f),
        surfaceContainerHigh = lerp(base.surfaceContainerHigh, Color(0xFFEDE0C8), 0.60f)
    )
    AppearanceMode.SYSTEM,
    AppearanceMode.LIGHT,
    AppearanceMode.DARK -> base
}
