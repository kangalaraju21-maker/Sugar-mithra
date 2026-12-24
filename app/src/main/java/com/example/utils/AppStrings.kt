package com.example.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String, val chipLabel: String, val localeTag: String) {
    EN("EN", "English", "en-US"),
    TE("TE", "తెలుగు", "te-IN"),
    HI("HI", "हिन्दी", "hi-IN"),
    TA("TA", "தமிழ்", "ta-IN"),
    KN("KN", "ಕನ್ನಡ", "kn-IN"),
    ES("ES", "Español", "es-US");

    /**
     * Resolves the best BCP-47 speech/TTS locale tag for this language inside [countryMode].
     */
    fun localeTagFor(countryMode: CountryMode): String = when (this) {
        EN -> countryMode.voiceLocaleTag
        ES -> if (countryMode == CountryMode.USA || countryMode == CountryMode.CANADA) "es-US" else "es-ES"
        TE -> "te-IN"
        HI -> "hi-IN"
        TA -> "ta-IN"
        KN -> "kn-IN"
    }

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class CountryMode(
    val code: String,
    val emergencyNumber: String,
    val dialCode: String,
    val defaultWeightLbs: Boolean,
    val datePattern: String,
    val labelPrimary: String,
    val labelSecondary: String,
    val voiceLocaleTag: String,
    val voiceRegionTag: String,
    val voiceLanguageLabel: String,
    val altVoiceLocaleTag: String? = null,
    val altVoiceLabel: String? = null,
    val voiceFallbackLocaleTags: List<String> = emptyList()
) {
    INDIA(
        code = "INDIA",
        emergencyNumber = "108",
        dialCode = "91",
        defaultWeightLbs = false,
        datePattern = "dd MMM yyyy",
        labelPrimary = "🇮🇳 India",
        labelSecondary = "India • 108 • +91 • kg",
        voiceLocaleTag = "en-IN",
        voiceRegionTag = "IN",
        voiceLanguageLabel = "English (India) / తెలుగు",
        altVoiceLocaleTag = "te-IN",
        altVoiceLabel = "తెలుగు",
        voiceFallbackLocaleTags = listOf("en-IN", "en-GB", "en-US")
    ),
    USA(
        code = "USA",
        emergencyNumber = "911",
        dialCode = "1",
        defaultWeightLbs = true,
        datePattern = "MM/dd/yyyy",
        labelPrimary = "🇺🇸 USA",
        labelSecondary = "911 • +1 • lbs",
        voiceLocaleTag = "en-US",
        voiceRegionTag = "US",
        voiceLanguageLabel = "English (US) / Español",
        altVoiceLocaleTag = "es-US",
        altVoiceLabel = "Español",
        voiceFallbackLocaleTags = listOf("en-US", "en-CA", "en-GB")
    ),
    UK(
        code = "UK",
        emergencyNumber = "999",
        dialCode = "44",
        defaultWeightLbs = false,
        datePattern = "dd MMM yyyy",
        labelPrimary = "🇬🇧 UK",
        labelSecondary = "999 • +44 • kg",
        voiceLocaleTag = "en-GB",
        voiceRegionTag = "UK",
        voiceLanguageLabel = "English (UK)",
        altVoiceLocaleTag = null,
        altVoiceLabel = null,
        voiceFallbackLocaleTags = listOf("en-GB", "en-IE", "en-US")
    ),
    UAE(
        code = "UAE",
        emergencyNumber = "998",
        dialCode = "971",
        defaultWeightLbs = false,
        datePattern = "dd MMM yyyy",
        labelPrimary = "🇦🇪 UAE",
        labelSecondary = "998 • +971 • kg",
        voiceLocaleTag = "en-AE",
        voiceRegionTag = "AE",
        voiceLanguageLabel = "English / العربية (UAE)",
        altVoiceLocaleTag = "ar-AE",
        altVoiceLabel = "العربية",
        voiceFallbackLocaleTags = listOf("en-AE", "en-GB", "en-US")
    ),
    CANADA(
        code = "CANADA",
        emergencyNumber = "911",
        dialCode = "1",
        defaultWeightLbs = true,
        datePattern = "dd MMM yyyy",
        labelPrimary = "🇨🇦 Canada",
        labelSecondary = "911 • +1 • lbs",
        voiceLocaleTag = "en-CA",
        voiceRegionTag = "CA",
        voiceLanguageLabel = "English / Français (CA)",
        altVoiceLocaleTag = "fr-CA",
        altVoiceLabel = "Français",
        voiceFallbackLocaleTags = listOf("en-CA", "en-US", "en-GB")
    ),
    AUSTRALIA(
        code = "AUSTRALIA",
        emergencyNumber = "000",
        dialCode = "61",
        defaultWeightLbs = false,
        datePattern = "dd MMM yyyy",
        labelPrimary = "🇦🇺 Australia",
        labelSecondary = "000 • +61 • kg",
        voiceLocaleTag = "en-AU",
        voiceRegionTag = "AU",
        voiceLanguageLabel = "English (Australia)",
        altVoiceLocaleTag = null,
        altVoiceLabel = null,
        voiceFallbackLocaleTags = listOf("en-AU", "en-GB", "en-US")
    );

    /**
     * Normalizes a raw phone number into WhatsApp `wa.me` digits.
     * Explicit international numbers (`+...` or `00...`) are preserved;
     * local numbers automatically receive this country's [dialCode].
     */
    fun normalizeWhatsAppNumber(rawPhone: String): String {
        val trimmed = rawPhone.trim()
        val digits = trimmed.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return when {
            trimmed.startsWith("+") -> digits
            trimmed.startsWith("00") && digits.length > 4 -> digits.substring(2)
            digits.startsWith(dialCode) && digits.length >= dialCode.length + 9 -> digits
            digits.startsWith("0") && digits.length >= 9 -> "$dialCode${digits.substring(1)}"
            else -> "$dialCode$digits"
        }
    }

    companion object {
        fun fromCode(code: String?): CountryMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INDIA
    }
}

enum class UserRole(val code: String) {
    PATIENT("PATIENT"),
    ASHA("ASHA");

    companion object {
        fun fromCode(code: String?): UserRole? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

data class LocalizedStrings(
    val appTitle: String,
    val greeting: String,
    val disclaimerPrimary: String,
    val disclaimerSecondary: String,
    val sugarTitle: String,
    val bpTitle: String,
    val medicinesTitle: String,
    val graphTitle: String,
    val familyTitle: String,
    val foodTitle: String,
    val testsTitle: String,
    val walkingTitle: String,
    val doctorCallTitle: String,
    val settingsTitle: String,
    val emergencyCardTitle: String,
    val emergencyPrefix: String,
    val tapToCall: String,
    val backLabel: String,
    val saveLabel: String,
    val closeLabel: String,
    val lockLabel: String,
    val dangerTitle: String,
    val dangerSub: String,
    val sendSmsFamily: String,
    val speakAgain: String,
    val testDueAlert: String,
    val refillSoonAlert: String,
    val getFromMachine: String,
    val confirmBeforeSave: String,
    val privacyNoticePrimary: String,
    val privacyNoticeSecondary: String,
    val walkingTip: String,
    val rolePatient: String,
    val roleAsha: String,
    val dpdpTitle: String,
    val dpdpAgree: String
)

object AppStrings {
    fun of(lang: AppLanguage): LocalizedStrings = when (lang) {
        AppLanguage.TE -> LocalizedStrings(
            appTitle = "సహాయం",
            greeting = "నమస్తే, ఏం చేయాలి? 🙏",
            disclaimerPrimary = "ఇది డాక్టర్ సలహాకు ప్రత్యామ్నాయం కాదు",
            disclaimerSecondary = "",
            sugarTitle = "షుగర్ నమోదు",
            bpTitle = "బీపీ నమోదు",
            medicinesTitle = "నా మందులు",
            graphTitle = "నా గ్రాఫ్",
            familyTitle = "కుటుంబం",
            foodTitle = "భోజనం",
            testsTitle = "టెస్టులు",
            walkingTitle = "నడక",
            doctorCallTitle = "డాక్టర్ కాల్",
            settingsTitle = "సెట్టింగ్స్",
            emergencyCardTitle = "అత్యవసర కార్డు",
            emergencyPrefix = "అత్యవసరం",
            tapToCall = "కాల్ చేయండి",
            backLabel = "వెనుకకు",
            saveLabel = "భద్రపరచు",
            closeLabel = "మూసివేయి",
            lockLabel = "లాక్",
            dangerTitle = "వెంటనే ఆసుపత్రికి వెళ్లండి",
            dangerSub = "",
            sendSmsFamily = "కుటుంబానికి SMS పంపు",
            speakAgain = "మళ్లీ వినండి",
            testDueAlert = "టెస్ట్ సమయం అయింది",
            refillSoonAlert = "మందు అయిపోతోంది",
            getFromMachine = "మెషిన్ నుంచి తీసుకో",
            confirmBeforeSave = "రీడింగ్ చూసి సేవ్ నొక్కండి.",
            privacyNoticePrimary = "మీ డేటా మీ ఫోన్‌లోనే ఉంటుంది. మీ అనుమతి లేకుండా ఎవరికీ పంపము.",
            privacyNoticeSecondary = "",
            walkingTip = "భోజనం తర్వాత 10 నిమిషాలు నడవడం మంచిది. ఛాతీ నొప్పి, ఊపిరి ఆడకపోతే వెంటనే ఆపి డాక్టర్ ని కలవండి.",
            rolePatient = "నేను రోగిని",
            roleAsha = "నేను ఆశా",
            dpdpTitle = "గోప్యత అనుమతి",
            dpdpAgree = "నేను అంగీకరిస్తున్నాను"
        )
        AppLanguage.EN -> LocalizedStrings(
            appTitle = "Sahayam",
            greeting = "Hello, what would you like to do? 🙏",
            disclaimerPrimary = "Not a substitute for doctor advice",
            disclaimerSecondary = "",
            sugarTitle = "Sugar Log",
            bpTitle = "BP Log",
            medicinesTitle = "My Medicines",
            graphTitle = "My Graph",
            familyTitle = "Family",
            foodTitle = "Food Guide",
            testsTitle = "Tests",
            walkingTitle = "Walking",
            doctorCallTitle = "Doctor Call",
            settingsTitle = "Settings",
            emergencyCardTitle = "Emergency Card",
            emergencyPrefix = "Emergency",
            tapToCall = "Tap to Call",
            backLabel = "Back",
            saveLabel = "Save",
            closeLabel = "Close",
            lockLabel = "Lock",
            dangerTitle = "Go to hospital immediately",
            dangerSub = "",
            sendSmsFamily = "Send SMS to Family",
            speakAgain = "Speak Again",
            testDueAlert = "Lab Test Due Soon",
            refillSoonAlert = "Medicine running low — Refill soon",
            getFromMachine = "Get from Machine",
            confirmBeforeSave = "Confirm the reading before pressing Save.",
            privacyNoticePrimary = "Your data stays on your phone. We do not share without your permission.",
            privacyNoticeSecondary = "",
            walkingTip = "A 10-minute walk after meals is helpful. If you feel chest pain or shortness of breath, stop immediately and see a doctor.",
            rolePatient = "I am Patient",
            roleAsha = "I am ASHA Worker",
            dpdpTitle = "DPDP Privacy Consent",
            dpdpAgree = "I Agree"
        )
        AppLanguage.HI -> LocalizedStrings(
            appTitle = "सहायम",
            greeting = "नमस्ते, आज क्या करना है? 🙏",
            disclaimerPrimary = "यह डॉक्टर की सलाह का विकल्प नहीं है",
            disclaimerSecondary = "",
            sugarTitle = "शुगर दर्ज करें",
            bpTitle = "बीपी दर्ज करें",
            medicinesTitle = "मेरी दवाइयाँ",
            graphTitle = "मेरा ग्राफ",
            familyTitle = "परिवार",
            foodTitle = "भोजन",
            testsTitle = "टेस्ट",
            walkingTitle = "टहलना",
            doctorCallTitle = "डॉक्टर कॉल",
            settingsTitle = "सेटिंग्स",
            emergencyCardTitle = "आपातकालीन कार्ड",
            emergencyPrefix = "आपातकाल",
            tapToCall = "कॉल करें",
            backLabel = "पीछे",
            saveLabel = "सहेजें",
            closeLabel = "बंद करें",
            lockLabel = "लॉक",
            dangerTitle = "तुरंत अस्पताल जाएँ",
            dangerSub = "",
            sendSmsFamily = "परिवार को SMS भेजें",
            speakAgain = "फिर से सुनें",
            testDueAlert = "टेस्ट का समय हो गया है",
            refillSoonAlert = "दवा खत्म हो रही है",
            getFromMachine = "मशीन से लें",
            confirmBeforeSave = "मशीन की रीडिंग देखकर ही सहेजें।",
            privacyNoticePrimary = "आपका डेटा केवल आपके फोन में रहता है। आपकी अनुमति के बिना किसी को नहीं भेजा जाता।",
            privacyNoticeSecondary = "",
            walkingTip = "भोजन के बाद 10 मिनट टहलना अच्छा होता है। सीने में दर्द या सांस फूलने पर तुरंत रुकें और डॉक्टर से मिलें।",
            rolePatient = "मैं मरीज़ हूँ",
            roleAsha = "मैं आशा हूँ",
            dpdpTitle = "गोपनीयता सहमति",
            dpdpAgree = "मैं सहमत हूँ"
        )
        AppLanguage.TA -> LocalizedStrings(
            appTitle = "சஹாயம்",
            greeting = "வணக்கம், என்ன செய்ய வேண்டும்? 🙏",
            disclaimerPrimary = "இது மருத்துவர் ஆலோசனைக்கு மாற்று அல்ல",
            disclaimerSecondary = "",
            sugarTitle = "சர்க்கரை பதிவு",
            bpTitle = "பிபி பதிவு",
            medicinesTitle = "என் மருந்துகள்",
            graphTitle = "என் வரைபடம்",
            familyTitle = "குடும்பம்",
            foodTitle = "உணவு",
            testsTitle = "பரிசோதனை",
            walkingTitle = "நடைப்பயிற்சி",
            doctorCallTitle = "மருத்துவர் அழைப்பு",
            settingsTitle = "அமைப்புகள்",
            emergencyCardTitle = "அவசர அட்டை",
            emergencyPrefix = "அவசரம்",
            tapToCall = "அழைக்கவும்",
            backLabel = "பின்",
            saveLabel = "சேமி",
            closeLabel = "மூடு",
            lockLabel = "பூட்டு",
            dangerTitle = "உடனடியாக மருத்துவமனைக்குச் செல்லுங்கள்",
            dangerSub = "",
            sendSmsFamily = "குடும்பத்திற்கு SMS அனுப்பு",
            speakAgain = "மீண்டும் கேள்",
            testDueAlert = "பரிசோதனை நேரம் வந்துவிட்டது",
            refillSoonAlert = "மருந்து தீர்ந்து வருகிறது",
            getFromMachine = "மெஷினிலிருந்து எடு",
            confirmBeforeSave = "அளவைப் பார்த்து உறுதி செய்த பின் சேமிக்கவும்.",
            privacyNoticePrimary = "உங்கள் தரவு உங்கள் போனிலேயே இருக்கும். உங்கள் அனுமதியின்றி யாருக்கும் பகிரப்படாது.",
            privacyNoticeSecondary = "",
            walkingTip = "உணவுக்குப் பிறகு 10 நிமிட நடை நல்லது. நெஞ்சு வலி அல்லது மூச்சுத் திணறல் ஏற்பட்டால் உடனே நிறுத்தி மருத்துவரைப் பாருங்கள்.",
            rolePatient = "நான் நோயாளி",
            roleAsha = "நான் ஆஷா",
            dpdpTitle = "தனியுரிமை ஒப்புதல்",
            dpdpAgree = "நான் ஒப்புக்கொள்கிறேன்"
        )
        AppLanguage.KN -> LocalizedStrings(
            appTitle = "ಸಹಾಯಂ",
            greeting = "ನಮಸ್ಕಾರ, ಏನು ಮಾಡಬೇಕು? 🙏",
            disclaimerPrimary = "ಇದು ವೈದ್ಯರ ಸಲಹೆಗೆ ಪರ್ಯಾಯವಲ್ಲ",
            disclaimerSecondary = "",
            sugarTitle = "ಶುಗರ್ ದಾಖಲೆ",
            bpTitle = "ಬಿಪಿ ದಾಖಲೆ",
            medicinesTitle = "ನನ್ನ ಔಷಧಗಳು",
            graphTitle = "ನನ್ನ ಗ್ರಾಫ್",
            familyTitle = "ಕುಟುಂಬ",
            foodTitle = "ಆಹಾರ",
            testsTitle = "ಪರೀಕ್ಷೆಗಳು",
            walkingTitle = "ನಡಿಗೆ",
            doctorCallTitle = "ಡಾಕ್ಟರ್ ಕರೆ",
            settingsTitle = "ಸೆಟ್ಟಿಂಗ್ಸ್",
            emergencyCardTitle = "ತುರ್ತು ಕಾರ್ಡ್",
            emergencyPrefix = "ತುರ್ತು",
            tapToCall = "ಕರೆ ಮಾಡಿ",
            backLabel = "ಹಿಂದೆ",
            saveLabel = "ಉಳಿಸಿ",
            closeLabel = "ಮುಚ್ಚಿ",
            lockLabel = "ಲಾಕ್",
            dangerTitle = "ತಕ್ಷಣ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ",
            dangerSub = "",
            sendSmsFamily = "ಕುಟುಂಬಕ್ಕೆ SMS ಕಳುಹಿಸಿ",
            speakAgain = "ಮತ್ತೆ ಕೇಳಿ",
            testDueAlert = "ಪರೀಕ್ಷೆಯ ಸಮಯವಾಗಿದೆ",
            refillSoonAlert = "ಔಷಧ ಮುಗಿಯುತ್ತಿದೆ",
            getFromMachine = "ಮೆಷಿನ್‌ನಿಂದ ತೆಗೆದುಕೊಳ್ಳಿ",
            confirmBeforeSave = "ಮೌಲ್ಯವನ್ನು ಪರಿಶೀಲಿಸಿದ ನಂತರವೇ ಉಳಿಸಿ.",
            privacyNoticePrimary = "ನಿಮ್ಮ ಡೇಟಾ ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲೇ ಇರುತ್ತದೆ. ನಿಮ್ಮ ಅನುಮತಿಯಿಲ್ಲದೆ ಯಾರಿಗೂ ಹಂಚಿಕೊಳ್ಳಲಾಗುವುದಿಲ್ಲ.",
            privacyNoticeSecondary = "",
            walkingTip = "ಊಟದ ನಂತರ 10 ನಿಮಿಷ ನಡೆಯುವುದು ಒಳ್ಳೆಯದು. ಎದೆನೋವು ಅಥವಾ ಉಸಿರಾಟದ ತೊಂದರೆ ಆದರೆ ತಕ್ಷಣ ನಿಲ್ಲಿಸಿ ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ.",
            rolePatient = "ನಾನು ರೋಗಿ",
            roleAsha = "ನಾನು ಆಶಾ",
            dpdpTitle = "ಗೌಪ್ಯತೆ ಒಪ್ಪಿಗೆ",
            dpdpAgree = "ನಾನು ಒಪ್ಪುತ್ತೇನೆ"
        )
        AppLanguage.ES -> LocalizedStrings(
            appTitle = "Sahayam",
            greeting = "Hola, ¿qué desea hacer? 🙏",
            disclaimerPrimary = "No sustituye el consejo médico",
            disclaimerSecondary = "",
            sugarTitle = "Registro Azúcar",
            bpTitle = "Registro Presión",
            medicinesTitle = "Mis Medicinas",
            graphTitle = "Mi Gráfico",
            familyTitle = "Familia",
            foodTitle = "Comida",
            testsTitle = "Pruebas",
            walkingTitle = "Caminata",
            doctorCallTitle = "Llamar Doctor",
            settingsTitle = "Ajustes",
            emergencyCardTitle = "Tarjeta Emerg.",
            emergencyPrefix = "Emergencia",
            tapToCall = "Toque para llamar",
            backLabel = "Atrás",
            saveLabel = "Guardar",
            closeLabel = "Cerrar",
            lockLabel = "Bloquear",
            dangerTitle = "Vaya al hospital de inmediato",
            dangerSub = "",
            sendSmsFamily = "Enviar SMS a Familia",
            speakAgain = "Escuchar otra vez",
            testDueAlert = "Prueba médica pendiente",
            refillSoonAlert = "Medicina por agotarse",
            getFromMachine = "Tomar del Equipo",
            confirmBeforeSave = "Confirme el valor antes de guardar.",
            privacyNoticePrimary = "Sus datos permanecen en su teléfono. No los compartimos sin su permiso.",
            privacyNoticeSecondary = "",
            walkingTip = "Caminar 10 minutos después de comer es saludable. Si siente dolor en el pecho o falta de aire, deténgase y consulte al médico.",
            rolePatient = "Soy Paciente",
            roleAsha = "Soy ASHA",
            dpdpTitle = "Consentimiento de Privacidad",
            dpdpAgree = "Acepto"
        )
    }

    fun formatWeight(weightKg: Double, useLbs: Boolean): String {
        return if (useLbs) {
            val lbs = weightKg * 2.20462
            String.format(Locale.US, "%.1f lbs", lbs)
        } else {
            String.format(Locale.US, "%.1f kg", weightKg)
        }
    }

    fun formatDate(timestampMillis: Long, countryMode: CountryMode): String {
        val pattern = countryMode.datePattern
        return SimpleDateFormat(pattern, Locale.US).format(Date(timestampMillis))
    }

    fun formatDateTime(timestampMillis: Long, countryMode: CountryMode): String {
        val pattern = "${countryMode.datePattern}, hh:mm a"
        return SimpleDateFormat(pattern, Locale.US).format(Date(timestampMillis))
    }

    /**
     * Ordered `(Locale, text)` candidates for TTS playback matching the user's selected
     * [language] and [countryMode] regional accent before falling back cleanly.
     */
    fun buildVoiceCandidates(
        language: AppLanguage,
        countryMode: CountryMode,
        primaryText: String,
        fallbackEnText: String
    ): List<Pair<Locale, String>> {
        val enFallback = fallbackEnText.ifBlank { primaryText }
        val result = mutableListOf<Pair<Locale, String>>()
        val seenTags = mutableSetOf<String>()

        fun addCandidate(tag: String, text: String) {
            if (text.isBlank()) return
            val locale = Locale.forLanguageTag(tag)
            val key = locale.toLanguageTag().lowercase(Locale.ROOT)
            if (seenTags.add(key)) {
                result.add(locale to text)
            }
        }

        when (language) {
            AppLanguage.EN -> {
                addCandidate(countryMode.voiceLocaleTag, enFallback)
                countryMode.voiceFallbackLocaleTags.forEach { addCandidate(it, enFallback) }
            }
            AppLanguage.ES -> {
                addCandidate(language.localeTagFor(countryMode), primaryText)
                addCandidate("es-MX", primaryText)
                addCandidate("es-ES", primaryText)
                countryMode.voiceFallbackLocaleTags.forEach { addCandidate(it, enFallback) }
            }
            else -> {
                addCandidate(language.localeTagFor(countryMode), primaryText)
                countryMode.voiceFallbackLocaleTags.forEach { addCandidate(it, enFallback) }
            }
        }
        val sysTag = Locale.getDefault().toLanguageTag()
        if (seenTags.add(sysTag.lowercase(Locale.ROOT))) {
            result.add(Locale.getDefault() to enFallback)
        }
        return result
    }
}
