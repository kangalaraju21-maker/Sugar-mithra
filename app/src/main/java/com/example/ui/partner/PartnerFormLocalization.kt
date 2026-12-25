package com.example.ui.partner

import com.example.utils.AppLanguage
import com.example.utils.CountryMode

/**
 * Pure single-language text and option label catalog for the Doctor, Medical Store,
 * and Diagnostic Center Partner Registration screens.
 *
 * Every user-facing string is cleanly localized across ALL 6 supported languages:
 * EN (English), TE (Telugu), HI (Hindi), TA (Tamil), KN (Kannada), ES (Spanish),
 * with ZERO mixed-language text. Canonical English values are preserved solely as
 * Firestore storage keys for consistent Admin Panel filtering.
 */
data class LocalizedOption(
    val value: String,
    val label: String
)

fun partnerTaglineText(lang: AppLanguage): String = pt(
    lang,
    en = "SUGAR • BP • TABLETS",
    te = "షుగర్ • బీపీ • మాత్రలు",
    hi = "शुगर • बीपी • दवाइयाँ",
    ta = "சர்க்கரை • ரத்த அழுத்தம் • மாத்திரைகள்",
    kn = "ಶುಗರ್ • ಬಿಪಿ • ಮಾತ್ರೆಗಳು",
    es = "AZÚCAR • PRESIÓN • PASTILLAS"
)

fun partnerCountryFlagEmoji(mode: CountryMode): String = when (mode) {
    CountryMode.INDIA -> "🇮🇳"
    CountryMode.USA -> "🇺🇸"
    CountryMode.UK -> "🇬🇧"
    CountryMode.UAE -> "🇦🇪"
    CountryMode.CANADA -> "🇨🇦"
    CountryMode.AUSTRALIA -> "🇦🇺"
}

fun partnerCountryShortName(mode: CountryMode, lang: AppLanguage): String = when (mode) {
    CountryMode.INDIA -> pt(lang, "India", "భారతదేశం", "भारत", "இந்தியா", "ಭಾರತ", "India")
    CountryMode.USA -> pt(lang, "USA", "అమెరికా", "अमेरिका", "அமெரிக்கா", "ಅಮೆರಿಕ", "EE. UU.")
    CountryMode.UK -> pt(lang, "UK", "యూకే", "यूके", "யூகே", "ಯುಕೆ", "Reino Unido")
    CountryMode.UAE -> pt(lang, "UAE", "యూఏఈ", "यूएई", "யூஏஇ", "ಯುಎಇ", "EAU")
    CountryMode.CANADA -> pt(lang, "Canada", "కెనడా", "कनाडा", "கனடா", "ಕೆನಡಾ", "Canadá")
    CountryMode.AUSTRALIA -> pt(lang, "Australia", "ఆస్ట్రేలియా", "ऑस्ट्रेलिया", "ஆஸ்திரேலியா", "ಆಸ್ಟ್ರೇಲಿಯಾ", "Australia")
}

fun partnerDaysOptions(lang: AppLanguage, includeWeekendsOnly: Boolean = false, include247: Boolean = true): List<LocalizedOption> {
    val list = mutableListOf(
        LocalizedOption(
            "Mon - Sat",
            pt(lang, "Mon - Sat", "సోమ - శని", "सोम - शनि", "திங் - சனி", "ಸೋಮ - ಶನಿ", "Lun - Sáb")
        ),
        LocalizedOption(
            "Mon - Sun",
            pt(lang, "Mon - Sun", "సోమ - ఆది", "सोम - रवि", "திங் - ஞாயி", "ಸೋಮ - ಭಾನು", "Lun - Dom")
        ),
        LocalizedOption(
            "Mon - Fri",
            pt(lang, "Mon - Fri", "సోమ - శుక్ర", "सोम - शुक्र", "திங் - வெள்", "ಸೋಮ - ಶುಕ್ರ", "Lun - Vie")
        ),
        LocalizedOption(
            "Tue - Sun",
            pt(lang, "Tue - Sun", "మంగళ - ఆది", "मंगल - रवि", "செவ் - ஞாயி", "ಮಂಗಳ - ಭಾನು", "Mar - Dom")
        )
    )
    if (includeWeekendsOnly) {
        list.add(
            LocalizedOption(
                "Weekends Only",
                pt(lang, "Weekends Only", "వారాంతాలు మాత్రమే", "केवल सप्ताहांत", "வார இறுதி மட்டும்", "ವಾರಾಂತ್ಯ ಮಾತ್ರ", "Solo fines de semana")
            )
        )
    }
    if (include247) {
        list.add(
            LocalizedOption(
                "24/7 Open",
                pt(lang, "24/7 Open", "24/7 తెరిచి ఉంటుంది", "24/7 खुला", "24/7 திறப்பு", "24/7 ತೆರೆದಿರುತ್ತದೆ", "Abierto 24/7")
            )
        )
    }
    return list
}

