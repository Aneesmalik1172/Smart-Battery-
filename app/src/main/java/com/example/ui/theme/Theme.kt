package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SmartBatteryLightScheme = lightColorScheme(
    primary = ElectricEmerald,
    onPrimary = PureWhite,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDim,
    secondary = CyberCyan,
    onSecondary = PureWhite,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyberCyan,
    tertiary = SolarAmber,
    onTertiary = PureWhite,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = SolarAmber,
    error = ThermalCoral,
    onError = PureWhite,
    errorContainer = CoralContainer,
    onErrorContainer = ThermalCoral,
    background = PureWhite,
    onBackground = TextPrimary,
    surface = LightSurface,
    onSurface = TextPrimary,
    surfaceVariant = LightCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightCardElevated,
    outline = HairlineBorder,
    outlineVariant = HairlineSubtle
)

val SmartBatteryShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartBatteryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmartBatteryLightScheme,
        typography = Typography,
        shapes = SmartBatteryShapes,
        content = content
    )
}
