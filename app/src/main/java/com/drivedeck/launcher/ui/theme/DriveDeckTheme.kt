package com.drivedeck.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.drivedeck.launcher.data.LauncherSettings

data class DriveDeckColors(
    val isDark: Boolean,
    val bgOuter: Color,
    val accent: Color,
    val rubyGauge: Color,
    val aqiGreen: Color,
    val cardBg: Color,
    val cardBgElevated: Color,
    val cardBorder: Color,
    val divider: Color,
    val dockBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val trackBg: Color,
    val danger: Color,
    val success: Color,
    val warning: Color
)

val LocalDriveDeckColors = staticCompositionLocalOf {
    DriveDeckColors(
        isDark = true,
        bgOuter = Color(0xFF0A0606),
        accent = Color(0xFFDFCC9B),
        rubyGauge = Color(0xFFD63F44),
        aqiGreen = Color(0xFF7FD14B),
        cardBg = Color(0xFF171010),
        cardBgElevated = Color(0xFF201717),
        cardBorder = Color(0xFF2D211E),
        divider = Color(0xFF291F1C),
        dockBg = Color(0xFF110B0B),
        textPrimary = Color(0xFFF6F2EC),
        textSecondary = Color(0xFFB5A8A1),
        textMuted = Color(0xFF837670),
        trackBg = Color(0xFF3A3030),
        danger = Color(0xFFE5484D),
        success = Color(0xFF4ADE80),
        warning = Color(0xFFE6B55E)
    )
}

@Composable
fun DriveDeckTheme(
    settings: LauncherSettings,
    content: @Composable () -> Unit
) {
    val isDark = settings.resolveDarkTheme()
    val accent = Color(settings.accentPreset.hex)

    val ddColors = if (isDark) {
        DriveDeckColors(
            isDark = true,
            bgOuter = Color(settings.wallpaperPreset.topHex),
            accent = accent,
            rubyGauge = Color(0xFFD84146),
            aqiGreen = Color(0xFF80D14E),
            cardBg = Color(0xE8160F0F),
            cardBgElevated = Color(0xF51F1616),
            cardBorder = Color(0xFF2E221F),
            divider = Color(0xFF2B201D),
            dockBg = Color(0xF0100A0A),
            textPrimary = Color(0xFFF7F2EC),
            textSecondary = Color(0xFFB8ABA4),
            textMuted = Color(0xFF867973),
            trackBg = Color(0xFF3F3434),
            danger = Color(0xFFEB4C52),
            success = Color(0xFF4ADE80),
            warning = Color(0xFFDFB05C)
        )
    } else {
        DriveDeckColors(
            isDark = false,
            bgOuter = Color(0xFFECE6DF),
            accent = Color(0xFF8A6E2F),
            rubyGauge = Color(0xFFC93439),
            aqiGreen = Color(0xFF4FA826),
            cardBg = Color(0xF5FAF7F2),
            cardBgElevated = Color(0xFFFFFFFF),
            cardBorder = Color(0xFFD9CFC3),
            divider = Color(0xFFE3DAD0),
            dockBg = Color(0xF2F4EFE9),
            textPrimary = Color(0xFF1A1412),
            textSecondary = Color(0xFF524741),
            textMuted = Color(0xFF7D6F67),
            trackBg = Color(0xFFD8CEC5),
            danger = Color(0xFFC92A35),
            success = Color(0xFF2B8A3E),
            warning = Color(0xFFB4690E)
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = ddColors.accent,
            secondary = ddColors.rubyGauge,
            background = ddColors.bgOuter,
            surface = ddColors.cardBg,
            onPrimary = Color(0xFF171109),
            onBackground = ddColors.textPrimary,
            onSurface = ddColors.textPrimary
        )
    } else {
        lightColorScheme(
            primary = ddColors.accent,
            secondary = ddColors.rubyGauge,
            background = ddColors.bgOuter,
            surface = ddColors.cardBg,
            onPrimary = Color.White,
            onBackground = ddColors.textPrimary,
            onSurface = ddColors.textPrimary
        )
    }

    CompositionLocalProvider(LocalDriveDeckColors provides ddColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
