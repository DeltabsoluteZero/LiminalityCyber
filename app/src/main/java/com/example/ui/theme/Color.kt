package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = SurfaceElevated,
    onPrimaryContainer = PureWhite,
    secondary = OffWhite,
    onSecondary = PureBlack,
    secondaryContainer = SurfaceCard,
    onSecondaryContainer = PureWhite,
    tertiary = NeutralGray,
    onTertiary = PureBlack,
    tertiaryContainer = DimSurface,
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
    outline = BorderStrong,
    outlineVariant = BorderSubtle,
    inverseSurface = PureWhite,
    inverseOnSurface = PureBlack,
    inversePrimary = MutedGray,
    error = PureWhite,
    onError = PureBlack,
    errorContainer = SurfaceElevated,
    onErrorContainer = OffWhite
)

private val LightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = OffWhite,
    onPrimaryContainer = PureBlack,
    secondary = SurfaceElevated,
    onSecondary = PureWhite,
    secondaryContainer = OffWhite,
    onSecondaryContainer = PureBlack,
    background = PureWhite,
    onBackground = PureBlack,
    surface = OffWhite,
    onSurface = PureBlack,
    surfaceVariant = OffWhite,
    onSurfaceVariant = MutedGray,
    outline = BorderStrong,
    outlineVariant = BorderSubtle
)

@Composable
fun LiminalityCyberTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
