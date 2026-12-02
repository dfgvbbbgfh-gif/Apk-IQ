package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.FontSizeOption
import com.example.model.ThemeMode

@Immutable
data class AthanPalette(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val cardSurface: Color,
    val cardSurfaceAlt: Color,
    val goldAccent: Color,
    val goldBorder: Color,
    val emeraldAccent: Color,
    val blueAccent: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val navBarBackground: Color,
    val activeArchGlow: Color
)

private val DarkAthanPalette = AthanPalette(
    isDark = true,
    backgroundTop = EmeraldDeep,
    backgroundBottom = NavyNight,
    cardSurface = NavyCard,
    cardSurfaceAlt = EmeraldCard,
    goldAccent = GoldBright,
    goldBorder = GoldRoyal,
    emeraldAccent = SwitchEmerald,
    blueAccent = TurquoiseIraqi,
    primaryText = TextOnDark,
    secondaryText = TextMutedOnDark,
    navBarBackground = Color(0xFF071526),
    activeArchGlow = Color(0xFF144B3A)
)

private val LightAthanPalette = AthanPalette(
    isDark = false,
    backgroundTop = IvoryLight,
    backgroundBottom = Color(0xFFEAE0C8),
    cardSurface = IvorySurface,
    cardSurfaceAlt = IvoryCard,
    goldAccent = GoldLightAccent,
    goldBorder = Color(0xFFCFA234),
    emeraldAccent = EmeraldPrimaryLight,
    blueAccent = SkyBlueIraqi,
    primaryText = NavyTextLight,
    secondaryText = TextMutedOnLight,
    navBarBackground = Color(0xFF0B2F25),
    activeArchGlow = Color(0xFFE3F2EA)
)

val LocalAthanPalette = staticCompositionLocalOf { DarkAthanPalette }

private val DarkColorScheme = darkColorScheme(
    primary = GoldRoyal,
    onPrimary = EmeraldDeep,
    secondary = TurquoiseIraqi,
    onSecondary = Color.White,
    tertiary = SwitchEmerald,
    background = NavyNight,
    onBackground = TextOnDark,
    surface = NavyCard,
    onSurface = TextOnDark,
    surfaceVariant = EmeraldCard,
    onSurfaceVariant = TextMutedOnDark,
    outline = GoldMuted
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = Color.White,
    secondary = SkyBlueIraqi,
    onSecondary = Color.White,
    tertiary = GoldLightAccent,
    background = IvoryLight,
    onBackground = NavyTextLight,
    surface = IvorySurface,
    onSurface = NavyTextLight,
    surfaceVariant = IvoryCard,
    onSurfaceVariant = TextMutedOnLight,
    outline = GoldLightAccent
)

@Composable
fun AthanIraqTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    fontSizeOption: FontSizeOption = FontSizeOption.MEDIUM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (isDark) DarkAthanPalette else LightAthanPalette
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val typography = buildScaledTypography(fontSizeOption.scale)

    CompositionLocalProvider(
        LocalAthanPalette provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
