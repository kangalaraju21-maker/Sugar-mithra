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

// Complete Material 3 elderly-first crystal-clear typography scale (all 15 slots)
val SahayamTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 50.sp,
        letterSpacing = 0.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    displayMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    displaySmall = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    headlineLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    headlineMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    headlineSmall = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    titleLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 31.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    titleMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    titleSmall = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    bodyLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    bodyMedium = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    bodySmall = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    labelLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    labelMedium = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    ),
    labelSmall = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle,
        lineHeightStyle = CrispLineHeightStyle
    )
)
