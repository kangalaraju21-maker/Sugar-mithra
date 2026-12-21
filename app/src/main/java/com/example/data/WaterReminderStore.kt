package com.example.data

import android.content.Context
import com.example.utils.HealthSafetyUtils

/** Tracks daily water intake locally (auto-resets each day) for elder hydration reminders. */
object WaterReminderStore {
    private const val PREFS_NAME = "sahayam_water_tracker"
    private const val KEY_DATE = "water_date"
    private const val KEY_GLASSES = "water_glasses"
    const val DAILY_GOAL = 8

    fun getTodayGlasses(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = HealthSafetyUtils.todayDateKey()
        return if (prefs.getString(KEY_DATE, "") == today) {
            prefs.getInt(KEY_GLASSES, 0).coerceIn(0, 20)
        } else {
            0
        }
    }

    fun setTodayGlasses(context: Context, glasses: Int): Int {
        val clamped = glasses.coerceIn(0, 20)
        val today = HealthSafetyUtils.todayDateKey()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DATE, today)
            .putInt(KEY_GLASSES, clamped)
            .apply()
        return clamped
    }
}
