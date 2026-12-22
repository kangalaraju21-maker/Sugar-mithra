package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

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
                language = json.optString("language", "Telugu"),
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

/**
 * Offline-first local persistence for Sahayam user profile, family members,
 * and one-time starter data flag (Android SharedPreferences equivalent of localStorage).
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
        private const val KEY_FAMILY_MEMBERS = "sahayamFamilyMembers"
        private const val KEY_DUMMY_SEEDED = "sahayam_dummy_seeded_v1"
    }
}
