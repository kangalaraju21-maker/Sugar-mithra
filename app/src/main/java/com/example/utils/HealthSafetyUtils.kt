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

    fun sendWhatsAppAlert(context: Context, rawPhone: String, message: String) {
        val digits = rawPhone.filter { it.isDigit() }
        val waNumber = when {
            digits.length == 12 && digits.startsWith("91") -> digits
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.substring(1)}"
            else -> digits
        }
        val encoded = Uri.encode(message)
        val waUri = if (waNumber.isNotBlank()) {
            Uri.parse("https://wa.me/$waNumber?text=$encoded")
        } else {
            Uri.parse("https://wa.me/?text=$encoded")
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
        }.onFailure {
            runCatching {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                context.startActivity(Intent.createChooser(share, "Share Alert"))
            }.onFailure {
                Toast.makeText(context, "WhatsApp తెరవలేకపోయాము / Could not open WhatsApp", Toast.LENGTH_LONG).show()
            }
        }
    }
}

enum class BadgeLevel { OK, CAUTION, DANGER }

data class ReadingBadge(
    val text: String,
    val level: BadgeLevel
)

data class ReadingAnnouncement(
    val textTe: String,
    val textEn: String,
    val level: BadgeLevel
)

fun HealthSafetyUtils.sugarVoiceAnnouncement(userName: String, value: Int): ReadingAnnouncement {
    val cleanName = userName.trim()
    val greetTe = if (cleanName.isNotEmpty()) "$cleanName గారు, " else ""
    val greetEn = if (cleanName.isNotEmpty()) "$cleanName, " else ""
    return when {
        value > HealthSafetyUtils.SUGAR_HIGH_DANGER -> ReadingAnnouncement(
            textTe = "ప్రమాదం! ${greetTe}మీకు ఈరోజు షుగర్ చాలా ఎక్కువగా ($value) ఉంది. దయచేసి వెంటనే డాక్టర్‌ని లేదా ఆసుపత్రిని సంప్రదించండి.",
            textEn = "Warning! ${greetEn}your sugar is very high today ($value). Please contact a doctor or hospital immediately.",
            level = BadgeLevel.DANGER
        )
        value < HealthSafetyUtils.SUGAR_LOW_DANGER -> ReadingAnnouncement(
            textTe = "ప్రమాదం! ${greetTe}మీకు ఈరోజు షుగర్ చాలా తక్కువగా ($value) ఉంది. వెంటనే డాక్టర్‌ని లేదా ఆసుపత్రిని సంప్రదించండి.",
            textEn = "Warning! ${greetEn}your sugar is very low today ($value). Please contact a doctor or hospital immediately.",
            level = BadgeLevel.DANGER
        )
        value > HealthSafetyUtils.SUGAR_ELEVATED_NOTE -> ReadingAnnouncement(
            textTe = "${greetTe}మీకు ఈరోజు షుగర్ ఎక్కువగా ($value) ఉంది. దయచేసి ఆహారం, నడకతో కంట్రోల్ చేసుకోండి. అవసరం అయితే డాక్టర్‌ని కలవండి.",
            textEn = "${greetEn}your sugar is high today ($value). Please keep it under control with diet and walking. Consult your doctor if needed.",
            level = BadgeLevel.CAUTION
        )
        else -> ReadingAnnouncement(
            textTe = "చాలా మంచిది! ${greetTe}మీకు ఈరోజు షుగర్ సాధారణంగా ($value) ఉంది. ఇలాగే జాగ్రత్తగా కొనసాగండి.",
            textEn = "Great! ${greetEn}your sugar is normal today ($value). Keep taking good care.",
            level = BadgeLevel.OK
        )
    }
}

fun HealthSafetyUtils.bpVoiceAnnouncement(userName: String, systolic: Int, diastolic: Int): ReadingAnnouncement {
    val cleanName = userName.trim()
    val greetTe = if (cleanName.isNotEmpty()) "$cleanName గారు, " else ""
    val greetEn = if (cleanName.isNotEmpty()) "$cleanName, " else ""
    return when {
        isBpDanger(systolic, diastolic) -> ReadingAnnouncement(
            textTe = "ప్రమాదం! ${greetTe}మీకు ఈరోజు బీపీ చాలా ఎక్కువగా ($systolic బై $diastolic) ఉంది. దయచేసి వెంటనే డాక్టర్‌ని లేదా ఆసుపత్రిని సంప్రదించండి.",
            textEn = "Warning! ${greetEn}your blood pressure is very high today ($systolic over $diastolic). Please contact a doctor or hospital immediately.",
            level = BadgeLevel.DANGER
        )
        systolic < 90 || diastolic < 60 -> ReadingAnnouncement(
            textTe = "జాగ్రత్త! ${greetTe}మీకు ఈరోజు బీపీ తక్కువగా ($systolic బై $diastolic) ఉంది. విశ్రాంతి తీసుకోండి, తల తిరిగితే డాక్టర్‌ని కలవండి.",
            textEn = "Caution! ${greetEn}your blood pressure is low today ($systolic over $diastolic). Please rest and see a doctor if you feel dizzy.",
            level = BadgeLevel.CAUTION
        )
        systolic >= 140 || diastolic >= 90 -> ReadingAnnouncement(
            textTe = "${greetTe}మీకు ఈరోజు బీపీ ఎక్కువగా ($systolic బై $diastolic) ఉంది. దయచేసి ఉప్పు తగ్గించి, కంట్రోల్ చేసుకోండి. అవసరం అయితే డాక్టర్‌ని కలవండి.",
            textEn = "${greetEn}your blood pressure is high today ($systolic over $diastolic). Please reduce salt and keep it under control. Consult your doctor if needed.",
            level = BadgeLevel.CAUTION
        )
        else -> ReadingAnnouncement(
            textTe = "చాలా మంచిది! ${greetTe}మీకు ఈరోజు బీపీ సాధారణంగా ($systolic బై $diastolic) ఉంది. ఇలాగే ఆరోగ్యంగా ఉండండి.",
            textEn = "Great! ${greetEn}your blood pressure is normal today ($systolic over $diastolic). Stay healthy.",
            level = BadgeLevel.OK
        )
    }
}
