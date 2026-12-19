package com.goodgiftdigital.agent.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GgdDarkColorScheme = darkColorScheme(
    primary = GgdOrange,
    onPrimary = GgdOnPrimary,
    primaryContainer = GgdOrangeDeep,
    onPrimaryContainer = GgdOnBackground,
    secondary = GgdOrangeAccent,
    onSecondary = GgdOnPrimary,
    secondaryContainer = GgdWarningContainer,
    onSecondaryContainer = GgdOrangeAccent,
    tertiary = GgdSuccess,
    onTertiary = GgdOnPrimary,
    tertiaryContainer = GgdSuccessContainer,
    onTertiaryContainer = GgdSuccess,
    background = GgdBackground,
    onBackground = GgdOnBackground,
    surface = GgdSurface,
    onSurface = GgdOnSurface,
    surfaceVariant = GgdSurfaceHigh,
    onSurfaceVariant = GgdOnSurfaceMuted,
    surfaceContainerLowest = GgdBackground,
    surfaceContainerLow = GgdSurface,
    surfaceContainer = GgdSurfaceHigh,
    surfaceContainerHigh = GgdSurfaceHighest,
    surfaceContainerHighest = GgdSurfaceHighest,
    outline = GgdOutline,
    outlineVariant = GgdOutlineSubtle,
    error = GgdDanger,
    onError = GgdOnBackground,
    errorContainer = GgdDangerContainer,
    onErrorContainer = GgdDanger
)

private val GgdShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun GgdAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GgdDarkColorScheme,
        typography = GgdTypography,
        shapes = GgdShapes,
        content = content
    )
}
