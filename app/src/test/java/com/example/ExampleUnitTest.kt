package com.example

import com.example.data.MedicineEntity
import com.example.data.SugarMealType
import com.example.utils.BadgeLevel
import com.example.utils.HealthSafetyUtils
import com.example.utils.MedicineReminderUtils
import com.example.utils.TeluguSpeechParser
import com.example.utils.bpVoiceAnnouncement
import com.example.utils.sugarVoiceAnnouncement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun parsesBpDigitPairs() {
        assertEquals(listOf(120, 80), TeluguSpeechParser.extractNumbers(listOf("120 by 80")))
        assertEquals(listOf(135, 85), TeluguSpeechParser.extractNumbers(listOf("135/85")))
    }

    @Test
    fun parsesTeluguWordNumbersAndPairs() {
        assertEquals(listOf(250), TeluguSpeechParser.extractNumbers(listOf("రెండు వందల యాభై")))
        assertEquals(listOf(120, 80), TeluguSpeechParser.extractNumbers(listOf("నూట ఇరవై బై ఎనభై")))
    }

    @Test
    fun parsesTeluguDigits() {
        assertEquals(listOf(180), TeluguSpeechParser.extractNumbers(listOf("౧౮౦")))
    }

    @Test
    fun detectsMealTypeFromSpeech() {
        assertEquals(SugarMealType.FASTING, TeluguSpeechParser.detectMealType(listOf("పరగడుపున 110")))
        assertEquals(SugarMealType.AFTER_FOOD, TeluguSpeechParser.detectMealType(listOf("తిన్న తర్వాత 165")))
        assertEquals(SugarMealType.NIGHT, TeluguSpeechParser.detectMealType(listOf("night sugar 140")))
    }

    @Test
    fun buildsPersonalizedSugarAndBpVoiceAnnouncements() {
        val highSugar = HealthSafetyUtils.sugarVoiceAnnouncement("Raju", 240)
        assertEquals(BadgeLevel.CAUTION, highSugar.level)
        assertTrue(highSugar.textTe.contains("Raju గారు"))
        assertTrue(highSugar.textTe.contains("240"))

        val highBp = HealthSafetyUtils.bpVoiceAnnouncement("Raju", 150, 95)
        assertEquals(BadgeLevel.CAUTION, highBp.level)
        assertTrue(highBp.textTe.contains("Raju గారు"))
        assertTrue(highBp.textTe.contains("150"))

        val normalSugar = HealthSafetyUtils.sugarVoiceAnnouncement("", 110)
        assertEquals(BadgeLevel.OK, normalSugar.level)
    }

    @Test
    fun parsesMedicineTimeLabelsAndFormatsSpokenTelugu() {
        assertEquals(7 to 30, MedicineReminderUtils.parseTimeLabelToHourMinute("ఉదయం 7:30 AM"))
        assertEquals(13 to 0, MedicineReminderUtils.parseTimeLabelToHourMinute("మధ్యాహ్నం 1:00 PM"))
        assertEquals(20 to 30, MedicineReminderUtils.parseTimeLabelToHourMinute("రాత్రి 8:30"))
        assertEquals(19 to 45, MedicineReminderUtils.parseTimeLabelToHourMinute("19:45"))
        assertEquals(7 to 30, MedicineReminderUtils.parseTimeLabelToHourMinute("ఉదయం ౭:౩౦ AM"))

        assertEquals("ఉదయం 7 గంటల 30 నిమిషాలకు", MedicineReminderUtils.formatSpokenTimeTe(7, 30))
        assertEquals("ఉదయం 8 గంటలకు", MedicineReminderUtils.formatSpokenTimeTe(8, 0))
        assertEquals("మధ్యాహ్నం 1 గంట 15 నిమిషాలకు", MedicineReminderUtils.formatSpokenTimeTe(13, 15))
    }

    @Test
    fun buildsPersonalizedDueAndMissedTabletMessages() {
        val med = MedicineEntity(
            id = 1L,
            name = "మెట్‌ఫార్మిన్ / Metformin",
            timeLabel = "ఉదయం 7:30 AM",
            category = "SUGAR"
        )
        val dueMsg = MedicineReminderUtils.buildReminderAnnouncement("రాజు", med, isMissedFollowUp = false)
        assertFalse(dueMsg.isMissed)
        assertTrue(dueMsg.bodyTe.contains("రాజు గారు"))
        assertTrue(dueMsg.bodyTe.contains("7:30"))
        assertTrue(dueMsg.spokenTe.contains("ఉదయం 7 గంటల 30 నిమిషాలకు"))
        assertTrue(dueMsg.spokenTe.contains("వేసుకోవాలి"))

        val missedMsg = MedicineReminderUtils.buildReminderAnnouncement("రాజు", med, isMissedFollowUp = true)
        assertTrue(missedMsg.isMissed)
        assertTrue(missedMsg.bodyTe.contains("ఇంకా వేసుకోలేదు"))
    }

    @Test
    fun detectsDueMissedAndSnoozedMedicines() {
        val med = MedicineEntity(id = 10L, name = "Telmisartan", timeLabel = "ఉదయం 7:30 AM")
        val nowMissed = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        val missed = MedicineReminderUtils.findDueOrMissedMedicine(
            medicines = listOf(med),
            todayKey = "2026-12-20",
            snoozedUntilMap = emptyMap(),
            nowMillis = nowMissed
        )
        assertNotNull(missed)
        assertTrue(missed!!.isMissed)
        assertEquals(30, missed.minutesOverdue)

        // Snoozed -> suppressed
        val snoozed = MedicineReminderUtils.findDueOrMissedMedicine(
            medicines = listOf(med),
            todayKey = "2026-12-20",
            snoozedUntilMap = mapOf(10L to nowMissed + 60_000L),
            nowMillis = nowMissed
        )
        assertNull(snoozed)

        // Already taken today -> suppressed
        val taken = MedicineReminderUtils.findDueOrMissedMedicine(
            medicines = listOf(med.copy(lastTakenDate = "2026-12-20")),
            todayKey = "2026-12-20",
            snoozedUntilMap = emptyMap(),
            nowMillis = nowMissed
        )
        assertNull(taken)
    }

    @Test
    fun calculatesDistanceAndSortsNearbyMedicalStoresByLocation() {
        // Near Vijayawada center
        val vijayawadaStores = com.example.utils.LocationUtils.resolveClinicsForLocation(
            clinics = com.example.data.ClinicCatalog.DEMO_CLINICS,
            userLat = 16.5062,
            userLng = 80.6480,
            detectedAreaName = "Vijayawada",
            filterMode = com.example.data.ClinicFilterMode.PHARMACIES
        )
        assertTrue(vijayawadaStores.isNotEmpty())
        assertEquals("Vijayawada", vijayawadaStores.first().item.village)
        assertTrue(vijayawadaStores.first().isLiveDistance)
        assertTrue(vijayawadaStores.first().computedDistanceKm < 1.0)
        assertTrue(vijayawadaStores.all { it.item.type == com.example.data.ClinicType.PHARMACY })

        val msg = com.example.utils.LocationUtils.buildTeleOrderMessage(
            storeName = "Kanakadurga Pharmacy",
            patientName = "రాజు",
            areaName = "Vijayawada",
            medicinesSummary = "• Metformin 500mg"
        )
        assertTrue(msg.contains("రాజు"))
        assertTrue(msg.contains("Vijayawada"))
        assertTrue(msg.contains("Metformin"))
    }
}
