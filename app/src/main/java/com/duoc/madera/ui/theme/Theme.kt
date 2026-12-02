package com.duoc.madera.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = WoodPrimary,
    onPrimary = Color.White,
    primaryContainer = WoodPrimaryContainer,
    onPrimaryContainer = WoodOnContainer,
    secondary = WoodSecondary,
    onSecondary = Color.White,
    secondaryContainer = WoodSecondaryContainer,
    onSecondaryContainer = WoodOnContainer,
    background = WoodBackground,
    surface = WoodSurface,
    surfaceVariant = WoodSurfaceVariant,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = WoodCardBorder,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8F3EB),
    surfaceContainer = Color(0xFFF3EDE3),
    surfaceContainerHigh = Color(0xFFEFE8DD),
    surfaceContainerHighest = Color(0xFFEADFD4),
    outlineVariant = Color(0xFFE6DCCF),
)

@Composable
fun EnciclopediaMaderasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
