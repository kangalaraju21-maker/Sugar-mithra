package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

data class ReferralRecord(
    val id: String,
    val label: String,
    val channel: String,      // "WhatsApp", "Share", "Applied Code"
    val dateLabel: String,
    val points: Int
)

data class ReferralState(
    val myCode: String,
    val appliedCode: String?,
    val shareCount: Int,
    val records: List<ReferralRecord>
) {
    val totalPoints: Int
        get() = records.sumOf { it.points }
}

/**
 * Offline-first SharedPreferences store for Sahayam Referral codes, share counts,
 * redeemed friend codes, and local invite/share activity history.
 */
class ReferralStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun loadState(userName: String, userMobile: String): ReferralState {
        val code = prefs.getString(KEY_MY_CODE, null)
            ?.takeIf { it.isNotBlank() }
            ?: generateCode(userName, userMobile).also { generated ->
                prefs.edit().putString(KEY_MY_CODE, generated).apply()
            }

        val applied = prefs.getString(KEY_APPLIED_CODE, null)?.takeIf { it.isNotBlank() }
        val shareCount = prefs.getInt(KEY_SHARE_COUNT, 0)
        val records = loadRecords()

        return ReferralState(
            myCode = code,
            appliedCode = applied,
            shareCount = shareCount,
            records = records
        )
    }

    fun recordShare(channel: String, userName: String, userMobile: String): ReferralState {
        val current = loadState(userName, userMobile)
        val updatedCount = current.shareCount + 1
        val newRecord = ReferralRecord(
            id = UUID.randomUUID().toString(),
            label = if (channel == "WhatsApp") "WhatsApp లో షేర్ చేశారు" else "కోడ్ షేర్ చేశారు",
            channel = channel,
            dateLabel = formatNow(),
            points = POINTS_PER_SHARE
        )
        val updatedRecords = (listOf(newRecord) + current.records).take(25)
        prefs.edit()
            .putInt(KEY_SHARE_COUNT, updatedCount)
            .putString(KEY_RECORDS, serializeRecords(updatedRecords))
            .apply()

        return current.copy(
            shareCount = updatedCount,
            records = updatedRecords
        )
    }

    fun applyFriendCode(rawCode: String, userName: String, userMobile: String): Result<ReferralState> {
        val cleaned = rawCode.trim().uppercase(Locale.ENGLISH)
        val current = loadState(userName, userMobile)

        if (current.appliedCode != null) {
            return Result.failure(IllegalStateException("already_applied"))
        }
        if (cleaned.length < 4 || !cleaned.all { it.isLetterOrDigit() || it == '-' }) {
            return Result.failure(IllegalArgumentException("invalid_code"))
        }
        if (cleaned == current.myCode.uppercase(Locale.ENGLISH)) {
            return Result.failure(IllegalArgumentException("self_code"))
        }

        val newRecord = ReferralRecord(
            id = UUID.randomUUID().toString(),
            label = "స్నేహితుడి కోడ్: $cleaned",
            channel = "Applied Code",
            dateLabel = formatNow(),
            points = POINTS_FOR_APPLY
        )
        val updatedRecords = (listOf(newRecord) + current.records).take(25)
        prefs.edit()
            .putString(KEY_APPLIED_CODE, cleaned)
            .putString(KEY_RECORDS, serializeRecords(updatedRecords))
            .apply()

        return Result.success(
            current.copy(
                appliedCode = cleaned,
                records = updatedRecords
            )
        )
    }

    private fun loadRecords(): List<ReferralRecord> {
        val raw = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val label = o.optString("label")
                    if (label.isNotBlank()) {
                        add(
                            ReferralRecord(
                                id = id.ifBlank { "ref_$i" },
                                label = label,
                                channel = o.optString("channel", "Share"),
                                dateLabel = o.optString("dateLabel", ""),
                                points = o.optInt("points", 0)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeRecords(records: List<ReferralRecord>): String {
        val arr = JSONArray()
        records.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("label", r.label)
                    put("channel", r.channel)
                    put("dateLabel", r.dateLabel)
                    put("points", r.points)
                }
            )
        }
        return arr.toString()
    }

    private fun generateCode(userName: String, userMobile: String): String {
        val prefix = userName
            .uppercase(Locale.ENGLISH)
            .filter { it in 'A'..'Z' }
            .take(3)
            .ifBlank { "SAH" }
        val seed = abs("$userName:$userMobile:${System.currentTimeMillis()}".hashCode())
        val digits = (1000 + (seed % 9000)).toString()
        return "SAH-$prefix$digits"
    }

    private fun formatNow(): String =
        SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date())

    companion object {
        private const val PREFS_NAME = "sahayam_referral_prefs"
        private const val KEY_MY_CODE = "my_referral_code"
        private const val KEY_APPLIED_CODE = "applied_referral_code"
        private const val KEY_SHARE_COUNT = "referral_share_count"
        private const val KEY_RECORDS = "referral_records"

        const val POINTS_PER_SHARE = 10
        const val POINTS_FOR_APPLY = 50
    }
}
