package com.gatix.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.gatix.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A2D66),
    onPrimaryContainer = Color(0xFFDCE4FF),

    secondary = BrandPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2F1E5C),
    onSecondaryContainer = Color(0xFFE8DEFF),

    tertiary = BrandLavender,
    onTertiary = Color(0xFF17102D),

    background = DarkBackground,
    onBackground = DarkTextPrimary,

    surface = DarkSurface,
    onSurface = DarkTextPrimary,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,

    outline = DarkBorder,
    outlineVariant = Color(0xFF1F2B44),

    error = StatusRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8FF),
    onPrimaryContainer = Color(0xFF102A7A),

    secondary = BrandPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE6FF),
    onSecondaryContainer = Color(0xFF311473),

    tertiary = BrandLavender,
    onTertiary = Color(0xFF17102D),

    background = LightBackground,
    onBackground = LightTextPrimary,

    surface = LightSurface,
    onSurface = LightTextPrimary,

    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,

    outline = LightBorder,
    outlineVariant = Color(0xFFE6EAF5),

    error = StatusRed,
    onError = Color.White
)

private val GatiXMaterialShapes = Shapes(
    small = RoundedCornerShape(GatiXShapes.Small),
    medium = RoundedCornerShape(GatiXShapes.Medium),
    large = RoundedCornerShape(GatiXShapes.Large),
    extraLarge = RoundedCornerShape(GatiXShapes.ExtraLarge)
)

@Composable
fun GatiXTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    GatiXTheme(darkTheme = darkTheme, content = content)
}

@Composable
fun GatiXTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GatiXTypography,
        shapes = GatiXMaterialShapes,
        content = content
    )
}
