package com.puntoventa.shopping.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ShoppingColorScheme = darkColorScheme(
    primary = Color(0xFF00E676),
    onPrimary = Color(0xFF0A0A0F),
    secondary = Color(0xFF00F0FF),
    background = Color(0xFF0A0A0F),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF14141F),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1E1E2E),
    onSurfaceVariant = Color(0xFFA0A0B8),
    error = Color(0xFFFF6B6B),
)

@Composable
fun ShoppingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShoppingColorScheme,
        content = content
    )
}
