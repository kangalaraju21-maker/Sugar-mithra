package com.example.data

import android.content.Context
import org.json.JSONObject

data class SahayamUserProfile(
    val name: String,
    val age: String,
    val role: String,        // "Patient", "Family Member", "ASHA Worker"
    val language: String,    // "Telugu", "English", "Hindi", etc.
    val healthIssue: String, // "Sugar", "BP", "Sugar + BP", "None"
    val countryCode: String, // e.g. "+91"
    val countryName: String, // e.g. "India"
    val mobile: String,      // local digits e.g. "9876543210"
    val fullNumber: String,  // e.g. "+919876543210"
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
                language = json.optString("language", "Telugu"),
                healthIssue = json.optString("healthIssue", "None"),
                countryCode = json.optString("countryCode", "+91"),
                countryName = json.optString("countryName", "India"),
                mobile = json.optString("mobile"),
                fullNumber = fullNumber,
                loginTime = json.optLong("loginTime", System.currentTimeMillis())
            )
        }
    }
}

/**
 * Offline-first local persistence for the Sahayam Mobile OTP Login Modal.
 * Saves the active user JSON under key `"sahayamUser"` in SharedPreferences
 * (Android equivalent of `localStorage['sahayamUser']`).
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

    fun saveUser(profile: SahayamUserProfile) {
        val profileJson = profile.toJson()
        val knownRoot = runCatching {
            JSONObject(prefs.getString(KEY_KNOWN_USERS, "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        knownRoot.put(profile.fullNumber, profileJson)

        prefs.edit()
            .putString(KEY_SAHAYAM_USER, profileJson.toString())
            .putString(KEY_KNOWN_USERS, knownRoot.toString())
            .apply()
    }

    fun clearCurrentUser() {
        prefs.edit().remove(KEY_SAHAYAM_USER).apply()
    }

    companion object {
        private const val PREFS_NAME = "sahayam_local_prefs"
        private const val KEY_SAHAYAM_USER = "sahayamUser"
        private const val KEY_KNOWN_USERS = "sahayamUsersByPhone"
    }
}
