package com.example

import com.example.data.SugarMealType
import com.example.utils.TeluguSpeechParser
import org.junit.Assert.assertEquals
import org.junit.Test

class TeluguSpeechParserTest {

    @Test
    fun parsesPlainDigitsAndBpPairs() {
        assertEquals(listOf(145), TeluguSpeechParser.extractNumbers(listOf("145")))
        assertEquals(listOf(120, 80), TeluguSpeechParser.extractNumbers(listOf("120/80")))
        assertEquals(listOf(120, 80), TeluguSpeechParser.extractNumbers(listOf("120 by 80")))
        assertEquals(listOf(130, 85), TeluguSpeechParser.extractNumbers(listOf("బిపి 130 85")))
        assertEquals(listOf(180), TeluguSpeechParser.extractNumbers(listOf("౧౮౦")))
    }

    @Test
    fun parsesMixedTeluguWordAndDigits() {
        assertEquals(listOf(120), TeluguSpeechParser.extractNumbers(listOf("నూట 20")))
        assertEquals(listOf(240), TeluguSpeechParser.extractNumbers(listOf("రెండు వందల 40")))
        assertEquals(listOf(120, 80), TeluguSpeechParser.extractNumbers(listOf("నూట 20 బై 80")))
        assertEquals(listOf(135), TeluguSpeechParser.extractNumbers(listOf("one hundred 35")))
    }

    @Test
    fun parsesTeluguWordsAndShorthandEnglish() {
        assertEquals(listOf(120, 80), TeluguSpeechParser.extractNumbers(listOf("నూట ఇరవై బై ఎనభై")))
        assertEquals(listOf(200), TeluguSpeechParser.extractNumbers(listOf("రెండు వందలు")))
        assertEquals(listOf(300), TeluguSpeechParser.extractNumbers(listOf("మూడు వందలు")))
        assertEquals(listOf(115), TeluguSpeechParser.extractNumbers(listOf("నూట పదిహేను")))
        assertEquals(listOf(120), TeluguSpeechParser.extractNumbers(listOf("one twenty")))
        assertEquals(listOf(180), TeluguSpeechParser.extractNumbers(listOf("one eighty")))
    }

    @Test
    fun detectsMealContext() {
        assertEquals(SugarMealType.FASTING, TeluguSpeechParser.detectMealType(listOf("పరగడుపు 110")))
        assertEquals(SugarMealType.AFTER_FOOD, TeluguSpeechParser.detectMealType(listOf("తిన్న తర్వాత 180")))
        assertEquals(SugarMealType.NIGHT, TeluguSpeechParser.detectMealType(listOf("night 140")))
    }
}
