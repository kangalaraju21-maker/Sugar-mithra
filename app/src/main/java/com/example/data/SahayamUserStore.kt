package com.example.data

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

data class SahayamFamilyMember(
    val id: String,
    val name: String,
    val relation: String,
    val phone: String
)

data class SahayamUserProfile(
    val name: String,
    val age: String,
    val role: String,        // "Patient", "Family Member", "ASHA Worker"
    val language: String,    // "Telugu", "English", "Hindi", "Tamil", "Kannada"
    val healthIssue: String, // "Sugar", "BP", "Sugar + BP", "None"
    val countryCode: String, // e.g. "+91"
    val countryName: String, // e.g. "India"
    val mobile: String,      // local digits e.g. "9876543210"
    val fullNumber: String,  // e.g. "+919876543210"
    val bloodGroup: String = "O+",
    val weightKg: String = "68",
    val heightCm: String = "165",
    val loginTime: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("name", name)
        put("age", age)
        put("role", role)
        put("language", language)
        put("healthIssue", healthIssue)
        put("countryCode", countryCode)
        put("countryName", countryName)
        put("mobile", mobile)
        put("fullNumber", fullNumber)
        put("bloodGroup", bloodGroup)
        put("weightKg", weightKg)
        put("heightCm", heightCm)
        put("loginTime", loginTime)
    }

    companion object {
        fun fromJson(json: JSONObject): SahayamUserProfile? {
            val fullNumber = json.optString("fullNumber").trim()
            val name = json.optString("name").trim()
            if (fullNumber.isEmpty() || name.isEmpty()) return null
            return SahayamUserProfile(
                name = name,
                age = json.optString("age"),
                role = json.optString("role", "Patient"),
                language = json.optString("language", "English"),
                healthIssue = json.optString("healthIssue", "Sugar + BP"),
                countryCode = json.optString("countryCode", "+91"),
                countryName = json.optString("countryName", "India"),
                mobile = json.optString("mobile"),
                fullNumber = fullNumber,
                bloodGroup = json.optString("bloodGroup", "O+"),
                weightKg = json.optString("weightKg", "68"),
                heightCm = json.optString("heightCm", "165"),
                loginTime = json.optLong("loginTime", System.currentTimeMillis())
            )
        }
    }
}

sealed class MpinVerifyResult {
    data class Success(val profile: SahayamUserProfile) : MpinVerifyResult()
    data class WrongPin(val remainingAttempts: Int) : MpinVerifyResult()
    data class LockedOut(val remainingSeconds: Int) : MpinVerifyResult()
    data object NotConfigured : MpinVerifyResult()
}

sealed class OtpVerifyResult {
    data object Success : OtpVerifyResult()
    data class WrongOtp(val remainingAttempts: Int) : OtpVerifyResult()
    data class LockedOut(val remainingSeconds: Int) : OtpVerifyResult()
}

/**
 * Offline-first local persistence for Sahayam user profile, family members,
 * salted SHA-256 MPIN authentication, and one-time starter data flag.
 */
class SahayamUserStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun loadCurrentUser(): SahayamUserProfile? {
        val raw = prefs.getString(KEY_SAHAYAM_USER, null) ?: return null
        return runCatching { SahayamUserProfile.fromJson(JSONObject(raw)) }.getOrNull()
    }

    fun findExistingUserByPhone(fullNumber: String): SahayamUserProfile? {
        val rawMap = prefs.getString(KEY_KNOWN_USERS, null) ?: return null
        return runCatching {
            val root = JSONObject(rawMap)
            val entry = root.optJSONObject(fullNumber) ?: return null
            SahayamUserProfile.fromJson(entry)
        }.getOrNull()
    }

    /**
     * Returns the most recently registered/logged-in user on this phone,
     * falling back to the first known user if KEY_LAST_USER_PHONE wasn't saved yet.
     */
    fun getLastRegisteredUser(): SahayamUserProfile? {
        val lastPhone = prefs.getString(KEY_LAST_USER_PHONE, null)
        if (!lastPhone.isNullOrBlank()) {
            findExistingUserByPhone(lastPhone)?.let { return it }
        }
        val rawMap = prefs.getString(KEY_KNOWN_USERS, null) ?: return null
        return runCatching {
            val root = JSONObject(rawMap)
            val keys = root.keys()
            var latest: SahayamUserProfile? = null
            while (keys.hasNext()) {
                val entry = root.optJSONObject(keys.next()) ?: continue
                val profile = SahayamUserProfile.fromJson(entry) ?: continue
                if (latest == null || profile.loginTime > latest.loginTime) {
                    latest = profile
                }
            }
            latest
        }.getOrNull()
    }

    fun saveUser(profile: SahayamUserProfile) {
        val profileJson = profile.toJson()
        val knownRoot = runCatching {
            JSONObject(prefs.getString(KEY_KNOWN_USERS, "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        knownRoot.put(profile.fullNumber, profileJson)

        prefs.edit()
            .putString(KEY_SAHAYAM_USER, profileJson.toString())
            .putString(KEY_KNOWN_USERS, knownRoot.toString())
            .putString(KEY_LAST_USER_PHONE, profile.fullNumber)
            .apply()
    }

    fun clearCurrentUser() {
        prefs.edit().remove(KEY_SAHAYAM_USER).apply()
    }

    // --- MPIN (Salted SHA-256 + Lockout) ---

    fun hasMpin(fullNumber: String): Boolean {
        if (fullNumber.isBlank()) return false
        val root = loadMpinRoot()
        val entry = root.optJSONObject(fullNumber) ?: return false
        return entry.optString("hash").isNotBlank() && entry.optString("salt").isNotBlank()
    }

    fun setMpin(fullNumber: String, pin: String): Boolean {
        val cleanPin = pin.trim()
        if (fullNumber.isBlank() || !PIN_REGEX.matches(cleanPin)) return false
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hashB64 = hashPin(saltB64, cleanPin)

        val root = loadMpinRoot()
        root.put(
            fullNumber,
            JSONObject().apply {
                put("salt", saltB64)
                put("hash", hashB64)
                put("updatedAt", System.currentTimeMillis())
            }
        )
        prefs.edit()
            .putString(KEY_MPIN_BY_PHONE, root.toString())
            .remove(KEY_MPIN_FAILS)
            .remove(KEY_MPIN_LOCK_UNTIL)
            .apply()
        return true
    }

    fun removeMpin(fullNumber: String) {
        if (fullNumber.isBlank()) return
        val root = loadMpinRoot()
        root.remove(fullNumber)
        prefs.edit()
            .putString(KEY_MPIN_BY_PHONE, root.toString())
            .remove(KEY_MPIN_FAILS)
            .remove(KEY_MPIN_LOCK_UNTIL)
            .apply()
    }

    fun mpinLockRemainingSeconds(): Int {
        val lockUntil = prefs.getLong(KEY_MPIN_LOCK_UNTIL, 0L)
        val diff = lockUntil - System.currentTimeMillis()
        return if (diff > 0L) ((diff + 999L) / 1000L).toInt() else 0
    }

    fun verifyMpin(fullNumber: String, pin: String): MpinVerifyResult {
        val lockedSecs = mpinLockRemainingSeconds()
        if (lockedSecs > 0) return MpinVerifyResult.LockedOut(lockedSecs)

        val profile = findExistingUserByPhone(fullNumber) ?: return MpinVerifyResult.NotConfigured
        val entry = loadMpinRoot().optJSONObject(fullNumber) ?: return MpinVerifyResult.NotConfigured
        val salt = entry.optString("salt")
        val expectedHash = entry.optString("hash")
        if (salt.isBlank() || expectedHash.isBlank()) return MpinVerifyResult.NotConfigured

        val cleanPin = pin.trim()
        if (!PIN_REGEX.matches(cleanPin)) {
            return registerFailedAttempt()
        }

        val actualHashBytes = Base64.decode(hashPin(salt, cleanPin), Base64.NO_WRAP)
        val expectedHashBytes = runCatching { Base64.decode(expectedHash, Base64.NO_WRAP) }.getOrNull()
            ?: return MpinVerifyResult.NotConfigured

        return if (MessageDigest.isEqual(actualHashBytes, expectedHashBytes)) {
            prefs.edit()
                .remove(KEY_MPIN_FAILS)
                .remove(KEY_MPIN_LOCK_UNTIL)
                .apply()
            MpinVerifyResult.Success(profile)
        } else {
            registerFailedAttempt()
        }
    }

    private fun registerFailedAttempt(): MpinVerifyResult {
        val attempts = prefs.getInt(KEY_MPIN_FAILS, 0) + 1
        return if (attempts >= MAX_MPIN_ATTEMPTS) {
            val lockUntil = System.currentTimeMillis() + MPIN_LOCKOUT_MS
            prefs.edit()
                .putInt(KEY_MPIN_FAILS, 0)
                .putLong(KEY_MPIN_LOCK_UNTIL, lockUntil)
                .apply()
            MpinVerifyResult.LockedOut((MPIN_LOCKOUT_MS / 1000L).toInt())
        } else {
            prefs.edit().putInt(KEY_MPIN_FAILS, attempts).apply()
            MpinVerifyResult.WrongPin(MAX_MPIN_ATTEMPTS - attempts)
        }
    }

    private fun loadMpinRoot(): JSONObject = runCatching {
        JSONObject(prefs.getString(KEY_MPIN_BY_PHONE, "{}") ?: "{}")
    }.getOrDefault(JSONObject())

    private fun hashPin(saltB64: String, pin: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val input = "$saltB64:$pin".toByteArray(Charsets.UTF_8)
        // Multiple rounds to slow offline brute-force against 4-digit PINs
        var digest = md.digest(input)
        repeat(2048) {
            md.reset()
            digest = md.digest(digest)
        }
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    // --- OTP Reset Verification (Rate-limited + Constant-Time) ---

    fun otpLockRemainingSeconds(): Int {
        val lockUntil = prefs.getLong(KEY_OTP_LOCK_UNTIL, 0L)
        val diff = lockUntil - System.currentTimeMillis()
        return if (diff > 0L) ((diff + 999L) / 1000L).toInt() else 0
    }

    /**
     * Verifies the 4-digit OTP for offline MPIN recovery with attempt lockout
     * and constant-time comparison.
     */
    fun verifyResetOtp(enteredOtp: String): OtpVerifyResult {
        val lockedSecs = otpLockRemainingSeconds()
        if (lockedSecs > 0) return OtpVerifyResult.LockedOut(lockedSecs)

        val cleanOtp = enteredOtp.trim()
        val expectedBytes = DEMO_OTP.toByteArray(Charsets.UTF_8)
        val actualBytes = cleanOtp.toByteArray(Charsets.UTF_8)

        return if (PIN_REGEX.matches(cleanOtp) && MessageDigest.isEqual(actualBytes, expectedBytes)) {
            prefs.edit()
                .remove(KEY_OTP_FAILS)
                .remove(KEY_OTP_LOCK_UNTIL)
                .apply()
            OtpVerifyResult.Success
        } else {
            val attempts = prefs.getInt(KEY_OTP_FAILS, 0) + 1
            if (attempts >= MAX_OTP_ATTEMPTS) {
                val lockUntil = System.currentTimeMillis() + OTP_LOCKOUT_MS
                prefs.edit()
                    .putInt(KEY_OTP_FAILS, 0)
                    .putLong(KEY_OTP_LOCK_UNTIL, lockUntil)
                    .apply()
                OtpVerifyResult.LockedOut((OTP_LOCKOUT_MS / 1000L).toInt())
            } else {
                prefs.edit().putInt(KEY_OTP_FAILS, attempts).apply()
                OtpVerifyResult.WrongOtp(MAX_OTP_ATTEMPTS - attempts)
            }
        }
    }

    fun loadFamilyMembers(): List<SahayamFamilyMember> {
        val raw = prefs.getString(KEY_FAMILY_MEMBERS, null) ?: return defaultFamilyMembers()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val name = o.optString("name").trim()
                    val phone = o.optString("phone").trim()
                    if (name.isNotEmpty()) {
                        add(
                            SahayamFamilyMember(
                                id = id.ifEmpty { "fam_$i" },
                                name = name,
                                relation = o.optString("relation", "Family"),
                                phone = phone
                            )
                        )
                    }
                }
            }
        }.getOrElse { defaultFamilyMembers() }
    }

    fun saveFamilyMembers(members: List<SahayamFamilyMember>) {
        val arr = JSONArray()
        members.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("relation", m.relation)
                    put("phone", m.phone)
                }
            )
        }
        prefs.edit().putString(KEY_FAMILY_MEMBERS, arr.toString()).apply()
    }

    fun isDummySeeded(): Boolean = prefs.getBoolean(KEY_DUMMY_SEEDED, false)

    fun markDummySeeded() {
        prefs.edit().putBoolean(KEY_DUMMY_SEEDED, true).apply()
    }

    private fun defaultFamilyMembers(): List<SahayamFamilyMember> = listOf(
        SahayamFamilyMember("fam_default_1", "Ramesh", "Son / కొడుకు", "9876543210")
    )

    companion object {
        private const val PREFS_NAME = "sahayam_local_prefs"
        private const val KEY_SAHAYAM_USER = "sahayamUser"
        private const val KEY_KNOWN_USERS = "sahayamUsersByPhone"
        private const val KEY_LAST_USER_PHONE = "sahayamLastUserPhone"
        private const val KEY_MPIN_BY_PHONE = "sahayamMpinByPhone"
        private const val KEY_MPIN_FAILS = "sahayamMpinFailedCount"
        private const val KEY_MPIN_LOCK_UNTIL = "sahayamMpinLockUntilMs"
        private const val KEY_OTP_FAILS = "sahayamOtpFailedCount"
        private const val KEY_OTP_LOCK_UNTIL = "sahayamOtpLockUntilMs"
        private const val KEY_FAMILY_MEMBERS = "sahayamFamilyMembers"
        private const val KEY_DUMMY_SEEDED = "sahayam_dummy_seeded_v1"
        private const val MAX_MPIN_ATTEMPTS = 5
        private const val MPIN_LOCKOUT_MS = 30_000L
        private const val MAX_OTP_ATTEMPTS = 5
        private const val OTP_LOCKOUT_MS = 30_000L
        const val DEMO_OTP = "1234"
        private val PIN_REGEX = Regex("^[0-9]{4}$")

        fun maskPhone(countryCode: String, mobile: String, fallback: String): String {
            return if (mobile.length >= 4) {
                "$countryCode ${"X".repeat(mobile.length - 4)}${mobile.takeLast(4)}"
            } else fallback
        }
    }
}