fun localizedOptionLabel(options: List<LocalizedOption>, storedValue: String): String {
    if (storedValue.isBlank()) return ""
    return options.firstOrNull { it.value == storedValue }?.label ?: storedValue
}

fun doctorQualificationOptions(lang: AppLanguage): List<LocalizedOption> = listOf(
    LocalizedOption("MBBS", "MBBS"),
    LocalizedOption("MBBS, MD (General)", pt(lang, "MBBS, MD (General)", "MBBS, MD (జనరల్)", "MBBS, MD (सामान्य)", "MBBS, MD (பொது)", "MBBS, MD (ಸಾಮಾನ್ಯ)", "MBBS, MD (General)")),
    LocalizedOption("MBBS, MD (Internal Medicine)", pt(lang, "MBBS, MD (Internal Medicine)", "MBBS, MD (ఇంటర్నల్ మెడిసిన్)", "MBBS, MD (आंतरिक चिकित्सा)", "MBBS, MD (உள் மருத்துவம்)", "MBBS, MD (ಆಂತರಿಕ ಔಷಧ)", "MBBS, MD (Medicina Interna)")),
    LocalizedOption("MBBS, MS", "MBBS, MS"),
    LocalizedOption("MBBS, DNB", "MBBS, DNB"),
    LocalizedOption("MBBS, DM (Endocrinology)", pt(lang, "MBBS, DM (Endocrinology)", "MBBS, DM (ఎండోక్రైనాలజీ)", "MBBS, DM (एंडोक्रिनोलॉजी)", "MBBS, DM (நாளமில்லா சுரப்பி)", "MBBS, DM (ಎಂಡೋಕ್ರೈನಾಲಜಿ)", "MBBS, DM (Endocrinología)")),
    LocalizedOption("MBBS, DM (Cardiology)", pt(lang, "MBBS, DM (Cardiology)", "MBBS, DM (కార్డియాలజీ)", "MBBS, DM (हृदय रोग)", "MBBS, DM (இதயவியல்)", "MBBS, DM (ಹೃದಯಶಾಸ್ತ್ರ)", "MBBS, DM (Cardiología)")),
    LocalizedOption("BDS, MDS", "BDS, MDS"),
    LocalizedOption("BAMS", "BAMS"),
    LocalizedOption("BHMS", "BHMS"),
    LocalizedOption("MD / DO", "MD / DO")
)

