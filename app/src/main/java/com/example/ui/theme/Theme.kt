package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val DarkColorScheme = darkColorScheme(
    primary = BrandPrimary,
    onPrimary = OnBrandPrimary,
    primaryContainer = BrandPrimaryContainer,
    onPrimaryContainer = OnBrandPrimaryContainer,
    secondary = BrandSecondary,
    onSecondary = OnBrandSecondary,
    secondaryContainer = BrandSecondaryContainer,
    onSecondaryContainer = OnBrandSecondaryContainer,
    tertiary = StatusWarning,
    onTertiary = OnStatusWarning,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = SurfaceElevated,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceVariant,
    surfaceContainerHighest = SurfaceCardHover,
    error = StatusError,
    onError = OnStatusError,
    errorContainer = StatusErrorContainer,
    onErrorContainer = OnStatusErrorContainer,
    outline = BorderStrong,
    outlineVariant = BorderDefault
)

/**
 * LocalCast intentionally uses a cohesive OLED Dark theme tailored for mobile casting
 * and 10-foot Android TV viewing in low-light living-room environments.
 */
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalSpacing provides AppSpacing) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            typography = Typography,
            shapes = LocalCastShapes,
            content = content
        )
    }
}
