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
        bgOuter = Color(0xFF100B0B),
        accent = Color(0xFFECD8A4),
        rubyGauge = Color(0xFFF04E53),
        aqiGreen = Color(0xFF8BE055),
        cardBg = Color(0xFF1F1717),
        cardBgElevated = Color(0xFF281E1E),
        cardBorder = Color(0xFF3E302C),
        divider = Color(0xFF352825),
        dockBg = Color(0xFF161010),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFD0C4BC),
        textMuted = Color(0xFFA0928A),
        trackBg = Color(0xFF4A3D3D),
        danger = Color(0xFFFF5258),
        success = Color(0xFF4ADE80),
        warning = Color(0xFFF2BE60)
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
            bgOuter = Color(0xFF0E0A0A),
            accent = accent,
            rubyGauge = Color(0xFFF24B50),
            aqiGreen = Color(0xFF8AE054),
            cardBg = Color(0xFA1F1717),
            cardBgElevated = Color(0xFF2A2020),
            cardBorder = Color(0xFF40312D),
            divider = Color(0xFF372A26),
            dockBg = Color(0xF5150F0F),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD4C7BF),
            textMuted = Color(0xFFA4958D),
            trackBg = Color(0xFF4D4040),
            danger = Color(0xFFFF5258),
            success = Color(0xFF4ADE80),
            warning = Color(0xFFF4C162)
        )
    } else {
        DriveDeckColors(
            isDark = false,
            bgOuter = Color(0xFFF4EFE9),
            accent = Color(0xFF8A6E2F),
            rubyGauge = Color(0xFFD63238),
            aqiGreen = Color(0xFF45A820),
            cardBg = Color(0xFFFFFFFF),
            cardBgElevated = Color(0xFFFFFFFF),
            cardBorder = Color(0xFFD2C7BA),
            divider = Color(0xFFE0D6CB),
            dockBg = Color(0xFFF8F4EE),
            textPrimary = Color(0xFF14100E),
            textSecondary = Color(0xFF4A3F3A),
            textMuted = Color(0xFF72645D),
            trackBg = Color(0xFFD6CBC1),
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
