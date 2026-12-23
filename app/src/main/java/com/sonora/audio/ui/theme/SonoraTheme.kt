package com.sonora.audio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class SurfaceMode(val label: String) {
    DARK("Studio Dark"),
    AMOLED("AMOLED Black"),
    LIGHT("Studio Light")
}

enum class AccentPalette(val label: String, val primary: Long, val secondary: Long) {
    CYAN("Cyan", 0xFF00E5FF, 0xFF7B61FF),
    AMBER("Amber", 0xFFFFB020, 0xFFFF5F3D),
    EMERALD("Emerald", 0xFF10E5A0, 0xFF00B4D8),
    CRIMSON("Crimson", 0xFFFF3B7F, 0xFF8A4FFF),
    NEBULA("Nebula", 0xFFA27BFF, 0xFF38BDF8),
    FROST("Frost", 0xFF67E8F9, 0xFFE879F9)
}

@Immutable
data class SonoraColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val isDark: Boolean
)

val LocalSonoraColors = staticCompositionLocalOf {
    SonoraColors(
        background = Color(0xFF090C14),
        surface = Color(0xFF111624),
        surfaceElevated = Color(0xFF182034),
        accentPrimary = Color(0xFF00E5FF),
        accentSecondary = Color(0xFF7B61FF),
        textPrimary = Color(0xFFF3F6FA),
        textSecondary = Color(0xFF9AA7BD),
        divider = Color(0xFF232E45),
        isDark = true
    )
}

@Composable
fun SonoraTheme(
    surfaceMode: SurfaceMode,
    accentPalette: AccentPalette,
    content: @Composable () -> Unit
) {
    val primary = Color(accentPalette.primary)
    val secondary = Color(accentPalette.secondary)

    val sonoraColors = when (surfaceMode) {
        SurfaceMode.DARK -> SonoraColors(
            background = Color(0xFF090C14),
            surface = Color(0xFF111624),
            surfaceElevated = Color(0xFF182034),
            accentPrimary = primary,
            accentSecondary = secondary,
            textPrimary = Color(0xFFF3F6FA),
            textSecondary = Color(0xFF9AA7BD),
            divider = Color(0xFF232E45),
            isDark = true
        )
        SurfaceMode.AMOLED -> SonoraColors(
            background = Color(0xFF000000),
            surface = Color(0xFF0B0D12),
            surfaceElevated = Color(0xFF141821),
            accentPrimary = primary,
            accentSecondary = secondary,
            textPrimary = Color(0xFFF5F8FF),
            textSecondary = Color(0xFF93A0B8),
            divider = Color(0xFF1E2433),
            isDark = true
        )
        SurfaceMode.LIGHT -> SonoraColors(
            background = Color(0xFFF3F6FB),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFE9EFF8),
            accentPrimary = primary,
            accentSecondary = secondary,
            textPrimary = Color(0xFF0E1320),
            textSecondary = Color(0xFF53607A),
            divider = Color(0xFFD5DFEE),
            isDark = false
        )
    }

    val m3Scheme = if (sonoraColors.isDark) {
        darkColorScheme(
            primary = primary,
            secondary = secondary,
            background = sonoraColors.background,
            surface = sonoraColors.surface,
            onPrimary = Color(0xFF06090F),
            onBackground = sonoraColors.textPrimary,
            onSurface = sonoraColors.textPrimary
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = secondary,
            background = sonoraColors.background,
            surface = sonoraColors.surface,
            onPrimary = Color(0xFF06090F),
            onBackground = sonoraColors.textPrimary,
            onSurface = sonoraColors.textPrimary
        )
    }

    CompositionLocalProvider(LocalSonoraColors provides sonoraColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content
        )
    }
}
