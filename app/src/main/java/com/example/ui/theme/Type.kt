package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Bundled Google Font (Plus Jakarta Sans Regular) via font-util for crisp brand/tagline
 * display accents at Regular weight (avoids synthetic faux-bold distortion).
 */
val BrandDisplayFont: FontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

/**
 * Uses Android's built-in multi-weight system sans-serif stack (Roboto + Noto Sans Indic),
 * which ships genuine Regular, Medium, SemiBold, and Bold weights for Telugu, Hindi, Tamil,
 * Kannada, Spanish, English, digits, and ₹ rupee symbol across all Android devices — ensuring
 * crystal-clear text with zero thin faux-bold or missing-glyph boxes.
 */
val NotoTeluguFont: FontFamily = FontFamily.SansSerif
val JakartaFont: FontFamily = FontFamily.SansSerif

private val CrispPlatformStyle = PlatformTextStyle(includeFontPadding = true)
private val CrispLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

// Balanced Material 3 crystal-clear typography scale (all 15 slots)
val SahayamTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    displayMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    displaySmall = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    headlineLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    headlineMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    headlineSmall = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    titleLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    titleMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    titleSmall = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    bodyLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    bodyMedium = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    bodySmall = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    labelLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    labelMedium = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    labelSmall = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    )
)
