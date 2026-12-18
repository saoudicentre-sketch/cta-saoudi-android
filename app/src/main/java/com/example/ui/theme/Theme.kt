package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ObsidianGlowColorScheme = darkColorScheme(
    primary = Blue600,
    onPrimary = Color.White,
    primaryContainer = Blue700,
    onPrimaryContainer = Color.White,
    secondary = Blue500,
    onSecondary = Color.White,
    secondaryContainer = PanelBg2,
    onSecondaryContainer = TextPrimary,
    tertiary = Emerald500,
    onTertiary = Color.Black,
    background = SlateBg,
    onBackground = TextPrimary,
    surface = PanelBg,
    onSurface = TextPrimary,
    surfaceVariant = PanelBg2,
    onSurfaceVariant = TextSecondary,
    outline = BorderLine,
    outlineVariant = BorderInput,
    error = Red500,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CtaSaoudiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ObsidianGlowColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