fun doctorSpecializationOptions(lang: AppLanguage): List<LocalizedOption> = listOf(
    LocalizedOption("General Physician", pt(lang, "General Physician", "జనరల్ ఫిజీషియన్", "सामान्य चिकित्सक", "பொது மருத்துவர்", "ಸಾಮಾನ್ಯ ವೈದ್ಯರು", "Médico general")),
    LocalizedOption("Diabetologist", pt(lang, "Diabetologist", "డయాబెటాలజిస్ట్", "मधुमेह विशेषज्ञ", "நீரிழிவு மருத்துவர்", "ಮಧುಮೇಹ ತಜ್ಞರು", "Diabetólogo")),
    LocalizedOption("Cardiologist", pt(lang, "Cardiologist", "కార్డియాలజిస్ట్", "हृदय रोग विशेषज्ञ", "இதய மருத்துவர்", "ಹೃದಯ ತಜ್ಞರು", "Cardiólogo")),
    LocalizedOption("Endocrinologist", pt(lang, "Endocrinologist", "ఎండోక్రైనాలజిస్ట్", "एंडोक्रिनोलॉजिस्ट", "நாளமில்லா சுரப்பி மருத்துவர்", "ಎಂಡೋಕ್ರೈನಾಲಜಿಸ್ಟ್", "Endocrinólogo")),
    LocalizedOption("Internal Medicine", pt(lang, "Internal Medicine", "ఇంటర్నల్ మెడిసిన్", "आंतरिक चिकित्सा", "உள் மருத்துவம்", "ಆಂತರಿಕ ಔಷಧ", "Medicina interna")),
    LocalizedOption("Nephrologist", pt(lang, "Nephrologist", "నెఫ్రాలజిస్ట్", "गुर्दा रोग विशेषज्ञ", "சிறுநீரக மருத்துவர்", "ಮೂತ್ರಪಿಂಡ ತಜ್ಞರು", "Nefrólogo")),
    LocalizedOption("Neurologist", pt(lang, "Neurologist", "న్యూరాలజిస్ట్", "न्यूरोलॉजिस्ट", "நரம்பியல் மருத்துவர்", "ನರವಿಜ್ಞಾನಿ", "Neurólogo")),
    LocalizedOption("Pediatrician", pt(lang, "Pediatrician", "పిల్లల వైద్యుడు", "बाल रोग विशेषज्ञ", "குழந்தைகள் மருத்துவர்", "ಮಕ್ಕಳ ತಜ್ಞರು", "Pediatra")),
    LocalizedOption("Gynecologist", pt(lang, "Gynecologist", "స్త్రీల వైద్యురాలు", "स्त्री रोग विशेषज्ञ", "மகளிர் மருத்துவர்", "ಸ್ತ್ರೀರೋಗ ತಜ್ಞರು", "Ginecólogo")),
    LocalizedOption("Dermatologist", pt(lang, "Dermatologist", "చర్మ వైద్యుడు", "त्वचा रोग विशेषज्ञ", "தோல் மருத்துவர்", "ಚರ್ಮ ತಜ್ಞರು", "Dermatólogo")),
    LocalizedOption("Orthopedic", pt(lang, "Orthopedic", "ఎముకల వైద్యుడు", "हड्डी रोग विशेषज्ञ", "எலும்பு மருத்துவர்", "ಮೂಳೆ ತಜ್ಞರು", "Ortopedista"))
)

fun doctorExperienceOptions(lang: AppLanguage): List<LocalizedOption> {
    fun yrs(n: String, singular: Boolean = false): String = if (singular) {
        pt(lang, "$n Year", "$n సంవత్సరం", "$n वर्ष", "$n ஆண்டு", "$n ವರ್ಷ", "$n año")
    } else {
        pt(lang, "$n Years", "$n సంవత్సరాలు", "$n वर्ष", "$n ஆண்டுகள்", "$n ವರ್ಷಗಳು", "$n años")
    }
    return listOf(
        LocalizedOption("1 Year", yrs("1", singular = true)),
        LocalizedOption("2 Years", yrs("2")),
        LocalizedOption("3 Years", yrs("3")),
        LocalizedOption("5 Years", yrs("5")),
        LocalizedOption("8 Years", yrs("8")),
        LocalizedOption("10 Years", yrs("10")),
        LocalizedOption("12 Years", yrs("12")),
        LocalizedOption("15 Years", yrs("15")),
        LocalizedOption("20+ Years", yrs("20+"))
    )
}

