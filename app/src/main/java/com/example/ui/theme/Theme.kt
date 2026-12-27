package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WorkshopDarkColorScheme = darkColorScheme(
    primary = SolderAmber,
    onPrimary = InkOnAccent,
    primaryContainer = SolderAmberDark,
    onPrimaryContainer = SolderAmberBright,
    secondary = ScopeCyan,
    onSecondary = InkOnAccent,
    secondaryContainer = ScopeCyanDark,
    onSecondaryContainer = ScopeCyanBright,
    tertiary = PcbEmerald,
    onTertiary = InkOnAccent,
    tertiaryContainer = PcbEmeraldDark,
    onTertiaryContainer = PcbEmerald,
    background = BenchCanvas,
    onBackground = InkPrimary,
    surface = BenchSurface,
    onSurface = InkPrimary,
    surfaceVariant = BenchSurfaceElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = BenchCanvas,
    surfaceContainerLow = BenchSurface,
    surfaceContainer = BenchSurfaceElevated,
    surfaceContainerHigh = BenchSurfaceHighest,
    surfaceContainerHighest = BenchOutlineSubtle,
    outline = BenchOutline,
    outlineVariant = BenchOutlineSubtle,
    error = AlertCrimson,
    onError = InkPrimary,
    errorContainer = AlertCrimsonDark,
    onErrorContainer = InkPrimary
)

val WorkshopShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CircuitBenchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WorkshopDarkColorScheme,
        typography = WorkshopTypography,
        shapes = WorkshopShapes,
        content = content
    )
}
