package com.sta.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = HolocronYellow,
    onPrimary = SpaceBlack,
    primaryContainer = HolocronYellowDark,
    onPrimaryContainer = SpaceBlack,
    secondary = MutedBlue,
    background = SpaceBlack,
    onBackground = StarWhite,
    surface = SpaceSurface,
    onSurface = StarWhite,
    surfaceVariant = SpaceSurfaceVariant,
    onSurfaceVariant = StarWhite,
    error = GalacticRed,
)

@Composable
fun HolocronTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content,
    )
}