fun doctorCouncilOptions(lang: AppLanguage): List<LocalizedOption> = listOf(
    LocalizedOption("Andhra Pradesh Medical Council", pt(lang, "Andhra Pradesh Medical Council", "ఆంధ్రప్రదేశ్ మెడికల్ కౌన్సిల్", "आंध्र प्रदेश मेडिकल काउंसिल", "ஆந்திரப் பிரதேச மருத்துவக் கவுன்சில்", "ಆಂಧ್ರಪ್ರದೇಶ ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್", "Consejo Médico de Andhra Pradesh")),
    LocalizedOption("Telangana State Medical Council", pt(lang, "Telangana State Medical Council", "తెలంగాణ రాష్ట్ర మెడికల్ కౌన్సిల్", "तेलंगाना राज्य मेडिकल काउंसिल", "தெலங்கானா மாநில மருத்துவக் கவுன்சில்", "ತೆಲಂಗಾಣ ರಾಜ್ಯ ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್", "Consejo Médico de Telangana")),
    LocalizedOption("Maharashtra Medical Council", pt(lang, "Maharashtra Medical Council", "మహారాష్ట్ర మెడికల్ కౌన్సిల్", "महाराष्ट्र मेडिकल काउंसिल", "மகாராஷ்டிரா மருத்துவக் கவுன்சில்", "ಮಹಾರಾಷ್ಟ್ರ ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್", "Consejo Médico de Maharashtra")),
    LocalizedOption("Karnataka Medical Council", pt(lang, "Karnataka Medical Council", "కర్ణాటక మెడికల్ కౌన్సిల్", "कर्नाटक मेडिकल काउंसिल", "கர்நாடக மருத்துவக் கவுன்சில்", "ಕರ್ನಾಟಕ ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್", "Consejo Médico de Karnataka")),
    LocalizedOption("Tamil Nadu Medical Council", pt(lang, "Tamil Nadu Medical Council", "తమిళనాడు మెడికల్ కౌన్సిల్", "तमिलनाडु मेडिकल काउंसिल", "தமிழ்நாடு மருத்துவக் கவுன்சில்", "ತಮಿಳುನಾಡು ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್", "Consejo Médico de Tamil Nadu")),
    LocalizedOption("Delhi Medical Council", pt(lang, "Delhi Medical Council", "ఢిల్లీ మెడికల్ కౌన్సిల్", "दिल्ली मेडिकल काउंसिल", "டெல்லி மருத்துவக் கவுன்சில்", "ದೆಹಲಿ ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್", "Consejo Médico de Delhi")),
    LocalizedOption("National Medical Commission (NMC)", pt(lang, "National Medical Commission (NMC)", "నేషనల్ మెడికల్ కమిషన్ (NMC)", "राष्ट्रीय चिकित्सा आयोग (NMC)", "தேசிய மருத்துவ ஆணையம் (NMC)", "ರಾಷ್ಟ್ರೀಯ ವೈದ್ಯಕೀಯ ಆಯೋಗ (NMC)", "Comisión Médica Nacional (NMC)")),
    LocalizedOption("General Medical Council (UK)", pt(lang, "General Medical Council (UK)", "జనరల్ మెడికల్ కౌన్సిల్ (యూకే)", "जनरल मेडिकल काउंसिल (यूके)", "பொது மருத்துவக் கவுன்சில் (யூகே)", "ಜನರಲ್ ಮೆಡಿಕಲ್ ಕೌನ್ಸಿಲ್ (ಯುಕೆ)", "Consejo Médico General (Reino Unido)")),
    LocalizedOption("State Medical Board (USA)", pt(lang, "State Medical Board (USA)", "స్టేట్ మెడికల్ బోర్డు (అమెరికా)", "स्टेट मेडिकल बोर्ड (अमेरिका)", "மாநில மருத்துவ வாரியம் (அமெரிக்கா)", "ರಾಜ್ಯ ವೈದ್ಯಕೀಯ ಮಂಡಳಿ (ಅಮೆರಿಕ)", "Junta Médica Estatal (EE. UU.)")),
    LocalizedOption("DHA / HAAD / MOH (UAE)", pt(lang, "DHA / HAAD / MOH (UAE)", "DHA / HAAD / MOH (యూఏఈ)", "DHA / HAAD / MOH (यूएई)", "DHA / HAAD / MOH (யூஏஇ)", "DHA / HAAD / MOH (ಯುಎಇ)", "DHA / HAAD / MOH (EAU)")),
    LocalizedOption("Provincial College (Canada)", pt(lang, "Provincial College (Canada)", "ప్రావిన్షియల్ కాలేజ్ (కెనడా)", "प्रांतीय कॉलेज (कनाडा)", "மாகாணக் கல்லூரி (கனடா)", "ಪ್ರಾಂತೀಯ ಕಾಲೇಜು (ಕೆನಡಾ)", "Colegio Provincial (Canadá)")),
    LocalizedOption("AHPRA (Australia)", pt(lang, "AHPRA (Australia)", "AHPRA (ఆస్ట్రేలియా)", "AHPRA (ऑस्ट्रेलिया)", "AHPRA (ஆஸ்திரேலியா)", "AHPRA (ಆಸ್ಟ್ರೇಲಿಯಾ)", "AHPRA (Australia)"))
)

