package com.prithwishdas.chrono.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ChronoColorScheme = darkColorScheme(
    primary = Frost,
    onPrimary = Midnight,
    background = Midnight,
    onBackground = Frost,
    surface = DeepBlue,
    onSurface = Frost
)

@Composable
fun ChronoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChronoColorScheme,
        content = content
    )
}