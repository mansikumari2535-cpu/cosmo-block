package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CosmoDarkColorScheme = darkColorScheme(
    primary = CosmoCyan,
    onPrimary = SpaceVoid,
    primaryContainer = CosmoCyanDim,
    onPrimaryContainer = TextPrimary,
    secondary = CosmoViolet,
    onSecondary = TextPrimary,
    secondaryContainer = SpacePanelElevated,
    onSecondaryContainer = CosmoVioletBright,
    tertiary = SolarAmber,
    onTertiary = SpaceVoid,
    background = SpaceVoid,
    onBackground = TextPrimary,
    surface = SpaceAbyss,
    onSurface = TextPrimary,
    surfaceVariant = SpacePanel,
    onSurfaceVariant = TextSecondary,
    outline = SpaceBorder,
    error = CrimsonAlert,
    onError = TextPrimary
)

private val CosmoShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun CosmoBlockTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmoDarkColorScheme,
        typography = CosmoTypography,
        shapes = CosmoShapes,
        content = content
    )
}
