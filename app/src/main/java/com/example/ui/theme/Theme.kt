package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Intentionally high-contrast warm light theme optimized for elderly legibility and outdoor glare
private val SahayamColorScheme = lightColorScheme(
    primary = SugarRed,
    onPrimary = SurfaceWhite,
    primaryContainer = SugarRedTint,
    onPrimaryContainer = SugarRedDark,
    secondary = BpBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = BpBlueTint,
    onSecondaryContainer = BpBlueDark,
    tertiary = MedGreen,
    onTertiary = SurfaceWhite,
    tertiaryContainer = MedGreenTint,
    onTertiaryContainer = MedGreenDark,
    background = WarmPaperBg,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftCreamSurface,
    onSurfaceVariant = InkSecondary,
    outline = BorderStone,
    error = EmergencyCrimson,
    onError = SurfaceWhite
)

private val SahayamShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun SahayamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SahayamColorScheme,
        typography = SahayamTypography,
        shapes = SahayamShapes,
        content = content
    )
}
