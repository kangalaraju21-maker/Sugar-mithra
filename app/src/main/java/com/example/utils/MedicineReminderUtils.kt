package com.example.utils

import com.example.data.MedicineEntity
import java.util.Calendar
import java.util.Locale

data class MedicineReminderMessage(
    val titleTe: String,
    val titleEn: String,
    val bodyTe: String,
    val bodyEn: String,
    val spokenTe: String,
    val spokenEn: String,
    val displayTimeTe: String,
    val isMissed: Boolean
)

data class DueMedicineReminder(
    val medicine: MedicineEntity,
    val scheduledHour24: Int,
    val scheduledMinute: Int,
    val minutesOverdue: Int,
    val isMissed: Boolean
)

object MedicineReminderUtils {

    const val MISSED_THRESHOLD_MINUTES = 15

    /**
     * Parses saved time labels such as:
     * "ఉదయం 7:30 AM", "ఉదయం 8:00 AM", "మధ్యాహ్నం 1:00 PM", "రాత్రి 8:30 PM",
     * "08:00 AM", "19:30", or Telugu-only slot labels.
     */
    fun parseTimeLabelToHourMinute(rawLabel: String): Pair<Int, Int>? {
        val text = rawLabel.trim()
        if (text.isEmpty()) return null

        val lower = text.lowercase(Locale.US)
        val hasPm = lower.contains("pm") || lower.contains("రాత్రి") || lower.contains("సాయంత్రం") || lower.contains("మధ్యాహ్నం")
        val hasAm = lower.contains("am") || lower.contains("ఉదయం")

        // Normalize Telugu digits if present
        val normalized = text.map { ch ->
            when (ch) {
                '౦' -> '0'
                '౧' -> '1'
                '౨' -> '2'
                '౩' -> '3'
                '౪' -> '4'
                '౫' -> '5'
                '౬' -> '6'
                '౭' -> '7'
                '౮' -> '8'
                '౯' -> '9'
                else -> ch
            }
        }.joinToString("")

        val regex = Regex("""(\d{1,2})\s*[:.]\s*(\d{1,2})""")
        val match = regex.find(normalized)
        if (match != null) {
            var hour = match.groupValues[1].toIntOrNull() ?: return null
            val minute = match.groupValues[2].toIntOrNull() ?: return null
            if (minute !in 0..59 || hour !in 0..23) return null

            val explicitAm = lower.contains("am")
            val explicitPm = lower.contains("pm")

            hour = when {
                explicitPm && hour < 12 -> hour + 12
                explicitAm && hour == 12 -> 0
                !explicitAm && !explicitPm && hour in 1..11 && hasPm -> {
                    // e.g. "మధ్యాహ్నం 1:00" or "రాత్రి 8:30"
                    hour + 12
                }
                !explicitAm && !explicitPm && hour == 12 && hasAm && !hasPm -> 0
                else -> hour
            }
            return hour.coerceIn(0, 23) to minute
        }

        // Telugu period fallback if no digits found
        return when {
            lower.contains("ఉదయం") || lower.contains("morning") -> 8 to 0
            lower.contains("మధ్యాహ్నం") || lower.contains("afternoon") -> 13 to 0
            lower.contains("సాయంత్రం") || lower.contains("evening") -> 18 to 0
            lower.contains("రాత్రి") || lower.contains("night") || lower.contains("bedtime") -> 20 to 0
            else -> null
        }
    }

    fun periodLabelTe(hour24: Int): String = when {
        hour24 < 12 -> "ఉదయం"
        hour24 < 16 -> "మధ్యాహ్నం"
        hour24 < 19 -> "సాయంత్రం"
        else -> "రాత్రి"
    }

