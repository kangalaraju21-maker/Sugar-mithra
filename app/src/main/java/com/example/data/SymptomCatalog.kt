package com.example.data

import com.example.utils.AppLanguage

enum class SymptomResultLevel(
    val code: String,
    val titleTe: String,
    val titleEn: String,
    val titleHi: String,
    val titleEs: String
) {
    RED(
        code = "RED",
        titleTe = "వెంటనే ఆసుపత్రికి వెళ్లండి",
        titleEn = "Go to hospital immediately",
        titleHi = "तुरंत अस्पताल जाएं",
        titleEs = "Vaya al hospital de inmediato"
    ),
    YELLOW(
        code = "YELLOW",
        titleTe = "ఈరోజే డాక్టర్ ని కలవండి",
        titleEn = "See doctor today",
        titleHi = "आज ही डॉक्टर को दिखाएं",
        titleEs = "Consulte al médico hoy"
    ),
    GREEN(
        code = "GREEN",
        titleTe = "ఇంట్లో విశ్రాంతి తీసుకోండి, ఎక్కువైతే డాక్టర్ ని కలవండి",
        titleEn = "Rest at home, see doctor if worse",
        titleHi = "घर पर आराम करें, बढ़ने पर डॉक्टर को दिखाएं",
        titleEs = "Descanse en casa, consulte al médico si empeora"
    );

    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.TE -> titleTe
        AppLanguage.HI -> titleHi
        AppLanguage.EN -> titleEn
        AppLanguage.ES -> titleEs
        AppLanguage.TA, AppLanguage.KN -> titleTe
    }

    fun secondaryTitle(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> titleTe
        else -> titleEn
    }

    companion object {
        fun fromCode(code: String): SymptomResultLevel =
            entries.firstOrNull { it.code == code } ?: GREEN
    }
}

data class SymptomQuestion(
    val id: String,
    val emoji: String,
    val te: String,
    val hi: String,
    val en: String,
    val es: String,
    val immediateRed: Boolean
) {
    fun primaryText(language: AppLanguage): String = when (language) {
        AppLanguage.TE -> te
        AppLanguage.HI -> hi
        AppLanguage.EN -> en
        AppLanguage.ES -> es
        AppLanguage.TA, AppLanguage.KN -> te
    }

    fun secondaryText(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> te
        else -> en
    }
}

object SymptomCatalog {
    val QUESTIONS: List<SymptomQuestion> = listOf(
        SymptomQuestion(
            id = "chest_pain",
            emoji = "❤️",
            te = "ఛాతీ నొప్పి ఉందా?",
            hi = "क्या सीने में दर्द है?",
            en = "Chest pain?",
            es = "¿Tiene dolor en el pecho?",
            immediateRed = true
        ),
        SymptomQuestion(
            id = "breathing",
            emoji = "😮‍💨",
            te = "ఊపిరి ఆడటం కష్టమా?",
            hi = "क्या सांस लेने में तकलीफ है?",
            en = "Difficulty breathing?",
            es = "¿Tiene dificultad para respirar?",
            immediateRed = true
        ),
        SymptomQuestion(
            id = "weakness",
            emoji = "🫠",
            te = "ముఖం / చేయి / కాలు వంకరగా ఉందా?",
            hi = "क्या चेहरे / हाथ / पैर में कमजोरी या टेढ़ापन है?",
            en = "Face/arm/leg weakness?",
            es = "¿Tiene debilidad en la cara, brazo o pierna?",
            immediateRed = true
        ),
        SymptomQuestion(
            id = "high_fever",
            emoji = "🌡️",
            te = "ఎక్కువ జ్వరం ఉందా?",
            hi = "क्या तेज बुखार है?",
            en = "High fever?",
            es = "¿Tiene fiebre alta?",
            immediateRed = false
        ),
        SymptomQuestion(
            id = "vomiting",
            emoji = "🤢",
            te = "వాంతులు / విరేచనాలు ఉన్నాయా?",
            hi = "क्या उल्टी / दस्त हो रहे हैं?",
            en = "Vomiting / loose motions?",
            es = "¿Tiene vómitos o diarrea?",
            immediateRed = false
        ),
        SymptomQuestion(
            id = "stomach_pain",
            emoji = "😣",
            te = "కడుపు నొప్పి ఎక్కువగా ఉందా?",
            hi = "क्या पेट में तेज दर्द है?",
            en = "Severe stomach pain?",
            es = "¿Tiene dolor fuerte de estómago?",
            immediateRed = false
        ),
        SymptomQuestion(
            id = "dizziness",
            emoji = "😵",
            te = "తల తిరుగుతోందా?",
            hi = "क्या चक्कर आ रहे हैं?",
            en = "Dizziness?",
            es = "¿Siente mareos?",
            immediateRed = false
        ),
        SymptomQuestion(
            id = "bleeding",
            emoji = "🩸",
            te = "గాయం / రక్తం వస్తోందా?",
            hi = "क्या चोट / खून बह रहा है?",
            en = "Injury / bleeding?",
            es = "¿Tiene herida o sangrado?",
            immediateRed = true
        ),
        SymptomQuestion(
            id = "bite",
            emoji = "🐍",
            te = "పాము / కుక్క కరిచిందా?",
            hi = "क्या सांप / कुत्ते ने काटा है?",
            en = "Snake / dog bite?",
            es = "¿Mordedura de serpiente o perro?",
            immediateRed = true
        ),
        SymptomQuestion(
            id = "pregnancy_pain",
            emoji = "🤰",
            te = "గర్భవతిగా ఉన్నారా, నొప్పులు వస్తున్నాయా?",
            hi = "क्या आप गर्भवती हैं और दर्द हो रहा है?",
            en = "Pregnant with pain?",
            es = "¿Está embarazada con dolor?",
            immediateRed = true
        )
    )

    fun evaluate(answers: Map<String, Boolean>): SymptomResultLevel {
        val yesIds = answers.filterValues { it }.keys
        if (yesIds.isEmpty()) return SymptomResultLevel.GREEN
        if (QUESTIONS.any { it.immediateRed && yesIds.contains(it.id) }) {
            return SymptomResultLevel.RED
        }
        // Multiple urgent non-red warning symptoms together escalate safely to RED.
        if (yesIds.size >= 3) {
            return SymptomResultLevel.RED
        }
        return SymptomResultLevel.YELLOW
    }

    fun yesButtonPrimary(language: AppLanguage): String = when (language) {
        AppLanguage.TE -> "అవును"
        AppLanguage.HI -> "हाँ"
        AppLanguage.EN -> "Yes"
        AppLanguage.ES -> "Sí"
        AppLanguage.TA, AppLanguage.KN -> "అవును"
    }

    fun noButtonPrimary(language: AppLanguage): String = when (language) {
        AppLanguage.TE -> "కాదు"
        AppLanguage.HI -> "नहीं"
        AppLanguage.EN -> "No"
        AppLanguage.ES -> "No"
        AppLanguage.TA, AppLanguage.KN -> "కాదు"
    }

    fun summaryOfYesAnswers(answers: Map<String, Boolean>): String {
        val labels = QUESTIONS.filter { answers[it.id] == true }.map { it.en }
        return if (labels.isEmpty()) "None" else labels.joinToString(", ")
    }
}
