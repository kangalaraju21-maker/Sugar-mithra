package com.example.utils

import com.example.data.SugarMealType

object TeluguSpeechParser {
    private val regionalDigitMap = mapOf(
        // Telugu
        '౦' to '0', '౧' to '1', '౨' to '2', '౩' to '3', '౪' to '4',
        '౫' to '5', '౬' to '6', '౭' to '7', '౮' to '8', '౯' to '9',
        // Devanagari (Hindi)
        '०' to '0', '१' to '1', '२' to '2', '३' to '3', '४' to '4',
        '५' to '5', '६' to '6', '७' to '7', '८' to '8', '९' to '9',
        // Tamil
        '௦' to '0', '௧' to '1', '௨' to '2', '௩' to '3', '௪' to '4',
        '௫' to '5', '௬' to '6', '௭' to '7', '௮' to '8', '௯' to '9',
        // Kannada
        '೦' to '0', '೧' to '1', '೨' to '2', '೩' to '3', '೪' to '4',
        '೫' to '5', '೬' to '6', '೭' to '7', '೮' to '8', '೯' to '9',
        // Arabic-Indic (UAE)
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9'
    )

    private val numberRegex = Regex("\\d{1,3}")
    private val pairSplitRegex = Regex("(?i)\\s*(?:/|\\\\|-|–|\\bby\\b|\\bover\\b|\\band\\b|\\bto\\b|\\bpor\\b|\\bsobre\\b|బై|మరియు|ఓవర్|నుండి|बाय|ओवर|और|பார்|ಮತ್ತು|على|و)\\s*")

    /**
     * Extracts up to 2 spoken numbers from Telugu/English speech transcripts.
     * Supports Arabic numerals ("180", "120/80", "120 by 80", "120 80"),
     * Telugu numerals ("౧౮౦"), mixed word+digit ("నూట 20" -> 120, "రెండు వందల 40" -> 240),
     * shorthand English ("one twenty" -> 120), and full Telugu/English word phrases
     * including pairs like "నూట ఇరవై బై ఎనభై", "రెండు వందలు", "నూట పదిహేను".
     */
    fun extractNumbers(transcripts: List<String>): List<Int> {
        for (raw in transcripts) {
            val normalized = raw
                .map { regionalDigitMap[it] ?: it }
                .joinToString("")
                .trim()
            if (normalized.isEmpty()) continue
            val lower = normalized.lowercase()

            // First split into pair parts if the speaker said "by / over / బై / /"
            val parts = lower.split(pairSplitRegex)
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (parts.size >= 2) {
                val parsedPair = parts.mapNotNull { parseSingleReading(it) }
                    .filter { it in 20..650 }
                if (parsedPair.isNotEmpty()) return parsedPair.take(2)
            }

            // Extract pure digit sequences when NOT preceded by a Telugu/English hundreds prefix
            // (so "నూట 20" parses as 120 instead of 20!)
            val singleCombined = parseSingleReading(lower)
            val digitMatches = numberRegex.findAll(normalized)
                .mapNotNull { it.value.toIntOrNull() }
                .filter { it in 20..650 }
                .toList()

            if (digitMatches.size >= 2) {
                return digitMatches.take(2)
            }
            if (singleCombined != null && singleCombined in 20..650) {
                return listOf(singleCombined)
            }
            if (digitMatches.isNotEmpty()) {
                return digitMatches.take(2)
            }
        }
        return emptyList()
    }

