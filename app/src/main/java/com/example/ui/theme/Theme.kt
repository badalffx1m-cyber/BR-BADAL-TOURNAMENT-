package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BadalColorScheme = darkColorScheme(
    primary = AzureBlue,
    onPrimary = Color.White,
    primaryContainer = NavyElevated,
    onPrimaryContainer = CyberGold,
    secondary = GoldCoin,
    onSecondary = TextDark,
    secondaryContainer = Color(0xFF3A300A),
    onSecondaryContainer = GoldBanner,
    tertiary = EmeraldWin,
    onTertiary = Color.White,
    background = NavyDeep,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NavyDeep,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavyElevated,
    surfaceContainerHigh = Color(0xFF1B4374),
    outline = NavyCardBorder,
    error = CrimsonAlert,
    onError = Color.White
)

private val BadalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BadalTournamentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BadalColorScheme,
        typography = AppTypography,
        shapes = BadalShapes,
        content = content
    )
}