fun storeAuthorityOptions(lang: AppLanguage): List<LocalizedOption> = listOf(
    LocalizedOption("Andhra Pradesh DCA", pt(lang, "Andhra Pradesh DCA", "ఆంధ్రప్రదేశ్ DCA", "आंध्र प्रदेश DCA", "ஆந்திரப் பிரதேச DCA", "ಆಂಧ್ರಪ್ರದೇಶ DCA", "DCA de Andhra Pradesh")),
    LocalizedOption("Telangana DCA", pt(lang, "Telangana DCA", "తెలంగాణ DCA", "तेलंगाना DCA", "தெலங்கானா DCA", "ತೆಲಂಗಾಣ DCA", "DCA de Telangana")),
    LocalizedOption("Maharashtra FDA", pt(lang, "Maharashtra FDA", "మహారాష్ట్ర FDA", "महाराष्ट्र FDA", "மகாராஷ்டிரா FDA", "ಮಹಾರಾಷ್ಟ್ರ FDA", "FDA de Maharashtra")),
    LocalizedOption("Karnataka Drugs Control Dept", pt(lang, "Karnataka Drugs Control Dept", "కర్ణాటక ఔషధ నియంత్రణ శాఖ", "कर्नाटक औषधि नियंत्रण विभाग", "கர்நாடக மருந்து கட்டுப்பாட்டுத் துறை", "ಕರ್ನಾಟಕ ಔಷಧ ನಿಯಂತ್ರಣ ಇಲಾಖೆ", "Control de Drogas de Karnataka")),
    LocalizedOption("Tamil Nadu Drugs Control Dept", pt(lang, "Tamil Nadu Drugs Control Dept", "తమిళనాడు ఔషధ నియంత్రణ శాఖ", "तमिलनाडु औषधि नियंत्रण विभाग", "தமிழ்நாடு மருந்து கட்டுப்பாட்டுத் துறை", "ತಮಿಳುನಾಡು ಔಷಧ ನಿಯಂತ್ರಣ ಇಲಾಖೆ", "Control de Drogas de Tamil Nadu")),
    LocalizedOption("Delhi Drugs Control Dept", pt(lang, "Delhi Drugs Control Dept", "ఢిల్లీ ఔషధ నియంత్రణ శాఖ", "दिल्ली औषधि नियंत्रण विभाग", "டெல்லி மருந்து கட்டுப்பாட்டுத் துறை", "ದೆಹಲಿ ಔಷಧ ನಿಯಂತ್ರಣ ಇಲಾಖೆ", "Control de Drogas de Delhi")),
    LocalizedOption("CDSCO (India)", pt(lang, "CDSCO (India)", "CDSCO (భారతదేశం)", "CDSCO (भारत)", "CDSCO (இந்தியா)", "CDSCO (ಭಾರತ)", "CDSCO (India)")),
    LocalizedOption("FDA (USA)", pt(lang, "FDA (USA)", "FDA (అమెరికా)", "FDA (अमेरिका)", "FDA (அமெரிக்கா)", "FDA (ಅಮೆರಿಕ)", "FDA (EE. UU.)")),
    LocalizedOption("MHRA (UK)", pt(lang, "MHRA (UK)", "MHRA (యూకే)", "MHRA (यूके)", "MHRA (யூகே)", "MHRA (ಯುಕೆ)", "MHRA (Reino Unido)")),
    LocalizedOption("DHA / MOH (UAE)", pt(lang, "DHA / MOH (UAE)", "DHA / MOH (యూఏఈ)", "DHA / MOH (यूएई)", "DHA / MOH (யூஏஇ)", "DHA / MOH (ಯುಎಇ)", "DHA / MOH (EAU)")),
    LocalizedOption("Health Canada", pt(lang, "Health Canada", "హెల్త్ కెనడా", "हेल्थ कनाडा", "ஹெல்த் கனடா", "ಹೆಲ್ತ್ ಕೆನಡಾ", "Salud Canadá")),
    LocalizedOption("TGA (Australia)", pt(lang, "TGA (Australia)", "TGA (ఆస్ట్రేలియా)", "TGA (ऑस्ट्रेलिया)", "TGA (ஆஸ்திரேலியா)", "TGA (ಆಸ್ಟ್ರೇಲಿಯಾ)", "TGA (Australia)"))
)