    /**
     * Detects optional spoken meal context for Sugar readings (e.g., fasting, after food, night).
     */
    fun detectMealType(transcripts: List<String>): SugarMealType? {
        val combined = transcripts.joinToString(" ").lowercase()
        return when {
            combined.contains("పరగడుపు") || combined.contains("తినకముందు") ||
                combined.contains("టిఫిన్ ముందు") || combined.contains("భోజనానికి ముందు") ||
                combined.contains("खाली पेट") || combined.contains("खाने से पहले") ||
                combined.contains("வெறும் வயிறு") || combined.contains("சாப்பிடும் முன்") ||
                combined.contains("ಖಾಲಿ ಹೊಟ್ಟೆ") || combined.contains("ತಿನ್ನುವ ಮೊದಲು") ||
                combined.contains("ayunas") || combined.contains("antes de comer") ||
                combined.contains("صائم") || combined.contains("قبل الأكل") ||
                combined.contains("fasting") || combined.contains("before food") ||
                combined.contains("empty stomach") -> SugarMealType.FASTING

            combined.contains("తిన్న తర్వాత") || combined.contains("భోజనం తర్వాత") ||
                combined.contains("తిన్నాక") || combined.contains("खाने के बाद") ||
                combined.contains("சாப்பிட்ட பிறகு") || combined.contains("ಊಟದ ನಂತರ") ||
                combined.contains("después de comer") || combined.contains("بعد الأكل") ||
                combined.contains("after food") || combined.contains("after meal") ||
                combined.contains("post meal") || combined.contains(" pp") ||
                combined == "pp" -> SugarMealType.AFTER_FOOD

            combined.contains("రాత్రి") || combined.contains("నిద్ర") ||
                combined.contains("रात") || combined.contains("இரவு") ||
                combined.contains("ರಾತ್ರಿ") || combined.contains("noche") ||
                combined.contains("ليل") || combined.contains("night") ||
                combined.contains("bedtime") -> SugarMealType.NIGHT

            else -> null
        }
    }

    private fun parseSingleReading(rawText: String): Int? {
        val text = rawText.replace(Regex("[,.;:!?]"), " ").replace(Regex("\\s+"), " ").trim()
        if (text.isEmpty()) return null

        // Handle mixed Telugu/English hundreds word + digits, e.g., "నూట 20", "రెండు వందల 45", "two hundred 30"
        val mixedHundredMatch = Regex("(నాలుగు\\s*వంద[లలు]|మూడు\\s*వంద[లలు]|రెండు\\s*వంద[లలు]|నూట|వంద|four\\s+hundred|three\\s+hundred|two\\s+hundred|one\\s+hundred|hundred)\\s*(?:and\\s*)?(\\d{1,2})").find(text)
        if (mixedHundredMatch != null) {
            val hWord = mixedHundredMatch.groupValues[1]
            val tail = mixedHundredMatch.groupValues[2].toIntOrNull() ?: 0
            val base = hundredValue(hWord)
            if (base > 0 && tail in 0..99) return base + tail
        }

        // Plain Arabic digits without a preceding hundreds word
        val directDigits = numberRegex.findAll(text)
            .mapNotNull { it.value.toIntOrNull() }
            .filter { it in 20..650 }
            .toList()
        if (directDigits.size == 1 && !hasHundredsWord(text)) {
            return directDigits.first()
        }

        // Word-based Telugu & English parsing (including teens & shorthand "one twenty")
        return parseSimpleWords(text)
    }

    private fun hasHundredsWord(text: String): Boolean =
        listOf("వంద", "నూట", "hundred").any { text.contains(it) }

    private fun hundredValue(phrase: String): Int {
        val clean = phrase.replace("\\s+".toRegex(), " ")
        return when {
            clean.contains("నాలుగు") || clean.contains("four") -> 400
            clean.contains("మూడు") || clean.contains("three") -> 300
            clean.contains("రెండు") || clean.contains("two") -> 200
            clean.contains("నూట") || clean.contains("వంద") || clean.contains("hundred") -> 100
            else -> 0
        }
    }

