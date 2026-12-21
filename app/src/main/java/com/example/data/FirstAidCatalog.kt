package com.example.data

data class FirstAidStep(
    val stepTe: String,
    val stepEn: String
)

data class FirstAidGuide(
    val id: String,
    val emoji: String,
    val titleTe: String,
    val titleEn: String,
    val steps: List<FirstAidStep>
)

object FirstAidCatalog {
    fun guidesForEmergencyNumber(emergencyNumber: String): List<FirstAidGuide> {
        val firstLineTe = "ముందు $emergencyNumber కి కాల్ చేయండి."
        val firstLineEn = "Call $emergencyNumber emergency first."
        return listOf(
            FirstAidGuide(
                id = "snake_bite",
                emoji = "🐍",
                titleTe = "పాము కాటు",
                titleEn = "Snake Bite",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("వ్యక్తిని ప్రశాంతంగా పడుకోబెట్టండి. కదలకుండా ఉంచండి.", "Keep the person calm and lying still."),
                    FirstAidStep("కరిచిన చోట ఉన్న ఉంగరాలు, గాజులు, గడియారం తీసేయండి.", "Remove rings, bangles, or tight cloth near the bite."),
                    FirstAidStep("కోయకండి, రక్తం పీల్చకండి, కట్టు గట్టిగా కట్టకండి.", "Do NOT cut, suck the wound, or tie a tight band."),
                    FirstAidStep("వెంటనే ఆసుపత్రికి తీసుకెళ్లండి.", "Take to the nearest hospital immediately.")
                )
            ),
            FirstAidGuide(
                id = "burns",
                emoji = "🔥",
                titleTe = "కాలిన గాయం",
                titleEn = "Burns",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("కాలిన భాగాన్ని 15–20 నిమిషాలు చల్లని నీటితో కడగండి.", "Cool the burn under clean running water for 15–20 minutes."),
                    FirstAidStep("బట్టలు అంటుకుంటే బలవంతంగా తీయకండి.", "Do NOT pull off cloth stuck to the skin."),
                    FirstAidStep("నూనె, పేస్ట్, మంచు, పసుపు రాయకండి.", "Do NOT put oil, toothpaste, ice, or powders."),
                    FirstAidStep("శుభ్రమైన మెత్తటి గుడ్డతో కప్పి ఆసుపత్రికి వెళ్లండి.", "Cover loosely with a clean cloth and go to hospital.")
                )
            ),
            FirstAidGuide(
                id = "heart_attack",
                emoji = "❤️",
                titleTe = "గుండెపోటు లక్షణాలు",
                titleEn = "Heart Attack Signs",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("వ్యక్తిని కూర్చోబెట్టి విశ్రాంతి ఇప్పించండి.", "Help the person sit down and stay calm."),
                    FirstAidStep("బిగుతుగా ఉన్న బట్టలు వదులు చేయండి.", "Loosen tight clothing around chest and neck."),
                    FirstAidStep("ఆహారం, నీరు బలవంతంగా ఇవ్వకండి.", "Do NOT force food or water."),
                    FirstAidStep("వాహనంలో ఆసుపత్రికి తీసుకువెళ్లండి. వ్యక్తిని నడిపించకండి.", "Do NOT let the person walk. Arrange immediate transport.")
                )
            ),
            FirstAidGuide(
                id = "delivery",
                emoji = "🤰",
                titleTe = "ప్రసవ అత్యవసరం",
                titleEn = "Delivery Emergency",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("తల్లిని శుభ్రమైన, వెచ్చని చోట పడుకోబెట్టండి.", "Keep the mother lying on a clean, warm surface."),
                    FirstAidStep("ASHA లేదా ఆరోగ్య కార్యకర్తకు వెంటనే సమాచారం ఇవ్వండి.", "Inform ASHA or health worker immediately."),
                    FirstAidStep("చేతులను సబ్బు, నీటితో శుభ్రంగా కడుక్కోండి.", "Wash hands well with soap and clean water."),
                    FirstAidStep("వైద్య సహాయం వచ్చే వరకు తల్లిని ప్రశాంతంగా ఉంచి రక్తస్రావాన్ని గమనించండి.", "Keep mother calm and watch for heavy bleeding until help arrives.")
                )
            ),
            FirstAidGuide(
                id = "bleeding",
                emoji = "🩸",
                titleTe = "రక్తం వస్తోంది",
                titleEn = "Bleeding",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("శుభ్రమైన గుడ్డతో గాయంపై గట్టిగా నొక్కి పట్టుకోండి.", "Press firmly on the wound with a clean cloth."),
                    FirstAidStep("చేయి లేదా కాలు అయితే కొద్దిగా పైకి ఎత్తి ఉంచండి.", "Raise the injured arm or leg gently if possible."),
                    FirstAidStep("పాత గుడ్డ తడిస్తే తీయకుండా దానిపై మరో గుడ్డ పెట్టండి.", "If cloth soaks through, add another cloth on top."),
                    FirstAidStep("రక్తం ఆగకపోతే వెంటనే ఆసుపత్రికి తీసుకెళ్లండి.", "Go to the hospital immediately if bleeding continues.")
                )
            ),
            FirstAidGuide(
                id = "fracture",
                emoji = "🦴",
                titleTe = "ఎముక విరిగింది",
                titleEn = "Fracture",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("గాయపడిన భాగాన్ని కదపకండి, తిప్పకండి.", "Do NOT move or try to straighten the injured limb."),
                    FirstAidStep("కార్డ్‌బోర్డ్ లేదా కర్రతో మెత్తగా ఆధారం ఇవ్వండి.", "Support it gently with a padded splint or folded cloth."),
                    FirstAidStep("మర్దన చేయడం లేదా లాగడం చేయకండి.", "Do NOT massage or pull the injured area."),
                    FirstAidStep("ఆసుపత్రికి జాగ్రత్తగా తీసుకెళ్లండి.", "Transport carefully to the hospital for care.")
                )
            ),
            FirstAidGuide(
                id = "unconscious",
                emoji = "😵",
                titleTe = "స్పృహ తప్పారు",
                titleEn = "Unconscious",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("పేరుతో పిలిచి, భుజాన్ని మెల్లగా తట్టి చూడండి.", "Call loudly and tap the shoulder gently."),
                    FirstAidStep("ఊపిరి ఆడుతోందో లేదో దగ్గరగా గమనించండి.", "Check if the person is breathing."),
                    FirstAidStep("నోటిలో ఏమీ వేయకండి, నీరు పోయకండి.", "Do NOT put anything or water in the mouth."),
                    FirstAidStep("ఊపిరి ఆడుతుంటే పక్కకు తిప్పి పడుకోబెట్టి సహాయం కోసం వేచి ఉండండి.", "If breathing, turn gently onto one side until help arrives.")
                )
            ),
            FirstAidGuide(
                id = "dog_bite",
                emoji = "🐶",
                titleTe = "కుక్క కాటు",
                titleEn = "Dog Bite",
                steps = listOf(
                    FirstAidStep(firstLineTe, firstLineEn),
                    FirstAidStep("గాయాన్ని వెంటనే సబ్బు, నీటితో 15 నిమిషాలు కడగండి.", "Wash the bite with soap and running water for 15 minutes."),
                    FirstAidStep("గాయంపై పసుపు, మిరపకాయ లేదా పేస్ట్ రాయకండి.", "Do NOT apply turmeric, chili, oil, or paste."),
                    FirstAidStep("రక్తం వస్తుంటే శుభ్రమైన గుడ్డతో మెల్లగా నొక్కండి.", "If bleeding, press lightly with a clean cloth."),
                    FirstAidStep("ఇంజెక్షన్ కోసం అదే రోజు ఆసుపత్రికి తప్పకుండా వెళ్లండి.", "Go to the hospital the same day for medical care.")
                )
            )
        )
    }
}
