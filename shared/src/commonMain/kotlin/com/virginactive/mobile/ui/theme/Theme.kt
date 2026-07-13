package com.virginactive.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Red = Color(0xFFE31837);
val RedDark = Color(0xFFB3122C);
val RedLight = Color(0xFFFF4D5A)
val White = Color(0xFFFFFFFF);
val Black = Color(0xFF1A1A1A);
val DarkGray = Color(0xFF333333)
val MediumGray = Color(0xFF757575);
val LightGray = Color(0xFFF5F5F5);
val SurfaceGray = Color(0xFFFAFAFA)
val BorderGray = Color(0xFFE0E0E0)
val StatusGreen = Color(0xFF2E7D32);
val StatusOrange = Color(0xFFE65100);
val StatusRed = Color(0xFFC62828)
val BlueAccent = Color(0xFF1976D2);
val TealAccent = Color(0xFF00897B)

private val ColorScheme = lightColorScheme(
    primary = Red,
    onPrimary = White,
    primaryContainer = RedLight,
    onPrimaryContainer = Black,
    secondary = DarkGray,
    onSecondary = White,
    secondaryContainer = LightGray,
    onSecondaryContainer = Black,
    tertiary = BlueAccent,
    onTertiary = White,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = SurfaceGray,
    onSurfaceVariant = MediumGray,
    outline = BorderGray,
    outlineVariant = LightGray,
    error = StatusRed,
    onError = White,
)

@Composable
fun VirginActiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, content = content)
}
