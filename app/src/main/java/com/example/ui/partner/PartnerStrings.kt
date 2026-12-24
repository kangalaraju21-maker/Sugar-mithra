package com.example.ui.partner

import com.example.utils.AppLanguage
import com.example.utils.CountryMode

/**
 * Pure single-language text selector for all VelaCare Partner screens
 * (Join landing, Registration Form, Partner Dashboard, Admin Panel, Approved Cards).
 * Supports ALL 6 app languages (EN, TE, HI, TA, KN, ES) with ZERO mixed-language text.
 */
fun pt(
    lang: AppLanguage,
    en: String,
    te: String,
    hi: String = en,
    ta: String = en,
    kn: String = en,
    es: String = en
): String = when (lang) {
    AppLanguage.EN -> en
    AppLanguage.TE -> te
    AppLanguage.HI -> hi
    AppLanguage.TA -> ta
    AppLanguage.KN -> kn
    AppLanguage.ES -> es
}

fun partnerYesNo(lang: AppLanguage, value: Boolean): String =
    if (value) {
        pt(lang, en = "Yes", te = "అవును", hi = "हाँ", ta = "ஆம்", kn = "ಹೌದು", es = "Sí")
    } else {
        pt(lang, en = "No", te = "కాదు", hi = "नहीं", ta = "இல்லை", kn = "ಇಲ್ಲ", es = "No")
    }

/**
 * Localized country name for the 6 supported regions without mixing languages.
 */
fun partnerCountryName(mode: CountryMode, lang: AppLanguage): String = when (mode) {
    CountryMode.INDIA -> pt(
        lang,
        en = "🇮🇳 India",
        te = "🇮🇳 భారతదేశం",
        hi = "🇮🇳 भारत",
        ta = "🇮🇳 இந்தியா",
        kn = "🇮🇳 ಭಾರತ",
        es = "🇮🇳 India"
    )
    CountryMode.USA -> pt(
        lang,
        en = "🇺🇸 USA",
        te = "🇺🇸 అమెరికా",
        hi = "🇺🇸 अमेरिका",
        ta = "🇺🇸 அமெரிக்கா",
        kn = "🇺🇸 ಅಮೆರಿಕ",
        es = "🇺🇸 EE. UU."
    )
    CountryMode.UK -> pt(
        lang,
        en = "🇬🇧 UK",
        te = "🇬🇧 యూకే",
        hi = "🇬🇧 यूके",
        ta = "🇬🇧 யூகே",
        kn = "🇬🇧 ಯುಕೆ",
        es = "🇬🇧 Reino Unido"
    )
    CountryMode.UAE -> pt(
        lang,
        en = "🇦🇪 UAE",
        te = "🇦🇪 యూఏఈ",
        hi = "🇦🇪 यूएई",
        ta = "🇦🇪 யூஏஇ",
        kn = "🇦🇪 ಯುಎಇ",
        es = "🇦🇪 EAU"
    )
    CountryMode.CANADA -> pt(
        lang,
        en = "🇨🇦 Canada",
        te = "🇨🇦 కెనడా",
        hi = "🇨🇦 कनाडा",
        ta = "🇨🇦 கனடா",
        kn = "🇨🇦 ಕೆನಡಾ",
        es = "🇨🇦 Canadá"
    )
    CountryMode.AUSTRALIA -> pt(
        lang,
        en = "🇦🇺 Australia",
        te = "🇦🇺 ఆస్ట్రేలియా",
        hi = "🇦🇺 ऑस्ट्रेलिया",
        ta = "🇦🇺 ஆஸ்திரேலியா",
        kn = "🇦🇺 ಆಸ್ಟ್ರೇಲಿಯಾ",
        es = "🇦🇺 Australia"
    )
}

/**
 * Pure localized Home/Profile Partner CTA title & subtitle for all 6 languages.
 */
fun partnerCtaTitle(lang: AppLanguage): String = pt(
    lang,
    en = "Join as a Partner",
    te = "పార్ట్‌నర్‌గా జాయిన్ అవ్వండి",
    hi = "पार्टनर के रूप में जुड़ें",
    ta = "கூட்டாளராக இணையுங்கள்",
    kn = "ಪಾಲುದಾರರಾಗಿ ಸೇರಿಕೊಳ್ಳಿ",
    es = "Únete como socio"
)

fun partnerCtaSubtitle(lang: AppLanguage): String = pt(
    lang,
    en = "Doctor • Medical Store • Diagnostic Center",
    te = "డాక్టర్ • మెడికల్ స్టోర్ • డయాగ్నస్టిక్ సెంటర్",
    hi = "डॉक्टर • मेडिकल स्टोर • डायग्नोस्टिक सेंटर",
    ta = "மருத்துவர் • மருந்தகம் • பரிசோதனை மையம்",
    kn = "ವೈದ್ಯರು • ಮೆಡಿಕಲ್ ಸ್ಟೋರ್ • ಲ್ಯಾಬ್ ಕೇಂದ್ರ",
    es = "Médico • Farmacia • Centro de diagnóstico"
)

fun partnerTermsText(lang: AppLanguage): String = pt(
    lang,
    en = "The details and prices I provided are accurate. I am responsible for service quality, and I agree to the platform commission on every order or booking.",
    te = "నేను ఇచ్చిన వివరాలు మరియు ధరలు సరిగ్గా ఉన్నాయి. సేవా నాణ్యతకు నేనే బాధ్యత. ప్రతి ఆర్డర్/బుకింగ్‌కు ప్లాట్‌ఫారమ్ కమీషన్‌కు ఒప్పుకుంటున్నాను.",
    hi = "मेरे द्वारा दिए गए विवरण और शुल्क सही हैं। सेवा की गुणवत्ता की जिम्मेदारी मेरी है और मैं प्रत्येक ऑर्डर/बुकिंग पर प्लेटफ़ॉर्म कमीशन के लिए सहमत हूँ।",
    ta = "நான் அளித்த விவரங்களும் கட்டணங்களும் சரியானவை. சேவை தரத்திற்கு நானே பொறுப்பு. ஒவ்வொரு ஆர்டர்/முன்பதிவிற்கும் தளக் கமிஷனுக்கு ஒப்புக்கொள்கிறேன்.",
    kn = "ನಾನು ನೀಡಿದ ವಿವರಗಳು ಮತ್ತು ಬೆಲೆಗಳು ಸರಿಯಾಗಿವೆ. ಸೇವಾ ಗುಣಮಟ್ಟಕ್ಕೆ ನಾನೇ ಹೊಣೆ. ಪ್ರತಿ ಆರ್ಡರ್/ಬುಕಿಂಗ್‌ಗೆ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ಕಮಿಷನ್‌ಗೆ ನಾನು ಒಪ್ಪುತ್ತೇನೆ.",
    es = "Los datos y precios que proporcioné son correctos. Soy responsable de la calidad del servicio y acepto la comisión de la plataforma por cada pedido o reserva."
)
