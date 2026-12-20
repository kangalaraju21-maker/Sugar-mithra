package com.example.utils

import com.example.data.TestReminderEntity
import com.example.data.TestType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateCalcUtils {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun formatDateOnly(millis: Long?): String {
        if (millis == null) return "నమోదు కాలేదు / Not set"
        return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(millis))
    }

    fun calculateNextTestDate(lastDateMillis: Long?, intervalMonths: Int): Long? {
        if (lastDateMillis == null) return null
        val cal = Calendar.getInstance().apply {
            timeInMillis = lastDateMillis
            add(Calendar.MONTH, intervalMonths)
        }
        return cal.timeInMillis
    }

    fun daysUntil(targetMillis: Long): Long {
        val now = System.currentTimeMillis()
        return (targetMillis - now) / DAY_MS
    }

    fun isDueWithin7Days(reminder: TestReminderEntity): Boolean {
        if (!reminder.reminderEnabled) return false
        val type = TestType.fromCode(reminder.testType)
        val nextMillis = calculateNextTestDate(reminder.lastTestDateMillis, type.intervalMonths)
            ?: return false
        return daysUntil(nextMillis) <= 7L
    }

    fun calculateBmi(weightKg: Double?, heightCmRaw: String): Double? {
        if (weightKg == null || weightKg <= 0.0) return null
        val heightCm = heightCmRaw.trim().toDoubleOrNull() ?: return null
        if (heightCm < 80.0 || heightCm > 250.0) return null
        val heightM = heightCm / 100.0
        return weightKg / (heightM * heightM)
    }

    fun shareOnWhatsApp(context: android.content.Context, message: String) {
        val encoded = android.net.Uri.encode(message)
        val waIntent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse("https://wa.me/?text=$encoded")
        )
        runCatching {
            context.startActivity(waIntent)
        }.onFailure {
            val fallback = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, message)
            }
            runCatching {
                context.startActivity(
                    android.content.Intent.createChooser(fallback, "షేర్ చేయండి / Share")
                )
            }
        }
    }
}
