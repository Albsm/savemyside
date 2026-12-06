package com.savemyside.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.savemyside.domain.model.DayThemePalette
import com.savemyside.domain.model.ThemeMode

private val NightPurpleColorScheme = darkColorScheme(
    primary = Color(0xFFE2A8CE),
    onPrimary = Color(0xFF3E1933),
    primaryContainer = Color(0xFF472742),
    onPrimaryContainer = Color(0xFFFFD8EE),
    secondary = Color(0xFFB79CED),
    onSecondary = Color(0xFF281647),
    secondaryContainer = Color(0xFF372756),
    onSecondaryContainer = Color(0xFFEBDFFF),
    tertiary = Color(0xFFF3B7C9),
    onTertiary = Color(0xFF421C2A),
    tertiaryContainer = Color(0xFF512939),
    onTertiaryContainer = Color(0xFFFFD9E3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5C1A1D),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF18131E),
    onBackground = Color(0xFFF2EAF7),
    surface = Color(0xFF241C2D),
    onSurface = Color(0xFFF2EAF7),
    surfaceVariant = Color(0xFF332940),
    onSurfaceVariant = Color(0xFFCBBFD8),
    outline = Color(0xFF6F6280)
)

private val PinkDayColorScheme = lightColorScheme(
    primary = Color(0xFFD988B9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFCE7F3),
    onPrimaryContainer = Color(0xFF6F2B56),
    secondary = Color(0xFFB589D6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = Color(0xFF4D296E),
    tertiary = Color(0xFFF2A6C1),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFEBF2),
    onTertiaryContainer = Color(0xFF7A2847),
    error = Color(0xFFE07A86),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFECEE),
    onErrorContainer = Color(0xFF8C2634),
    background = Color(0xFFFFF8FB),
    onBackground = Color(0xFF2D222A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2D222A),
    surfaceVariant = Color(0xFFF8ECF3),
    onSurfaceVariant = Color(0xFF6E5B68),
    outline = Color(0xFFCFB8C7)
)

private val PinkBlueWhiteColorScheme = lightColorScheme(
    primary = Color(0xFF7CB9E8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE5F3FF),
    onPrimaryContainer = Color(0xFF1C4E78),
    secondary = Color(0xFFF4A7C6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFEBF3),
    onSecondaryContainer = Color(0xFF7A2B4D),
    tertiary = Color(0xFF9AC5F4),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFECF4FF),
    onTertiaryContainer = Color(0xFF234A73),
    error = Color(0xFFE27D89),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFECEF),
    onErrorContainer = Color(0xFF8A2835),
    background = Color(0xFFF7FAFF),
    onBackground = Color(0xFF1E293B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFFEDF3FC),
    onSurfaceVariant = Color(0xFF56657A),
    outline = Color(0xFFBDD0E6)
)

private val DopamineColorScheme = lightColorScheme(
    primary = Color(0xFFFF758F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE5EC),
    onPrimaryContainer = Color(0xFF8C1D37),
    secondary = Color(0xFF3CC4AC),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDF7F1),
    onSecondaryContainer = Color(0xFF0E5C4E),
    tertiary = Color(0xFFFFB703),
    onTertiary = Color(0xFF3B2800),
    tertiaryContainer = Color(0xFFFFF3CC),
    onTertiaryContainer = Color(0xFF6E4B00),
    error = Color(0xFFEF476F),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE5EC),
    onErrorContainer = Color(0xFF8A1432),
    background = Color(0xFFFFFDF5),
    onBackground = Color(0xFF2B2429),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2B2429),
    surfaceVariant = Color(0xFFFFF4E6),
    onSurfaceVariant = Color(0xFF6B5B63),
    outline = Color(0xFFE0C8B8)
)

private val MinimalColorScheme = lightColorScheme(
    primary = Color(0xFF4A5568),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6EAF0),
    onPrimaryContainer = Color(0xFF1F2937),
    secondary = Color(0xFF718096),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDF0F4),
    onSecondaryContainer = Color(0xFF2D3748),
    tertiary = Color(0xFF94A3B8),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF1F5F9),
    onTertiaryContainer = Color(0xFF334155),
    error = Color(0xFFC56C6C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCECEC),
    onErrorContainer = Color(0xFF742A2A),
    background = Color(0xFFF5F6F7),
    onBackground = Color(0xFF1A202C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A202C),
    surfaceVariant = Color(0xFFECEEF1),
    onSurfaceVariant = Color(0xFF5A6577),
    outline = Color(0xFFC2C9D2)
)

fun dayColorSchemeFor(palette: DayThemePalette): ColorScheme = when (palette) {
    DayThemePalette.PINK -> PinkDayColorScheme
    DayThemePalette.PINK_BLUE_WHITE -> PinkBlueWhiteColorScheme
    DayThemePalette.DOPAMINE -> DopamineColorScheme
    DayThemePalette.MINIMAL -> MinimalColorScheme
}

@Composable
fun SideTheme(
    dayPalette: DayThemePalette = DayThemePalette.PINK,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (useDark) NightPurpleColorScheme else dayColorSchemeFor(dayPalette)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDark
            insetsController.isAppearanceLightNavigationBars = !useDark
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
