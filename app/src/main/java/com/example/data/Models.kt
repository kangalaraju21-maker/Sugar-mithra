package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SugarMealType(val code: String, val labelTe: String, val labelEn: String) {
    FASTING("FASTING", "ఖాళీ కడుపుతో", "Fasting"),
    AFTER_FOOD("AFTER_FOOD", "భోజనం తర్వాత", "Post Meal"),
    RANDOM("RANDOM", "ఎప్పుడైనా", "Random"),
    NIGHT("NIGHT", "రాత్రి", "Night");

    companion object {
        fun fromCode(code: String): SugarMealType =
            entries.firstOrNull { it.code == code } ?: FASTING
    }
}

@Entity(tableName = "sugar_logs")
data class SugarLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val value: Int,
    val mealType: String, // "FASTING" or "AFTER_FOOD"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bp_logs")
data class BpLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systolic: Int,
    val diastolic: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_reminders")
data class TestReminderEntity(
    @PrimaryKey val testType: String, // "HBA1C", "CHOLESTEROL", "KIDNEY"
    val lastTestDateMillis: Long? = null,
    val lastValue: String = "",
    val reminderEnabled: Boolean = true
)

enum class TestType(
    val code: String,
    val titleTe: String,
    val titleEn: String,
    val intervalMonths: Int,
    val unitHint: String
) {
    HBA1C("HBA1C", "HbA1c టెస్ట్", "HbA1c (Every 3 months)", 3, "%"),
    CHOLESTEROL("CHOLESTEROL", "కొలెస్ట్రాల్", "Cholesterol (Every 6 months)", 6, "mg/dL"),
    KIDNEY("KIDNEY", "కిడ్నీ టెస్ట్", "Kidney Test — Creatinine, Urine (Every 6 months)", 6, "mg/dL"),
    EYE("EYE", "కంటి పరీక్ష", "Eye Test (Every 12 months)", 12, "Vision");

    companion object {
        fun fromCode(code: String): TestType =
            entries.firstOrNull { it.code == code } ?: HBA1C
    }
}

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val timeLabel: String, // e.g., "08:00 AM"
    val photoPath: String? = null,
    val lastTakenDate: String? = null, // "yyyy-MM-dd"
    val createdAt: Long = System.currentTimeMillis(),
    val category: String = "SUGAR", // "SUGAR", "BP", "INSULIN"
    val dose: String = "", // e.g., "500mg" or "12 Units"
    val whenToTake: String = "", // e.g., "ఉదయం తిన్న తర్వాత / After Breakfast"
    val brandHint: String = "", // e.g., "Glycomet, Glucophage"
    val tabletsLeft: Int = 30
)

@Entity(tableName = "walk_logs")
data class WalkLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val minutes: Int,
    val steps: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "asha_notes")
data class AshaNoteEntity(
    @PrimaryKey val patientId: String,
    val note: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "telemedicine_bookings")
data class TelemedicineBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val doctorName: String,
    val speciality: String,
    val dateLabel: String,
    val timeSlot: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_card")
data class EmergencyCardEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val bloodGroup: String = "",
    val hasSugar: Boolean = false,
    val hasBp: Boolean = false,
    val medicinesSummary: String = "",
    val allergies: String = "",
    val familyPhone: String = "",
    val emergencyNumber: String = "108", // 108 (India) or 911 (USA)
    val age: String = "",
    val heightCm: String = ""
)

@Entity(tableName = "symptom_checks")
data class SymptomCheckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val resultLevel: String, // "RED", "YELLOW", "GREEN"
    val yesSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_clinics")
data class CustomClinicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // "PHC", "GOVT", "PRIVATE", "PHARMACY"
    val village: String,
    val phone: String,
    val open24Hours: Boolean = false,
    val distanceKm: Double = 1.0,
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val supportsTeleOrder: Boolean = false
)

sealed class AppScreen(val route: String) {
    data object Home : AppScreen("home")
    data object SugarLog : AppScreen("sugar_log")
    data object BpLog : AppScreen("bp_log")
    data object Medicines : AppScreen("medicines")
    data object Graph : AppScreen("graph")
    data object EmergencyCard : AppScreen("emergency_card")
    data object Family : AppScreen("family")
    data object Food : AppScreen("food")
    data object Tests : AppScreen("tests")
    data object AshaDashboard : AppScreen("asha_dashboard")
    data object Walking : AppScreen("walking")
    data object Telemedicine : AppScreen("telemedicine")
    data object Settings : AppScreen("settings")
    data object Privacy : AppScreen("privacy")
    data object SymptomChecker : AppScreen("symptom_checker")
    data object FirstAid : AppScreen("first_aid")
    data object NearestClinics : AppScreen("nearest_clinics")
    data object FamilyPlus : AppScreen("family_plus")
}

enum class GraphPeriod(val days: Int, val labelTe: String, val labelEn: String) {
    WEEK(7, "వారం", "Week"),
    MONTH(30, "నెల", "Month")
}

enum class GraphMetricTab(val labelTe: String, val labelEn: String) {
    SUGAR("షుగర్", "Sugar"),
    BP("బీపీ", "BP"),
    WEIGHT("బరువు", "Weight"),
    WALK("నడక", "Walk")
}

data class DangerAlertState(
    val titleTe: String = "వెంటనే ఆసుపత్రికి వెళ్లండి",
    val titleEn: String = "Go to hospital immediately",
    val readingTe: String,
    val readingEn: String,
    val smsBody: String,
    val voiceTextTe: String,
    val voiceTextEn: String,
    val isSymptomEmergency: Boolean = false
)

enum class PinStage {
    LOADING,
    CREATE_NEW,
    CONFIRM_NEW,
    UNLOCK,
    UNLOCKED
}
