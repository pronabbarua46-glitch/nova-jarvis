package com.nova.jarvis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NovaBackground = Color(0xFF05080F)
val NovaSurface = Color(0xFF0C1622)
val NovaSurfaceVariant = Color(0xFF13233A)
val NovaCyan = Color(0xFF2DE2FF)
val NovaBlue = Color(0xFF1E88E5)
val NovaMint = Color(0xFF7CFFCB)
val NovaText = Color(0xFFE6F6FF)
val NovaMuted = Color(0xFF7F97B0)
val NovaError = Color(0xFFFF5C7A)

private val NovaDarkScheme = darkColorScheme(
    primary = NovaCyan,
    onPrimary = Color(0xFF00222B),
    secondary = NovaBlue,
    tertiary = NovaMint,
    background = NovaBackground,
    onBackground = NovaText,
    surface = NovaSurface,
    onSurface = NovaText,
    surfaceVariant = NovaSurfaceVariant,
    onSurfaceVariant = NovaMuted,
    secondaryContainer = NovaSurfaceVariant,
    error = NovaError
)

/** JARVIS look is always dark. Dynamic colors are off to keep rendering consistent and light. */
@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NovaDarkScheme, content = content)
}
