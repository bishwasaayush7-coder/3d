package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HamroDarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = EspressoVoid,
    primaryContainer = AmberContainer,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = EspressoVoid,
    secondaryContainer = EspressoElevated,
    onSecondaryContainer = GoldLight,
    tertiary = CopperDeep,
    onTertiary = CreamText,
    background = EspressoBase,
    onBackground = CreamText,
    surface = EspressoCard,
    onSurface = CreamText,
    surfaceVariant = EspressoElevated,
    onSurfaceVariant = StoneMuted,
    surfaceContainerLowest = EspressoVoid,
    surfaceContainerLow = EspressoBase,
    surfaceContainer = EspressoCard,
    surfaceContainerHigh = EspressoElevated,
    surfaceContainerHighest = Color(0xFF30241A),
    outline = EspressoGlassStroke,
    outlineVariant = SubtleGlassStroke,
    error = NonVegRed,
    onError = CreamText
)

private val HamroShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HamroCafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HamroDarkColorScheme,
        typography = HamroTypography,
        shapes = HamroShapes,
        content = content
    )
}
