package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MonochromeDarkColorScheme = darkColorScheme(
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

private val MonochromeLightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = OffWhite,
    onPrimaryContainer = PureBlack,
    secondary = SurfaceElevated,
    onSecondary = PureWhite,
    secondaryContainer = OffWhite,
    onSecondaryContainer = PureBlack,
    tertiary = MutedGray,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = OffWhite,
    onSurface = PureBlack,
    surfaceVariant = OffWhite,
    onSurfaceVariant = MutedGray,
    outline = BorderStrong,
    outlineVariant = BorderSubtle,
    error = PureBlack,
    onError = PureWhite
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
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MonochromeDarkColorScheme else MonochromeLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LiminalityTypography,
        shapes = LiminalityShapes,
        content = content
    )
}