    fun hour12(hour24: Int): Int = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }

    /** Short visual time in Telugu, e.g., "ఉదయం 7:30". */
    fun formatDisplayTimeTe(hour24: Int, minute: Int): String {
        val period = periodLabelTe(hour24)
        val h = hour12(hour24)
        return String.format(Locale.US, "%s %d:%02d", period, h, minute)
    }

    /** Natural spoken Telugu time phrase, e.g., "ఉదయం 7 గంటల 30 నిమిషాలకు". */
    fun formatSpokenTimeTe(hour24: Int, minute: Int): String {
        val period = periodLabelTe(hour24)
        val h = hour12(hour24)
        return if (minute == 0) {
            "$period $h గంటలకు"
        } else {
            val hourWord = if (h == 1) "1 గంట" else "$h గంటల"
            "$period $hourWord $minute నిమిషాలకు"
        }
    }

    fun formatDisplayTimeEn(hour24: Int, minute: Int): String {
        val h = hour12(hour24)
        val suffix = if (hour24 >= 12) "PM" else "AM"
        return String.format(Locale.US, "%d:%02d %s", h, minute, suffix)
    }

    /** Keeps spoken medicine name crisp (Telugu half before '/' when available). */
    fun spokenMedicineNameTe(rawName: String): String {
        val cleaned = rawName.trim()
        if (cleaned.contains("/")) {
            val first = cleaned.substringBefore("/").trim()
            if (first.isNotEmpty()) return first
        }
        return cleaned
    }

    fun buildReminderAnnouncement(
        userName: String,
        medicine: MedicineEntity,
        isMissedFollowUp: Boolean
    ): MedicineReminderMessage {
        val cleanName = userName.trim()
        val greetTe = if (cleanName.isNotEmpty()) "$cleanName గారు, " else ""
        val greetEn = if (cleanName.isNotEmpty()) "$cleanName, " else ""

        val parsed = parseTimeLabelToHourMinute(medicine.timeLabel) ?: (8 to 0)
        val displayTimeTe = formatDisplayTimeTe(parsed.first, parsed.second)
        val spokenTimeTe = formatSpokenTimeTe(parsed.first, parsed.second)
        val displayTimeEn = formatDisplayTimeEn(parsed.first, parsed.second)

        val isInsulin = medicine.category.equals("INSULIN", ignoreCase = true)
        val itemTe = if (isInsulin) "ఇన్సులిన్" else "టాబ్లెట్"
        val actionTe = if (isInsulin) "తీసుకోవాలి" else "వేసుకోవాలి"
        val missedActionTe = if (isInsulin) "ఇంకా తీసుకోలేదు. దయచేసి ఇప్పుడే తీసుకోండి!" else "ఇంకా వేసుకోలేదు. దయచేసి ఇప్పుడే వేసుకోండి!"
        val itemEn = if (isInsulin) "insulin" else "tablet"

        val medTe = spokenMedicineNameTe(medicine.name)
        val medEn = if (medicine.name.contains("/")) {
            medicine.name.substringAfter("/").trim().ifBlank { medicine.name.trim() }
        } else {
            medicine.name.trim()
        }

        return if (isMissedFollowUp) {
            MedicineReminderMessage(
                titleTe = "⚠️ మందు ఇంకా వేసుకోలేదు!",
                titleEn = "Missed Tablet Reminder",
                bodyTe = "${greetTe}మీరు $displayTimeTe కు వేసుకోవాల్సిన $medTe $itemTe $missedActionTe",
                bodyEn = "${greetEn}you have not taken your $displayTimeEn $medEn $itemEn yet. Please take it now.",
                spokenTe = "${greetTe}మీరు $spokenTimeTe వేసుకోవాల్సిన $medTe $itemTe $missedActionTe",
                spokenEn = "${greetEn}you missed your $displayTimeEn $medEn $itemEn. Please take it now.",
                displayTimeTe = displayTimeTe,
                isMissed = true
            )
        } else {
            val dueTimePhraseTe = if (parsed.second == 0) "$displayTimeTe కు" else "$displayTimeTe నిమిషాలకు"
            MedicineReminderMessage(
                titleTe = "🔔 మందు వేసుకునే సమయం",
                titleEn = "Tablet Time Reminder",
                bodyTe = "${greetTe}మీరు $dueTimePhraseTe $medTe $itemTe $actionTe.",
                bodyEn = "${greetEn}it is time to take your $medEn $itemEn at $displayTimeEn.",
                spokenTe = "${greetTe}మీరు $spokenTimeTe $medTe $itemTe $actionTe.",
                spokenEn = "${greetEn}it is time to take your $medEn $itemEn at $displayTimeEn.",
                displayTimeTe = displayTimeTe,
                isMissed = false
            )
        }
    }

    /**
     * Finds the most urgent medicine whose scheduled time today has arrived (or already passed)
     * and which has NOT been marked taken today and is NOT currently snoozed.
     */
    fun findDueOrMissedMedicine(
        medicines: List<MedicineEntity>,
        todayKey: String,
        snoozedUntilMap: Map<Long, Long>,
        nowMillis: Long = System.currentTimeMillis()
    ): DueMedicineReminder? {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowTotalMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val candidates = medicines.mapNotNull { med ->
            if (med.lastTakenDate == todayKey) return@mapNotNull null
            val snoozedUntil = snoozedUntilMap[med.id] ?: 0L
            if (snoozedUntil > nowMillis) return@mapNotNull null

            val parsed = parseTimeLabelToHourMinute(med.timeLabel) ?: return@mapNotNull null
            val scheduledTotalMinutes = parsed.first * 60 + parsed.second
            val diff = nowTotalMinutes - scheduledTotalMinutes
            if (diff < 0) return@mapNotNull null

            DueMedicineReminder(
                medicine = med,
                scheduledHour24 = parsed.first,
                scheduledMinute = parsed.second,
                minutesOverdue = diff,
                isMissed = diff >= MISSED_THRESHOLD_MINUTES
            )
        }

        // Prioritize the medicine closest to missed/most recently due
        return candidates.minByOrNull { it.minutesOverdue }
    }

    /** Computes the next wall-clock millis for a daily reminder at [timeLabel]. */
    fun nextTriggerMillis(timeLabel: String, nowMillis: Long = System.currentTimeMillis()): Long? {
        val (hour, minute) = parseTimeLabelToHourMinute(timeLabel) ?: return null
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }

    /** Helper to check if a specific medicine's time today has already passed and it is untaken. */
    fun isMedicineMissedToday(
        medicine: MedicineEntity,
        todayKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (medicine.lastTakenDate == todayKey) return false
        val (hour, minute) = parseTimeLabelToHourMinute(medicine.timeLabel) ?: return false
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowTotalMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val schedTotalMinutes = hour * 60 + minute
        return (nowTotalMinutes - schedTotalMinutes) >= MISSED_THRESHOLD_MINUTES
    }

    fun formatOverdueLabelTe(minutesOverdue: Int): String = when {
        minutesOverdue < 1 -> "ఇప్పుడే సమయం అయింది"
        minutesOverdue < 60 -> "$minutesOverdue నిమిషాలు ఆలస్యం అయింది"
        else -> {
            val hrs = minutesOverdue / 60
            val mins = minutesOverdue % 60
            if (mins == 0) "$hrs గంటలు ఆలస్యం అయింది" else "$hrs గంటల $mins నిమిషాలు ఆలస్యం అయింది"
        }
    }
}
