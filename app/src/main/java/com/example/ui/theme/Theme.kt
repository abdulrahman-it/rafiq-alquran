package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = QuranPrimary,
    secondary = QuranSecondary,
    tertiary = QuranAccent,
    background = QuranDarkBackground,
    surface = QuranDarkCard,
    onPrimary = QuranDarkText,
    onSecondary = QuranDarkText,
    onBackground = QuranDarkText,
    onSurface = QuranDarkText
)

private val LightColorScheme = lightColorScheme(
    primary = QuranPrimary,
    secondary = QuranSecondary,
    tertiary = QuranAccent,
    background = QuranBackground,
    surface = QuranCard,
    onPrimary = Color.White,
    onSecondary = QuranText,
    onBackground = QuranText,
    onSurface = QuranText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
