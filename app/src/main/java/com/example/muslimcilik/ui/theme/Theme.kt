package com.example.muslimcilik.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color   // <-- ini yang hilang tadi

private val LightColorScheme = lightColorScheme(
    primary = DarkGreenPrimary,
    secondary = GoldAccent,
    background = LightGreenBg,
    surface = WhiteCard,
    onPrimary = Color.White,
    onBackground = TextPrimary
)

@Composable
fun MuslimCilikTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
        content = content
    )
}
