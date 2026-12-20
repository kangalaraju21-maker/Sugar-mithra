package com.example.utils

object TeluguSpeechParser {
    private val teluguDigitMap = mapOf(
        '౦' to '0', '౧' to '1', '౨' to '2', '౩' to '3', '౪' to '4',
        '౫' to '5', '౬' to '6', '౭' to '7', '౮' to '8', '౯' to '9'
    )

    private val numberRegex = Regex("\\d{1,3}")

    /**
     * Extracts up to 2 spoken numbers from Telugu/English speech transcripts.
     * Supports Arabic numerals ("180"), Telugu numerals ("౧౮౦"), and common word phrases.
     */
    fun extractNumbers(transcripts: List<String>): List<Int> {
        for (raw in transcripts) {
            val normalized = raw.map { teluguDigitMap[it] ?: it }.joinToString("")
            val matches = numberRegex.findAll(normalized)
                .mapNotNull { it.value.toIntOrNull() }
                .filter { it in 20..650 }
                .toList()
            if (matches.isNotEmpty()) return matches

            val wordNumber = parseSimpleWords(normalized.lowercase())
            if (wordNumber != null && wordNumber in 20..650) {
                return listOf(wordNumber)
            }
        }
        return emptyList()
    }

    private fun parseSimpleWords(text: String): Int? {
        var total = 0
        val hundreds = mapOf(
            "నూట" to 100, "వంద" to 100, "one hundred" to 100, "hundred" to 100,
            "రెండు వందల" to 200, "two hundred" to 200,
            "మూడు వందల" to 300, "three hundred" to 300,
            "నాలుగు వందల" to 400, "four hundred" to 400
        )
        for ((k, v) in hundreds) {
            if (text.contains(k)) {
                total += v
                break
            }
        }
        val tens = mapOf(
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
        val ones = mapOf(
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
