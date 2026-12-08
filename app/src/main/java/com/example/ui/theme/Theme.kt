package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PowerOnDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = VoltAmber,
    onSecondary = ObsidianVoid,
    secondaryContainer = VoltAmberContainer,
    onSecondaryContainer = VoltAmber,
    tertiary = EmeraldPower,
    onTertiary = ObsidianVoid,
    tertiaryContainer = EmeraldPowerContainer,
    onTertiaryContainer = EmeraldPower,
    error = CrimsonAlert,
    onError = ObsidianVoid,
    errorContainer = CrimsonAlertContainer,
    onErrorContainer = CrimsonAlert,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianPanel,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianBorder,
    outlineVariant = ObsidianPanelElevated
)

val PowerOnShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PowerOnTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PowerOnDarkColorScheme,
        typography = PowerOnTypography,
        shapes = PowerOnShapes,
        content = content
    )
}
