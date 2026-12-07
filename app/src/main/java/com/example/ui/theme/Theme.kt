package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PieroloDarkColorScheme = darkColorScheme(
    primary = EmeraldBull,
    onPrimary = ObsidianBg,
    primaryContainer = EmeraldBullDim,
    onPrimaryContainer = TextPrimary,
    secondary = AmberGold,
    onSecondary = ObsidianBg,
    secondaryContainer = AmberGoldDim,
    onSecondaryContainer = TextPrimary,
    tertiary = CyanAccent,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = CrimsonBear,
    onError = TextPrimary,
    errorContainer = CrimsonBearDim,
    onErrorContainer = TextPrimary
)

private val PieroloShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PieroloTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PieroloDarkColorScheme,
        typography = PieroloTypography,
        shapes = PieroloShapes,
        content = content
    )
}
