package com.biasense.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val LightBg = Color(0xFFFFFFFF)
val DarkBg = Color(0xFF0A0A0A)

private val LightScheme = lightColorScheme(
    primary = AccentViolet,
    onPrimary = Color.White,
    background = LightBg,
    surface = Color.White,
    onBackground = Color(0xFF0A0A0A),
    onSurface = Color(0xFF0A0A0A),
    outline = Color(0xFFE5E5E5)
)

private val DarkScheme = darkColorScheme(
    primary = AccentViolet,
    onPrimary = Color.White,
    background = DarkBg,
    surface = Color(0xFF141414),
    onBackground = Color(0xFFF5F5F5),
    onSurface = Color(0xFFF5F5F5),
    outline = Color(0xFF3A3A3A)
)

@Composable
fun BiaSenseTheme(
    themeMode: String,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        content = content
    )
}
