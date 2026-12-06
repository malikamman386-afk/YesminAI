package com.yesmin.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = PurpleAccent,
    onPrimary = Color.White,
    secondary = PinkGlow,
    onSecondary = Color.Black,
    background = BlackBg,
    onBackground = Color(0xFFF5E9FF),
    surface = CardDark,
    onSurface = Color(0xFFF5E9FF),
    surfaceVariant = DeepPurple,
    onSurfaceVariant = SoftPink,
    primaryContainer = DeepPurple,
    onPrimaryContainer = SoftPink
)

private val LightScheme = lightColorScheme(
    primary = PurpleAccent,
    onPrimary = Color.White,
    secondary = PinkGlow,
    onSecondary = Color.White,
    background = LightBg,
    onBackground = TextDark,
    surface = LightCard,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFF1E6FF),
    onSurfaceVariant = DeepPurple,
    primaryContainer = Color(0xFFEBDAFF),
    onPrimaryContainer = DeepPurple
)

@Composable
fun YesminTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        content = content
    )
}
