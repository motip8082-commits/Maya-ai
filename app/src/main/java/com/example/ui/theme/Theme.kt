package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MayaColorScheme = darkColorScheme(
    primary = MayaElectricBlue,
    onPrimary = MayaNavyDeep,
    primaryContainer = MayaPurpleDeep,
    onPrimaryContainer = MayaTextPrimary,
    secondary = MayaVioletGlow,
    onSecondary = MayaTextPrimary,
    secondaryContainer = MayaCardElevated,
    onSecondaryContainer = MayaElectricBlue,
    tertiary = MayaCyberCyan,
    onTertiary = MayaNavyDeep,
    background = MayaNavyDeep,
    onBackground = MayaTextPrimary,
    surface = MayaNavySurface,
    onSurface = MayaTextPrimary,
    surfaceVariant = MayaCardGlass,
    onSurfaceVariant = MayaTextSecondary,
    outline = MayaNeonBorder,
    outlineVariant = MayaVioletBorder,
    error = MayaErrorRed,
    onError = MayaTextPrimary
)

val MayaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MayaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MayaColorScheme,
        typography = MayaTypography,
        shapes = MayaShapes,
        content = content
    )
}