fun labAuthorityOptions(lang: AppLanguage): List<LocalizedOption> = listOf(
    LocalizedOption("Telangana Clinical Establishments", pt(lang, "Telangana Clinical Establishments", "తెలంగాణ క్లినికల్ సంస్థలు", "तेलंगाना क्लिनिकल प्रतिष्ठान", "தெலங்கானா மருத்துவ நிறுவனங்கள்", "ತೆಲಂಗಾಣ ಕ್ಲಿನಿಕಲ್ ಸಂಸ್ಥೆಗಳು", "Establecimientos Clínicos de Telangana")),
    LocalizedOption("Andhra Pradesh Lab License", pt(lang, "Andhra Pradesh Lab License", "ఆంధ్రప్రదేశ్ ల్యాబ్ లైసెన్స్", "आंध्र प्रदेश लैब लाइसेंस", "ஆந்திரப் பிரதேச ஆய்வக உரிமம்", "ಆಂಧ್ರಪ್ರದೇಶ ಲ್ಯಾಬ್ ಪರವಾನಗಿ", "Licencia de Laboratorio de Andhra Pradesh")),
    LocalizedOption("Maharashtra Lab License", pt(lang, "Maharashtra Lab License", "మహారాష్ట్ర ల్యాబ్ లైసెన్స్", "महाराष्ट्र लैब लाइसेंस", "மகாராஷ்டிரா ஆய்வக உரிமம்", "ಮಹಾರಾಷ್ಟ್ರ ಲ್ಯಾಬ್ ಪರವಾನಗಿ", "Licencia de Laboratorio de Maharashtra")),
    LocalizedOption("Karnataka KPME Authority", pt(lang, "Karnataka KPME Authority", "కర్ణాటక KPME అథారిటీ", "कर्नाटक KPME प्राधिकरण", "கர்நாடக KPME ஆணையம்", "ಕರ್ನಾಟಕ KPME ಪ್ರಾಧಿಕಾರ", "Autoridad KPME de Karnataka")),
    LocalizedOption("Tamil Nadu Lab Authority", pt(lang, "Tamil Nadu Lab Authority", "తమిళనాడు ల్యాబ్ అథారిటీ", "तमिलनाडु लैब प्राधिकरण", "தமிழ்நாடு ஆய்வக ஆணையம்", "ತಮಿಳುನಾಡು ಲ್ಯಾಬ್ ಪ್ರಾಧಿಕಾರ", "Autoridad de Laboratorio de Tamil Nadu")),
    LocalizedOption("Delhi Clinical Establishments", pt(lang, "Delhi Clinical Establishments", "ఢిల్లీ క్లినికల్ సంస్థలు", "दिल्ली क्लिनिकल प्रतिष्ठान", "டெல்லி மருத்துவ நிறுவனங்கள்", "ದೆಹಲಿ ಕ್ಲಿನಿಕಲ್ ಸಂಸ್ಥೆಗಳು", "Establecimientos Clínicos de Delhi")),
    LocalizedOption("NABL Accredited (India)", pt(lang, "NABL Accredited (India)", "NABL గుర్తింపు (భారతదేశం)", "NABL मान्यता प्राप्त (भारत)", "NABL அங்கீகாரம் (இந்தியா)", "NABL ಮಾನ್ಯತೆ (ಭಾರತ)", "Acreditado NABL (India)")),
    LocalizedOption("CLIA Certified (USA)", pt(lang, "CLIA Certified (USA)", "CLIA ధృవీకరణ (అమెరికా)", "CLIA प्रमाणित (अमेरिका)", "CLIA சான்றிதழ் (அமெரிக்கா)", "CLIA ಪ್ರಮಾಣಿತ (ಅಮೆರಿಕ)", "Certificado CLIA (EE. UU.)")),
    LocalizedOption("UKAS Accredited (UK)", pt(lang, "UKAS Accredited (UK)", "UKAS గుర్తింపు (యూకే)", "UKAS मान्यता प्राप्त (यूके)", "UKAS அங்கீகாரம் (யூகே)", "UKAS ಮಾನ್ಯತೆ (ಯುಕೆ)", "Acreditado UKAS (Reino Unido)")),
    LocalizedOption("DHA / DOH (UAE)", pt(lang, "DHA / DOH (UAE)", "DHA / DOH (యూఏఈ)", "DHA / DOH (यूएई)", "DHA / DOH (யூஏஇ)", "DHA / DOH (ಯುಎಇ)", "DHA / DOH (EAU)")),
    LocalizedOption("IQMH / Accreditation Canada", pt(lang, "IQMH / Accreditation Canada", "IQMH / అక్రిడిటేషన్ కెనడా", "IQMH / मान्यता कनाडा", "IQMH / கனடா அங்கீகாரம்", "IQMH / ಕೆನಡಾ ಮಾನ್ಯತೆ", "IQMH / Acreditación Canadá")),
    LocalizedOption("NATA Accredited (Australia)", pt(lang, "NATA Accredited (Australia)", "NATA గుర్తింపు (ఆస్ట్రేలియా)", "NATA मान्यता प्राप्त (ऑस्ट्रेलिया)", "NATA அங்கீகாரம் (ஆஸ்திரேலியா)", "NATA ಮಾನ್ಯತೆ (ಆಸ್ಟ್ರೇಲಿಯಾ)", "Acreditado NATA (Australia)"))
)