    private fun parseSimpleWords(text: String): Int? {
        var total = 0
        var matchedHundred = false

        // Order longest phrases first so "రెండు వందలు" / "రెండు వందల" never match plain "వంద"
        val hundreds = listOf(
            "నాలుగు వందలు" to 400, "నాలుగువందలు" to 400, "నాలుగు వందల" to 400, "నాలుగువందల" to 400,
            "four hundred" to 400,
            "మూడు వందలు" to 300, "మూడువందలు" to 300, "మూడు వందల" to 300, "మూడువందల" to 300,
            "three hundred" to 300,
            "రెండు వందలు" to 200, "రెండువందలు" to 200, "రెండు వందల" to 200, "రెండువందల" to 200,
            "two hundred" to 200,
            "నూట" to 100, "one hundred" to 100, "వంద" to 100, "hundred" to 100
        )
        for ((k, v) in hundreds) {
            if (text.contains(k)) {
                total += v
                matchedHundred = true
                break
            }
        }

        // Check shorthand English like "one twenty" (120), "one eighty" (180), "two forty" (240)
        if (!matchedHundred) {
            val shorthandPrefix = listOf(
                "one " to 100,
                "two " to 200,
                "three " to 300,
                "four " to 400
            )
            val tensWords = listOf(
                "ninety", "eighty", "seventy", "sixty", "fifty",
                "forty", "thirty", "twenty", "nineteen", "eighteen",
                "seventeen", "sixteen", "fifteen", "fourteen", "thirteen",
                "twelve", "eleven", "ten"
            )
            for ((prefix, hVal) in shorthandPrefix) {
                if (text.contains(prefix) && tensWords.any { text.contains("$prefix$it") }) {
                    total += hVal
                    matchedHundred = true
                    break
                }
            }
        }

        // Teens (checked before tens/ones so "పదిహేను" doesn't match "ఐదు" alone)
        val teens = listOf(
            "పందొమ్మిది" to 19, "nineteen" to 19,
            "పద్దెనిమిది" to 18, "eighteen" to 18,
            "పదిహేడు" to 17, "seventeen" to 17,
            "పదహారు" to 16, "sixteen" to 16,
            "పదిహేను" to 15, "fifteen" to 15,
            "పద్నాలుగు" to 14, "fourteen" to 14,
            "పదమూడు" to 13, "thirteen" to 13,
            "పన్నెండు" to 12, "twelve" to 12,
            "పదకొండు" to 11, "eleven" to 11
        )
        var matchedTeen = false
        for ((k, v) in teens) {
            if (text.contains(k)) {
                total += v
                matchedTeen = true
                break
            }
        }

        if (!matchedTeen) {
            val tens = listOf(
                "తొంభై" to 90, "ninety" to 90,
                "ఎనభై" to 80, "eighty" to 80,
                "డెబ్బై" to 70, "seventy" to 70,
                "అరవై" to 60, "sixty" to 60,
                "యాభై" to 50, "fifty" to 50,
                "నలభై" to 40, "forty" to 40,
                "ముప్పై" to 30, "thirty" to 30,
                "ఇరవై" to 20, "twenty" to 20,
                "పది" to 10, "ten" to 10
            )
            for ((k, v) in tens) {
                if (text.contains(k)) {
                    total += v
                    break
                }
            }

            val ones = listOf(
                "తొమ్మిది" to 9, "nine" to 9,
                "ఎనిమిది" to 8, "eight" to 8,
                "ఏడు" to 7, "seven" to 7,
                "ఆరు" to 6, "six" to 6,
                "ఐదు" to 5, "five" to 5,
                "నాలుగు" to 4, "four" to 4,
                "మూడు" to 3, "three" to 3,
                "రెండు" to 2, "two" to 2,
                "ఒకటి" to 1, "one" to 1
            )
            if (total > 0) {
                // Only add ones digit if it appears after the hundred/tens portion (not the leading "రెండు" in "రెండు వందల")
                val tailCheck = text
                    .replace("నాలుగు వందలు", "").replace("నాలుగువందలు", "")
                    .replace("నాలుగు వందల", "").replace("నాలుగువందల", "")
                    .replace("మూడు వందలు", "").replace("మూడువందలు", "")
                    .replace("మూడు వందల", "").replace("మూడువందల", "")
                    .replace("రెండు వందలు", "").replace("రెండువందలు", "")
                    .replace("రెండు వందల", "").replace("రెండువందల", "")
                    .replace("four hundred", "").replace("three hundred", "")
                    .replace("two hundred", "").replace("one hundred", "")
                    .replace(Regex("\\b(one|two|three|four)\\s+(?=(ninety|eighty|seventy|sixty|fifty|forty|thirty|twenty|ten))"), "")
                    .trim()
                for ((k, v) in ones) {
                    if (tailCheck.endsWith(k) || tailCheck.contains(" $k")) {
                        total += v
                        break
                    }
                }
            }
        }
        return if (total > 0) total else null
    }
}
