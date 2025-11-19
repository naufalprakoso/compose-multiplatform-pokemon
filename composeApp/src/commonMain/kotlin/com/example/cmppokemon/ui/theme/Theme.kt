package com.example.cmppokemon.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = SoftGreen,
    onPrimary = Color.White,
    secondary = SoftBlue,
    onSecondary = Color.White,
    tertiary = SoftRed,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText
)

private val DarkColors = darkColorScheme(
    primary = SoftGreen,
    onPrimary = Color.White,
    secondary = SoftBlue,
    onSecondary = Color.White,
    tertiary = SoftRed,
    onTertiary = Color.White,
    background = DeepBlue,
    onBackground = SoftSand,
    surface = DeepBlue,
    onSurface = SoftSand
)

data class AccentPalette(
    val grass: Brush,
    val fire: Brush,
    val water: Brush
)

val LocalAccentPalette = staticCompositionLocalOf {
    AccentPalette(
        grass = Brush.linearGradient(listOf(SoftGreen, DeepGreen)),
        fire = Brush.linearGradient(listOf(SoftRed, Color(0xFFFF9E7C))),
        water = Brush.linearGradient(listOf(SoftBlue, Color(0xFF1177C1)))
    )
}

@Composable
fun PokemonTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val palette = AccentPalette(
        grass = Brush.linearGradient(listOf(SoftGreen, DeepGreen)),
        fire = Brush.linearGradient(listOf(SoftRed, Color(0xFFFF9E7C))),
        water = Brush.linearGradient(listOf(SoftBlue, Color(0xFF1177C1)))
    )
    CompositionLocalProvider(LocalAccentPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography(),
            content = content
        )
    }
}
