package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MetroDarkColorScheme = darkColorScheme(
    primary = StreetAmber,
    onPrimary = TextPrimary,
    primaryContainer = StreetAmberDark,
    onPrimaryContainer = TextPrimary,
    secondary = MetroCyan,
    onSecondary = MidnightBg,
    secondaryContainer = CardSurfaceElevated,
    onSecondaryContainer = MetroCyan,
    tertiary = CoinGold,
    onTertiary = MidnightBg,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = DeepSlate,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderGlow,
    error = DangerRed,
    onError = TextPrimary
)

private val MetroShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MetroRunnerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MetroDarkColorScheme,
        typography = AppTypography,
        shapes = MetroShapes,
        content = content
    )
}
