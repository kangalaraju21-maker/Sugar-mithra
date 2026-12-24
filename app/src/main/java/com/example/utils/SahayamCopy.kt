package com.example.utils

import androidx.compose.runtime.compositionLocalOf

/**
 * Current active app language provided at root of Sahayam.
 * Default is strictly English (AppLanguage.EN) with NO mixed-language labels.
 */
val LocalSahayamLang = compositionLocalOf { AppLanguage.EN }

/**
 * Current active country mode provided at root of VelaCare so voice, mic,
 * emergency numbers, and formatting automatically match the selected region.
 */
val LocalCountryMode = compositionLocalOf { CountryMode.INDIA }

/**
 * Pure single-language UI copy with warm emoji icons for every Sahayam screen.
 * When a user selects a language, ONLY that language is rendered — zero mixing.
 */
val LocalSahayamStrings = compositionLocalOf { SahayamCopy.of(AppLanguage.EN) }

object SahayamCopy {
    fun of(lang: AppLanguage): SahayamStrings = when (lang) {
        AppLanguage.EN -> buildSahayamCopyEn()
        AppLanguage.TE -> buildSahayamCopyTe()
        AppLanguage.HI -> buildSahayamCopyHi()
        AppLanguage.TA -> buildSahayamCopyTa()
        AppLanguage.KN -> buildSahayamCopyKn()
        AppLanguage.ES -> buildSahayamCopyEn()
    }
}
