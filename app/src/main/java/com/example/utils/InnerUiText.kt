package com.example.utils

import androidx.compose.runtime.Composable

/**
 * Pure single-language text selector for inner screens and dynamic dialogs.
 * Guarantees zero mixed-language strings: returns ONLY the active language.
 * Falls back cleanly to English only when a secondary script string is omitted.
 */
fun locText(
    lang: AppLanguage,
    en: String,
    te: String,
    hi: String = en,
    ta: String = en,
    kn: String = en
): String = when (lang) {
    AppLanguage.EN, AppLanguage.ES -> en
    AppLanguage.TE -> te
    AppLanguage.HI -> hi
    AppLanguage.TA -> ta
    AppLanguage.KN -> kn
}

@Composable
fun loc(
    en: String,
    te: String,
    hi: String = en,
    ta: String = en,
    kn: String = en
): String = locText(
    lang = LocalSahayamLang.current,
    en = en,
    te = te,
    hi = hi,
    ta = ta,
    kn = kn
)

/** Clean pure single-language selector for existing bilingual (te, en) data catalogs. */
fun pickLangPair(
    lang: AppLanguage,
    en: String,
    te: String
): String = if (lang == AppLanguage.TE) te else en
