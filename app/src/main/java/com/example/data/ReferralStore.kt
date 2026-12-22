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
    val records: List<ReferralRecord>,
    val earnedCoins: Int = 0,
    val reservedUpgradeCoins: Int = 0
) {
    val availableCoins: Int
        get() = (earnedCoins - reservedUpgradeCoins).coerceAtLeast(0)

    val totalPoints: Int
        get() = availableCoins

    val availableValuePaise: Int
        get() = availableCoins * ReferralStore.COIN_PAISE_VALUE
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
        val earned = loadEarnedCoins(records)
        val reserved = prefs.getInt(KEY_RESERVED_UPGRADE_COINS, 0).coerceIn(0, earned)

        return ReferralState(
            myCode = code,
            appliedCode = applied,
            shareCount = shareCount,
            records = records,
            earnedCoins = earned,
            reservedUpgradeCoins = reserved
        )
    }

    private fun loadEarnedCoins(records: List<ReferralRecord>): Int {
        val stored = prefs.getInt(KEY_TOTAL_EARNED_COINS, -1)
        return if (stored >= 0) {
            stored
        } else {
            val migrated = records.filter { it.points > 0 }.sumOf { it.points }
            prefs.edit().putInt(KEY_TOTAL_EARNED_COINS, migrated).apply()
            migrated
        }
    }

    fun recordShare(channel: String, userName: String, userMobile: String): ReferralState {
        val current = loadState(userName, userMobile)
        val updatedCount = current.shareCount + 1
        val updatedEarned = current.earnedCoins + POINTS_PER_SHARE
        val newRecord = ReferralRecord(
            id = UUID.randomUUID().toString(),
            label = if (channel == "WhatsApp") "WhatsApp share bonus" else "Code share bonus",
            channel = channel,
            dateLabel = formatNow(),
            points = POINTS_PER_SHARE
        )
        val updatedRecords = (listOf(newRecord) + current.records).take(25)
        prefs.edit()
            .putInt(KEY_SHARE_COUNT, updatedCount)
            .putInt(KEY_TOTAL_EARNED_COINS, updatedEarned)
            .putString(KEY_RECORDS, serializeRecords(updatedRecords))
            .apply()

        return current.copy(
            shareCount = updatedCount,
            records = updatedRecords,
            earnedCoins = updatedEarned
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

        val updatedEarned = current.earnedCoins + POINTS_FOR_APPLY
        val newRecord = ReferralRecord(
            id = UUID.randomUUID().toString(),
            label = cleaned,
            channel = "Applied Code",
            dateLabel = formatNow(),
            points = POINTS_FOR_APPLY
        )
        val updatedRecords = (listOf(newRecord) + current.records).take(25)
        prefs.edit()
            .putString(KEY_APPLIED_CODE, cleaned)
            .putInt(KEY_TOTAL_EARNED_COINS, updatedEarned)
            .putString(KEY_RECORDS, serializeRecords(updatedRecords))
            .apply()

        return Result.success(
            current.copy(
                appliedCode = cleaned,
                records = updatedRecords,
                earnedCoins = updatedEarned
            )
        )
    }

    /**
     * Reserves coins for the selected Upgrade plan discount (1 coin = 50 paise / ₹0.50).
     * Automatically releases any previous reservation before applying the new count
     * so users never lose coins or double-spend when changing plans.
     */
    fun reserveCoinsForUpgrade(
        desiredCoins: Int,
        planPaise: Int,
        recordLabel: String,
        userName: String,
        userMobile: String
    ): ReferralState {
        val current = loadState(userName, userMobile)
        val maxForPlan = (planPaise.coerceAtLeast(0)) / COIN_PAISE_VALUE
        val clamped = desiredCoins.coerceIn(0, minOf(current.earnedCoins, maxForPlan))
        val updatedRecords = if (clamped > 0 && clamped != current.reservedUpgradeCoins) {
            val entry = ReferralRecord(
                id = UUID.randomUUID().toString(),
                label = recordLabel,
                channel = "Coin Discount",
                dateLabel = formatNow(),
                points = -clamped
            )
            (listOf(entry) + current.records).take(25)
        } else {
            current.records
        }

        prefs.edit()
            .putInt(KEY_RESERVED_UPGRADE_COINS, clamped)
            .putString(KEY_RECORDS, serializeRecords(updatedRecords))
            .apply()

        return current.copy(
            reservedUpgradeCoins = clamped,
            records = updatedRecords
        )
    }

    /**
     * Releases any coins currently reserved for an Upgrade plan preview back to available balance.
     */
    fun releaseUpgradeCoins(userName: String, userMobile: String): ReferralState {
        val current = loadState(userName, userMobile)
        prefs.edit()
            .putInt(KEY_RESERVED_UPGRADE_COINS, 0)
            .apply()
        return current.copy(reservedUpgradeCoins = 0)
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
        private const val KEY_TOTAL_EARNED_COINS = "referral_total_earned_coins"
        private const val KEY_RESERVED_UPGRADE_COINS = "referral_reserved_upgrade_coins"

        const val POINTS_PER_SHARE = 10
        const val POINTS_FOR_APPLY = 50
        const val COIN_PAISE_VALUE = 50 // 1 coin = ₹0.50 (50 paise)

        fun coinsToPaise(coins: Int): Int = coins.coerceAtLeast(0) * COIN_PAISE_VALUE

        fun formatRupeesFromPaise(paise: Int): String {
            val safe = paise.coerceAtLeast(0)
            val rupees = safe / 100
            val rem = safe % 100
            return if (rem == 0) "₹$rupees" else "₹$rupees.${rem.toString().padStart(2, '0')}"
        }
    }
}
