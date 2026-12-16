package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val PureBlack = Color(0xFF000000)
val SurfaceDark = Color(0xFF0E0E10)
val SurfaceCard = Color(0xFF161618)
val SurfaceElevated = Color(0xFF202024)
val BorderSubtle = Color(0xFF2C2C32)
val BorderStrong = Color(0xFF52525B)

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
