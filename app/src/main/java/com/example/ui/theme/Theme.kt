package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MrvnDarkColorScheme = darkColorScheme(
    primary = MrvnPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B1F7A),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = MrvnBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF172D6B),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = MrvnCyan,
    onTertiary = Color(0xFF042F3D),
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFCFFAFE),
    background = MrvnVoid,
    onBackground = MrvnTextPrimaryDark,
    surface = MrvnSurfaceDark,
    onSurface = MrvnTextPrimaryDark,
    surfaceVariant = MrvnSurfaceElevated,
    onSurfaceVariant = MrvnTextSecondaryDark,
    surfaceContainerLowest = MrvnVoid,
    surfaceContainerLow = MrvnSurfaceDark,
    surfaceContainer = MrvnSurfaceElevated,
    surfaceContainerHigh = MrvnSurfaceHigh,
    outline = MrvnOutlineDark,
    outlineVariant = Color(0xFF28204B),
    error = MrvnRose,
    onError = Color.White
)

private val MrvnLightColorScheme = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF0891B2),
    onTertiary = Color.White,
    background = MrvnLightBackground,
    onBackground = MrvnTextPrimaryLight,
    surface = MrvnLightSurface,
    onSurface = MrvnTextPrimaryLight,
    surfaceVariant = MrvnLightSurfaceVariant,
    onSurfaceVariant = MrvnTextSecondaryLight,
    outline = MrvnLightOutline,
    outlineVariant = Color(0xFFE7E2F7),
    error = Color(0xFFE11D48),
    onError = Color.White
)

val MrvnShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object MrvnGradients {
    val BrandGradient = Brush.linearGradient(
        colors = listOf(MrvnPurpleBright, MrvnPurple, MrvnBlue)
    )
    val CardGlowGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF2A1B54), Color(0xFF131A40))
    )
    val CyanBlueGradient = Brush.linearGradient(
        colors = listOf(MrvnBlue, MrvnCyan)
    )
    val SuccessGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF059669), MrvnEmerald)
    )
}

@Composable
fun MrvnBuilderTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MrvnDarkColorScheme else MrvnLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MrvnTypography,
        shapes = MrvnShapes,
        content = content
    )
}
