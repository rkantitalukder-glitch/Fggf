package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GlassDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepSpaceDark,
    primaryContainer = NeonCyanDeep,
    onPrimaryContainer = SoftWhite,
    secondary = NeonPurple,
    onSecondary = SoftWhite,
    secondaryContainer = DeepSpaceElevated,
    onSecondaryContainer = SoftWhite,
    tertiary = SuccessGreen,
    onTertiary = DeepSpaceDark,
    background = DeepSpaceDark,
    onBackground = SoftWhite,
    surface = DeepSpaceSurface,
    onSurface = SoftWhite,
    surfaceVariant = DeepSpaceElevated,
    onSurfaceVariant = MutedSlate,
    outline = GlassBorderHighlight,
    error = ErrorCoral,
    onError = SoftWhite
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun CookieEditorProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GlassDarkColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
