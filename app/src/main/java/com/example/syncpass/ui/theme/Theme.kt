package com.example.syncpass.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TemaClaro = lightColorScheme(
    primary = Color(0xFF3B4FD8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF0A1470),

    secondaryContainer = Color(0xFFE8EAFA),
    onSecondaryContainer = Color(0xFF26316F),
    tertiary = Color(0xFFE8604C),

    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF181B25),
    surface = Color.White,
    onSurface = Color(0xFF181B25),
    onSurfaceVariant = Color(0xFF4D5565),
    outline = Color(0xFF747C8D)
)

private val TemaOscuro = darkColorScheme(
    primary = Color(0xFFB8C0FF),
    onPrimary = Color(0xFF1A2280),
    primaryContainer = Color(0xFF2F3CB0),
    onPrimaryContainer = Color(0xFFDDE1FF),

    secondaryContainer = Color(0xFF343D70),
    onSecondaryContainer = Color(0xFFE2E5FF),
    tertiary = Color(0xFFFFB4A6),

    background = Color(0xFF12141C),
    onBackground = Color(0xFFECECF5),
    surface = Color(0xFF1D202B),
    onSurface = Color(0xFFECECF5),
    onSurfaceVariant = Color(0xFFE2E5FF),
    outline = Color(0xFF9198AA)
)
@Composable
fun SyncpassTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) TemaOscuro else TemaClaro,
        content = content
    )
}