fun labTestPlaceholder(rowIndex: Int, lang: AppLanguage): String = when (rowIndex) {
    0 -> pt(lang, "CBC", "సీబీసీ (రక్త పరీక్ష)", "सीबीसी (रक्त जांच)", "சிபிசி (ரத்தப் பரிசோதனை)", "ಸಿಬಿಸಿ (ರಕ್ತ ಪರೀಕ್ಷೆ)", "Hemograma (CBC)")
    1 -> pt(lang, "HbA1c", "హెచ్‌బిఏ1సి (షుగర్)", "एचबीए1सी (शुगर)", "HbA1c (சர்க்கரை)", "HbA1c (ಶುಗರ್)", "HbA1c (Azúcar)")
    2 -> pt(lang, "Lipid Profile", "లిపిడ్ ప్రొఫైల్", "लिपिड प्रोफ़ाइल", "லிபிட் பரிசோதனை", "ಲಿಪಿಡ್ ಪ್ರೊಫೈಲ್", "Perfil lipídico")
    3 -> pt(lang, "Thyroid Profile", "థైరాయిడ్ ప్రొఫైల్", "थायरॉइड प्रोफ़ाइल", "தைராய்டு பரிசோதனை", "ಥೈರಾಯ್ಡ್ ಪ್ರೊಫೈಲ್", "Perfil tiroideo")
    else -> pt(lang, "Enter test name", "పరీక్ష పేరు నమోదు చేయండి", "जांच का नाम लिखें", "பரிசோதனை பெயர்", "ಪರೀಕ್ಷೆಯ ಹೆಸರು", "Nombre de la prueba")
}
