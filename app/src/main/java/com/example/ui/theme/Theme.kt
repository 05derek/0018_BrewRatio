package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BrewRatioCoolorsLightColorScheme = lightColorScheme(
    primary = DustyRose,
    onPrimary = Color.White,
    primaryContainer = ChampagneMist,
    onPrimaryContainer = CharcoalEspresso,
    secondary = KhakiBeige,
    onSecondary = CharcoalEspresso,
    secondaryContainer = SandSoft,
    onSecondaryContainer = CharcoalEspresso,
    tertiary = GreyOlive,
    onTertiary = Color.White,
    background = CreamCanvas,
    onBackground = CharcoalEspresso,
    surface = AlabasterCard,
    onSurface = CharcoalEspresso,
    surfaceVariant = SandSurface,
    onSurfaceVariant = MutedTaupe,
    outline = KhakiBeige,
    error = TerracottaError,
    onError = Color.White
)

val BrewRatioShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BrewRatioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BrewRatioCoolorsLightColorScheme,
        typography = BrewRatioTypography,
        shapes = BrewRatioShapes,
        content = content
    )
}
