package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NgoniDarkColorScheme = darkColorScheme(
    primary = NgoniGold,
    onPrimary = NgoniDarkInk,
    primaryContainer = NgoniSurfaceVariant,
    onPrimaryContainer = NgoniGold,
    secondary = NgoniOrange,
    onSecondary = NgoniDarkInk,
    secondaryContainer = NgoniSurfaceVariant,
    onSecondaryContainer = NgoniText,
    tertiary = NgoniGreen,
    onTertiary = NgoniDarkInk,
    background = NgoniBg,
    onBackground = NgoniText,
    surface = NgoniSurface,
    onSurface = NgoniText,
    surfaceVariant = NgoniSurfaceVariant,
    onSurfaceVariant = NgoniMuted,
    outline = NgoniLine,
    error = NgoniRed,
    onError = NgoniText
)

private val NgoniShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun NgoniTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NgoniDarkColorScheme,
        typography = NgoniTypography,
        shapes = NgoniShapes,
        content = content
    )
}
