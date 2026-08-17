package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LuxuryLightColorScheme = lightColorScheme(
    primary = LuxuryNavy,
    onPrimary = LuxuryWhite,
    primaryContainer = LuxuryNavyLight,
    onPrimaryContainer = LuxuryCream,
    secondary = LuxuryGold,
    onSecondary = LuxuryBlack,
    secondaryContainer = LuxurySand,
    onSecondaryContainer = LuxuryNavy,
    tertiary = LuxuryBurgundy,
    onTertiary = LuxuryWhite,
    background = LuxuryCream,
    onBackground = LuxuryBlack,
    surface = LuxuryWhite,
    onSurface = LuxuryBlack,
    surfaceVariant = LuxuryCream,
    onSurfaceVariant = LuxuryNavy,
    outline = LuxurySand,
    outlineVariant = LuxuryGrey
)

private val LuxuryDarkColorScheme = darkColorScheme(
    primary = LuxuryCream,
    onPrimary = LuxuryNavy,
    primaryContainer = LuxurySand,
    onPrimaryContainer = LuxuryBlack,
    secondary = LuxuryGold,
    onSecondary = LuxuryBlack,
    secondaryContainer = LuxuryNavyLight,
    onSecondaryContainer = LuxuryCream,
    tertiary = LuxuryBurgundy,
    onTertiary = LuxuryWhite,
    background = LuxuryNavy,
    onBackground = LuxuryWhite,
    surface = LuxuryNavy,
    onSurface = LuxuryWhite,
    surfaceVariant = LuxuryNavyLight,
    onSurfaceVariant = LuxuryCream,
    outline = LuxuryGrey,
    outlineVariant = LuxurySand
)

@Composable
fun LuxuryFashionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Preserve the classic light-luxury theme aesthetic by default,
    // but adapt elegantly if the user has system dark theme enabled.
    val colorScheme = if (darkTheme) LuxuryDarkColorScheme else LuxuryLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
