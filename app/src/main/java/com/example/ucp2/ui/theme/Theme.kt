package com.example.ucp2.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B3D10),
    secondary = Color(0xFF558B2F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEDC8),
    onSecondaryContainer = Color(0xFF1B3A0A),
    tertiary = Color(0xFF8D6E63),
    tertiaryContainer = Color(0xFFEFEBE9),
    onTertiaryContainer = Color(0xFF3E2723),
    background = Color(0xFFF4F8F1),
    onBackground = Color(0xFF1A1C19),
    surface = Color(0xFFF4F8F1),
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFDDE8D8),
    onSurfaceVariant = Color(0xFF41493E),
    outline = Color(0xFF71796E),
    outlineVariant = Color(0xFFC1CABB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF4EA),
    surfaceContainer = Color(0xFFE8EFE4),
    surfaceContainerHigh = Color(0xFFE2EADE),
    surfaceContainerHighest = Color(0xFFE3ECDF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0B3D10),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFAED581),
    secondaryContainer = Color(0xFF33691E),
    onSecondaryContainer = Color(0xFFDCEDC8),
    tertiary = Color(0xFFBCAAA4),
    tertiaryContainer = Color(0xFF4E342E),
    onTertiaryContainer = Color(0xFFEFEBE9)
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}