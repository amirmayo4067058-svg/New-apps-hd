package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TidyLightColors = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = Color.White,
    primaryContainer = SkyContainer,
    onPrimaryContainer = SkyPrimaryDark,
    secondary = MintAccent,
    onSecondary = Color.White,
    secondaryContainer = MintContainer,
    onSecondaryContainer = DeepInk,
    tertiary = SunnyGold,
    onTertiary = DeepInk,
    tertiaryContainer = Color(0xFFFFF3C4),
    onTertiaryContainer = DeepInk,
    background = CreamSurface,
    onBackground = DeepInk,
    surface = CreamCard,
    onSurface = DeepInk,
    surfaceVariant = Color(0xFFF3E8D2),
    onSurfaceVariant = SoftInk,
    outline = CreamBorder,
    error = DangerRed,
    onError = Color.White,
)

private val TidyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TidyCraftTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TidyLightColors,
        typography = TidyCraftTypography,
        shapes = TidyShapes,
        content = content,
    )
}
