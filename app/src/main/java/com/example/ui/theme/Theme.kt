package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RewardBeeColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandPrimaryContainer,
    onPrimaryContainer = BrandOnPrimaryContainer,
    secondary = BrandSecondary,
    onSecondary = BrandOnSecondary,
    secondaryContainer = BrandSecondaryContainer,
    onSecondaryContainer = BrandOnSecondaryContainer,
    tertiary = BrandTertiary,
    onTertiary = BrandOnTertiary,
    tertiaryContainer = BrandTertiaryContainer,
    onTertiaryContainer = BrandOnTertiaryContainer,
    background = PastelBgTop,
    onBackground = InkDark,
    surface = CardSurface,
    onSurface = InkDark,
    surfaceVariant = CardSurfaceTinted,
    onSurfaceVariant = InkMuted,
    outline = OutlineSubtle,
    outlineVariant = OutlineSubtle
)

val RewardBeeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RewardBeeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RewardBeeColorScheme,
        typography = RewardBeeTypography,
        shapes = RewardBeeShapes,
        content = content
    )
}
