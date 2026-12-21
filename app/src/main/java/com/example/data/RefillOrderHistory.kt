package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedRefillOrder(
    val storeName: String,
    val storePhone: String,
    val village: String,
    val medicinesSummary: String,
    val timestamp: Long
)

/** Stores recent medicine tele-orders locally for 1-tap Repeat Order. */
object RefillOrderHistory {
    private const val PREFS_NAME = "sahayam_refill_history"
    private const val KEY_ORDERS = "recent_orders"
    private const val MAX_ORDERS = 5

    fun recordOrder(
        context: Context,
        storeName: String,
        storePhone: String,
        village: String,
        medicinesSummary: String
    ) {
        val cleanPhone = storePhone.trim()
        if (cleanPhone.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = getRecentOrders(context).toMutableList()
        existing.removeAll {
            it.storeName.equals(storeName, ignoreCase = true) &&
                it.storePhone == cleanPhone
        }
        existing.add(
            0,
            SavedRefillOrder(
                storeName = storeName.trim(),
                storePhone = cleanPhone,
                village = village.trim(),
                medicinesSummary = medicinesSummary.trim(),
                timestamp = System.currentTimeMillis()
            )
        )
        val trimmed = existing.take(MAX_ORDERS)
        val arr = JSONArray().apply {
            trimmed.forEach { o ->
                put(
                    JSONObject().apply {
                        put("storeName", o.storeName)
                        put("storePhone", o.storePhone)
                        put("village", o.village)
                        put("medicinesSummary", o.medicinesSummary)
                        put("timestamp", o.timestamp)
                    }
                )
            }
        }
        prefs.edit().putString(KEY_ORDERS, arr.toString()).apply()
    }

    fun getLastOrder(context: Context): SavedRefillOrder? =
        getRecentOrders(context).firstOrNull()

    fun getRecentOrders(context: Context): List<SavedRefillOrder> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ORDERS, null)
            ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        SavedRefillOrder(
                            storeName = obj.optString("storeName", ""),
                            storePhone = obj.optString("storePhone", ""),
                            village = obj.optString("village", ""),
                            medicinesSummary = obj.optString("medicinesSummary", ""),
                            timestamp = obj.optLong("timestamp", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
