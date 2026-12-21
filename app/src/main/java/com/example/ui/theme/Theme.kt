package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Locked Sahayam Teal light theme optimized for elderly legibility and clarity
private val SahayamColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = SurfaceWhite,
    primaryContainer = TealTint,
    onPrimaryContainer = TealGradientDark,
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
