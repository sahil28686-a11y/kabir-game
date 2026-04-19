package com.kabir.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = YellowPrimary,
    secondary = CoralRed,
    tertiary = SkyBlue,
    background = White,
    surface = White,
    onPrimary = Black,
    onSecondary = White,
    onBackground = Black,
    onSurface = Black,
)

@Composable
fun KabirGameTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}
