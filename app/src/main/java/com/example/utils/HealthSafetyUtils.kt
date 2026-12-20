package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.BpLogEntity
import com.example.data.SugarLogEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HealthSafetyUtils {
    const val SUGAR_LOW_DANGER = 70
    const val SUGAR_HIGH_DANGER = 300
    const val SUGAR_ELEVATED_NOTE = 180

    const val BP_SYSTOLIC_DANGER = 180
    const val BP_DIASTOLIC_DANGER = 110

    fun isSugarDanger(value: Int): Boolean =
        value < SUGAR_LOW_DANGER || value > SUGAR_HIGH_DANGER

    fun isBpDanger(systolic: Int, diastolic: Int): Boolean =
        systolic > BP_SYSTOLIC_DANGER || diastolic > BP_DIASTOLIC_DANGER

    fun sugarBadge(value: Int): ReadingBadge = when {
        value > SUGAR_HIGH_DANGER -> ReadingBadge("చాలా ఎక్కువ / Very High", BadgeLevel.DANGER)
        value < SUGAR_LOW_DANGER -> ReadingBadge("చాలా తక్కువ / Very Low", BadgeLevel.DANGER)
        value > SUGAR_ELEVATED_NOTE -> ReadingBadge("ఎక్కువ / Elevated", BadgeLevel.CAUTION)
        else -> ReadingBadge("నమోదు అయింది / Logged", BadgeLevel.OK)
    }

    fun bpBadge(systolic: Int, diastolic: Int): ReadingBadge = when {
        isBpDanger(systolic, diastolic) -> ReadingBadge("చాలా ఎక్కువ / Very High", BadgeLevel.DANGER)
        systolic >= 140 || diastolic >= 90 -> ReadingBadge("ఎక్కువ / Elevated", BadgeLevel.CAUTION)
        else -> ReadingBadge("నమోదు అయింది / Logged", BadgeLevel.OK)
    }

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun formatDateTime(timestamp: Long): String =
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(timestamp))

    fun formatShortDate(timestamp: Long): String =
        SimpleDateFormat("dd MMM", Locale.US).format(Date(timestamp))

    fun filterSugarByDays(logs: List<SugarLogEntity>, days: Int): List<SugarLogEntity> {
        val cutoff = System.currentTimeMillis() - days.toLong() * 24L * 60L * 60L * 1000L
        return logs.filter { it.timestamp >= cutoff }.sortedBy { it.timestamp }
    }

    fun filterBpByDays(logs: List<BpLogEntity>, days: Int): List<BpLogEntity> {
        val cutoff = System.currentTimeMillis() - days.toLong() * 24L * 60L * 60L * 1000L
        return logs.filter { it.timestamp >= cutoff }.sortedBy { it.timestamp }
    }

    fun dialPhone(context: Context, rawPhone: String) {
        val sanitized = rawPhone.filter { it.isDigit() || it == '+' }.ifBlank { "108" }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "ఫోన్ యాప్ తెరవలేకపోయాము / Could not open dialer", Toast.LENGTH_LONG).show()
        }
    }

    fun sendSms(context: Context, rawPhone: String, message: String) {
        val sanitized = rawPhone.filter { it.isDigit() || it == '+' }
        val uri = Uri.parse("smsto:${Uri.encode(sanitized)}")
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            putExtra("sms_body", message)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "SMS యాప్ తెరవలేకపోయాము / Could not open SMS app", Toast.LENGTH_LONG).show()
        }
    }
}

enum class BadgeLevel { OK, CAUTION, DANGER }

data class ReadingBadge(
    val text: String,
    val level: BadgeLevel
)
