package com.example.utils

import com.example.data.SugarMealType

object TeluguSpeechParser {
    private val teluguDigitMap = mapOf(
        '౦' to '0', '౧' to '1', '౨' to '2', '౩' to '3', '౪' to '4',
        '౫' to '5', '౬' to '6', '౭' to '7', '౮' to '8', '౯' to '9'
    )

    private val numberRegex = Regex("\\d{1,3}")
    private val pairSplitRegex = Regex("(?i)\\s*(?:/|\\\\|\\bby\\b|\\bover\\b|\\band\\b|బై|మరియు|ఓవర్)\\s*")

    /**
     * Extracts up to 2 spoken numbers from Telugu/English speech transcripts.
     * Supports Arabic numerals ("180", "120/80", "120 by 80"), Telugu numerals ("౧౮౦"),
     * and common Telugu/English word phrases (including pairs like "నూట ఇరవై బై ఎనభై").
     */
    fun extractNumbers(transcripts: List<String>): List<Int> {
        for (raw in transcripts) {
            val normalized = raw.map { teluguDigitMap[it] ?: it }.joinToString("")
            val lower = normalized.lowercase()

            val digitMatches = numberRegex.findAll(normalized)
                .mapNotNull { it.value.toIntOrNull() }
                .filter { it in 20..650 }
                .toList()
            if (digitMatches.isNotEmpty()) return digitMatches

            val parts = lower.split(pairSplitRegex).map { it.trim() }.filter { it.isNotEmpty() }
            if (parts.size >= 2) {
                val parsedPair = parts.mapNotNull { parseSimpleWords(it) }.filter { it in 20..650 }
                if (parsedPair.isNotEmpty()) return parsedPair.take(2)
            }

            val wordNumber = parseSimpleWords(lower)
            if (wordNumber != null && wordNumber in 20..650) {
                return listOf(wordNumber)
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
                combined.contains("fasting") || combined.contains("before food") ||
                combined.contains("empty stomach") -> SugarMealType.FASTING

            combined.contains("తిన్న తర్వాత") || combined.contains("భోజనం తర్వాత") ||
                combined.contains("after food") || combined.contains("after meal") ||
                combined.contains("post meal") || combined.contains("pp") -> SugarMealType.AFTER_FOOD

            combined.contains("రాత్రి") || combined.contains("నిద్ర") ||
                combined.contains("night") || combined.contains("bedtime") -> SugarMealType.NIGHT

            else -> null
        }
    }

    private fun parseSimpleWords(text: String): Int? {
        var total = 0
        // Order longest phrases first so "రెండు వందల" never matches plain "వంద"
        val hundreds = listOf(
            "నాలుగు వందల" to 400, "four hundred" to 400,
            "మూడు వందల" to 300, "three hundred" to 300,
            "రెండు వందల" to 200, "two hundred" to 200,
            "నూట" to 100, "one hundred" to 100, "వంద" to 100, "hundred" to 100
        )
        for ((k, v) in hundreds) {
            if (text.contains(k)) {
                total += v
                break
            }
        }
        val tens = listOf(
            "తొంభై" to 90, "ninety" to 90,
            "ఎనభై" to 80, "eighty" to 80,
            "డెబ్బై" to 70, "seventy" to 70,
            "అరవై" to 60, "sixty" to 60,
            "యాభై" to 50, "fifty" to 50,
            "నలభై" to 40, "forty" to 40,
            "ముప్పై" to 30, "thirty" to 30,
            "ఇరవై" to 20, "twenty" to 20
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
            for ((k, v) in ones) {
                if (text.endsWith(k) || text.contains(" $k")) {
                    total += v
                    break
                }
            }
        }
        return if (total > 0) total else null
    }
}
