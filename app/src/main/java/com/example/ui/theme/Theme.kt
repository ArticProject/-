package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val IosLightColorScheme = lightColorScheme(
    primary = IosBlue,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = LightIosPalette.secondaryFill,
    onSecondary = LightIosPalette.label,
    tertiary = IosGreen,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = LightIosPalette.canvas,
    onBackground = LightIosPalette.label,
    surface = LightIosPalette.glassSurfaceTop,
    onSurface = LightIosPalette.label,
    surfaceVariant = LightIosPalette.secondaryFill,
    onSurfaceVariant = LightIosPalette.secondaryLabel,
    outline = LightIosPalette.separator,
    outlineVariant = LightIosPalette.separator
)

private val IosDarkColorScheme = darkColorScheme(
    primary = IosBlueDark,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = DarkIosPalette.secondaryFill,
    onSecondary = DarkIosPalette.label,
    tertiary = IosGreen,
    onTertiary = androidx.compose.ui.graphics.Color.Black,
    background = DarkIosPalette.canvas,
    onBackground = DarkIosPalette.label,
    surface = DarkIosPalette.glassSurfaceTop,
    onSurface = DarkIosPalette.label,
    surfaceVariant = DarkIosPalette.secondaryFill,
    onSurfaceVariant = DarkIosPalette.secondaryLabel,
    outline = DarkIosPalette.separator,
    outlineVariant = DarkIosPalette.separator
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkIosPalette else LightIosPalette
    val scheme = if (darkTheme) IosDarkColorScheme else IosLightColorScheme

    CompositionLocalProvider(LocalIosPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography,
            content = content
        )
    }
}
