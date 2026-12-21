
package com.example.preppal

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PrepPalColors = lightColorScheme(
    primary = Color(0xFF256B4D),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFDCEFE4),
    onPrimaryContainer = Color(0xFF143C2B),

    secondary = Color(0xFF56806A),

    background = Color(0xFFF7FAF7),
    onBackground = Color(0xFF202923),

    surface = Color(0xFFF7FAF7),
    onSurface = Color(0xFF202923),

    surfaceVariant = Color(0xFFE9F1EA),
    onSurfaceVariant = Color(0xFF4D5D52),

    surfaceContainerLow = Color(0xFFF1F6F1),
    surfaceContainer = Color(0xFFE9F1EA),
    surfaceContainerHigh = Color(0xFFE2EBE2),
    surfaceContainerHighest = Color(0xFFDCEFE4),


    outline = Color(0xFF90A99B),
    outlineVariant = Color(0xFFCDDCD1),

    error = Color(0xFFB3261E)
)

@Composable
fun PrepPalColorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PrepPalColors,
        content = content
    )
}
