package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Offline default storage equivalent to localStorage keys "clinics" and "pharmacies".
 * Seeds Bhadradri Kothagudem hospitals and medical stores once on first access and
 * lets users save their own entries offline as well.
 */
object OfflineDirectoryStorage {
    private const val PREFS_NAME = "sahayam_offline_directory"
    private const val KEY_CLINICS = "clinics"
    private const val KEY_PHARMACIES = "pharmacies"

    fun ensureDefaultsSeeded(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        var changed = false
        if (!prefs.contains(KEY_CLINICS)) {
            editor.putString(KEY_CLINICS, encodeList(ClinicCatalog.BHADRADRI_HOSPITALS).toString())
            changed = true
        }
        if (!prefs.contains(KEY_PHARMACIES)) {
            editor.putString(KEY_PHARMACIES, encodeList(ClinicCatalog.BHADRADRI_PHARMACIES).toString())
            changed = true
        }
        if (changed) editor.apply()
    }

    fun loadOfflineDirectory(context: Context): List<ClinicItem> {
        ensureDefaultsSeeded(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val clinics = decodeList(prefs.getString(KEY_CLINICS, null), ClinicType.PRIVATE)
        val pharmacies = decodeList(prefs.getString(KEY_PHARMACIES, null), ClinicType.PHARMACY)
        return clinics + pharmacies
    }

    fun appendUserEntry(context: Context, item: ClinicItem) {
        ensureDefaultsSeeded(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (item.type == ClinicType.PHARMACY) KEY_PHARMACIES else KEY_CLINICS
        val existing = decodeList(prefs.getString(key, null), item.type).toMutableList()
        existing.add(0, item)
        prefs.edit().putString(key, encodeList(existing).toString()).apply()
    }

    /** Updates phone number on an existing offline entry (matched by id or name+village+address). */
    fun updateEntryPhone(context: Context, target: ClinicItem, newPhone: String): Boolean {
        ensureDefaultsSeeded(context)
        val cleanPhone = newPhone.trim()
        if (cleanPhone.length < 6) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (target.type == ClinicType.PHARMACY) KEY_PHARMACIES else KEY_CLINICS
        val existing = decodeList(prefs.getString(key, null), target.type).toMutableList()
        val idx = existing.indexOfFirst {
            it.id == target.id ||
                (it.name.equals(target.name, ignoreCase = true) &&
                    it.village.equals(target.village, ignoreCase = true) &&
                    it.address.equals(target.address, ignoreCase = true))
        }
        val updatedItem = target.copy(
            phone = cleanPhone,
            supportsTeleOrder = target.supportsTeleOrder || target.type == ClinicType.PHARMACY
        )
        if (idx >= 0) {
            existing[idx] = updatedItem
        } else {
            existing.add(0, updatedItem)
        }
        prefs.edit().putString(key, encodeList(existing).toString()).apply()
        return true
    }

    private fun encodeList(items: List<ClinicItem>): JSONArray {
        return JSONArray().apply {
            items.forEach { item ->
                put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("name", item.name)
                        put("type", item.type.code)
                        put("village", item.village)
                        put("distanceKm", item.distanceKm)
                        put("phone", item.phone)
                        put("open24Hours", item.open24Hours)
                        put("address", item.address)
                        put("isCustom", item.isCustom)
                        if (item.latitude != null) put("latitude", item.latitude)
                        if (item.longitude != null) put("longitude", item.longitude)
                        put("supportsTeleOrder", item.supportsTeleOrder)
                        put("openTimeText", item.openTimeText)
                    }
                )
            }
        }
    }

    private fun decodeList(raw: String?, fallbackType: ClinicType): List<ClinicItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val typeCode = obj.optString("type", fallbackType.code)
                    val type = ClinicType.fromCode(typeCode)
                    add(
                        ClinicItem(
                            id = obj.optString("id", "offline_$i"),
                            name = obj.optString("name", ""),
                            type = type,
                            village = obj.optString("village", ""),
                            distanceKm = obj.optDouble("distanceKm", 1.0),
                            phone = obj.optString("phone", ""),
                            open24Hours = obj.optBoolean("open24Hours", false),
                            address = obj.optString("address", ""),
                            isCustom = obj.optBoolean("isCustom", false),
                            latitude = if (obj.has("latitude")) obj.optDouble("latitude") else null,
                            longitude = if (obj.has("longitude")) obj.optDouble("longitude") else null,
                            supportsTeleOrder = obj.optBoolean("supportsTeleOrder", type == ClinicType.PHARMACY),
                            openTimeText = obj.optString("openTimeText", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
