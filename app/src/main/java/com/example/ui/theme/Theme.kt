package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MonochromeDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = DimSurface,
    onPrimaryContainer = PureWhite,
    secondary = OffWhite,
    onSecondary = PureBlack,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = OffWhite,
    tertiary = NeutralGray,
    onTertiary = PureBlack,
    tertiaryContainer = SurfaceCard,
    onTertiaryContainer = OffWhite,
    background = PureBlack,
    onBackground = PureWhite,
    surface = SurfaceDark,
    onSurface = PureWhite,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = NeutralGray,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = DimSurface,
    outline = BorderSubtle,
    outlineVariant = BorderSubtle,
    error = PureWhite,
    onError = PureBlack,
    errorContainer = DimSurface,
    onErrorContainer = PureWhite
)

val LiminalityShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LiminalityCyberTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MonochromeDarkColorScheme,
        typography = LiminalityTypography,
        shapes = LiminalityShapes,
        content = content
    )
}
