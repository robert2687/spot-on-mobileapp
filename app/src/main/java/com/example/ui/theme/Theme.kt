package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.model.ThemeStyle

private val DefaultDarkColorScheme = darkColorScheme(
    primary = SpotOnPrimary,
    onPrimary = Color.White,
    primaryContainer = SpotOnPrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = SpotOnSecondary,
    onSecondary = Color.White,
    secondaryContainer = SpotOnSurfaceHighlight,
    onSecondaryContainer = Color.White,
    tertiary = SpotOnAlcohol,
    background = SpotOnDarkBg,
    onBackground = SpotOnTextPrimary,
    surface = SpotOnCardBg,
    onSurface = SpotOnTextPrimary,
    surfaceVariant = SpotOnSurfaceElevated,
    onSurfaceVariant = SpotOnTextSecondary,
    outline = SpotOnCardBorder,
    error = SpotOnDanger,
    onError = Color.White
)

private val CyberNeonColorScheme = darkColorScheme(
    primary = Color(0xFF06B6D4),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF083344),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF8B5CF6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFF10B981),
    background = Color(0xFF030712),
    onBackground = Color(0xFFF9FAFB),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFF9FAFB),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    error = Color(0xFFF43F5E),
    onError = Color.White
)

private val LuxeGoldColorScheme = darkColorScheme(
    primary = Color(0xFFF59E0B),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF451A03),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFD97706),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFFBBF24),
    background = Color(0xFF0F0B05),
    onBackground = Color(0xFFFEF3C7),
    surface = Color(0xFF1F160A),
    onSurface = Color(0xFFFEF3C7),
    surfaceVariant = Color(0xFF2E200F),
    onSurfaceVariant = Color(0xFFD4B483),
    outline = Color(0xFF5C401D),
    error = Color(0xFFEF4444),
    onError = Color.White
)

private val MinimalOledColorScheme = darkColorScheme(
    primary = Color(0xFFE2E8F0),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF334155),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF94A3B8),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFCBD5E1),
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0A0A0A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF141414),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF262626),
    error = Color(0xFFEF4444),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    themeStyle: ThemeStyle = ThemeStyle.DARK_EMERALD,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeStyle) {
        ThemeStyle.CYBER_NEON -> CyberNeonColorScheme
        ThemeStyle.LUXE_GOLD -> LuxeGoldColorScheme
        ThemeStyle.MINIMAL_OLED -> MinimalOledColorScheme
        ThemeStyle.DARK_EMERALD -> DefaultDarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
