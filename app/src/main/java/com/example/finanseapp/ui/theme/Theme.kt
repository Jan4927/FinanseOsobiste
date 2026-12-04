package com.example.finanseapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB7F0B9),
    onPrimaryContainer = Color(0xFF002106),
    secondary = Color(0xFF52634F),
    tertiary = Color(0xFF38656A)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CD49E),
    onPrimary = Color(0xFF003910),
    primaryContainer = Color(0xFF14521F),
    onPrimaryContainer = Color(0xFFB7F0B9),
    secondary = Color(0xFFB9CCB4),
    tertiary = Color(0xFFA0CFD4)
)

@Composable
fun FinanseAppTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
