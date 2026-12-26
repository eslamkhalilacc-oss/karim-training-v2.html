package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = Color(0xFF3E5248),
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = InkLight,
    tertiary = MuscleTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = MuscleTerracottaSoft,
    onTertiaryContainer = Color(0xFF6B210B),
    background = BgLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = MutedLight,
    outline = OutlineLight,
    outlineVariant = OutlineSubtleLight,
    inverseSurface = InkLight,
    inverseOnSurface = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDarkTheme,
    onPrimary = EmeraldOnPrimaryDarkTheme,
    primaryContainer = EmeraldContainerDarkTheme,
    onPrimaryContainer = EmeraldOnContainerDarkTheme,
    secondary = Color(0xFFAABBB2),
    onSecondary = Color(0xFF1A2921),
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = InkDark,
    tertiary = MuscleTerracottaDarkTheme,
    onTertiary = Color(0xFF4A1506),
    tertiaryContainer = Color(0xFF5A2010),
    onTertiaryContainer = Color(0xFFFFD6C8),
    background = BgDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = MutedDark,
    outline = OutlineDark,
    outlineVariant = Color(0xFF26302B),
    inverseSurface = InkDark,
    inverseOnSurface = BgDark,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun KarimTrainingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
