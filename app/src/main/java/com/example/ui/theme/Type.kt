package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Uses Android's built-in crisp system sans-serif stack (Roboto + Noto Sans Telugu),
 * which includes true Regular, Medium, SemiBold, and Bold weights for BOTH Telugu
 * and English/digits — avoiding thin faux-bold or missing-glyph fallbacks.
 */
val NotoTeluguFont: FontFamily = FontFamily.SansSerif
val JakartaFont: FontFamily = FontFamily.SansSerif

private val CrispPlatformStyle = PlatformTextStyle(includeFontPadding = true)

// Elderly-first ultra-clear, high-legibility typography scale
val SahayamTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 48.sp,
        letterSpacing = 0.sp,
        platformStyle = CrispPlatformStyle
    ),
    headlineLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 42.sp,
        letterSpacing = 0.1.sp,
        platformStyle = CrispPlatformStyle
    ),
    headlineMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle
    ),
    titleLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 35.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle
    ),
    titleMedium = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.15.sp,
        platformStyle = CrispPlatformStyle
    ),
    bodyLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 31.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle
    ),
    bodyMedium = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle
    ),
    labelLarge = TextStyle(
        fontFamily = NotoTeluguFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle
    ),
    labelMedium = TextStyle(
        fontFamily = JakartaFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.2.sp,
        platformStyle = CrispPlatformStyle
    )
)
