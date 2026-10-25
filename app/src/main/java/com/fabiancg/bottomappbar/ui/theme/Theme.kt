package com.fabiancg.bottomappbar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MpazNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4F2),
    onPrimaryContainer = MpazNavy,
    secondary = MpazGold,
    onSecondary = Color.White,
    secondaryContainer = MpazGoldLight,
    onSecondaryContainer = Color(0xFF4A3700),
    tertiary = MpazNavyLight,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = SurfaceSoft,
    onSurfaceVariant = Color(0xFF4B5563),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SurfaceSofter,
    surfaceContainer = SurfaceSofter,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = SurfaceSoft,
    outline = Outline,
    outlineVariant = Color(0xFFE5E7EB),
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = DangerBg,
    onErrorContainer = DangerFg
)

@Composable
fun BottomAppBarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
