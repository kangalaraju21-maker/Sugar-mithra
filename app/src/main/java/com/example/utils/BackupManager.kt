package com.example.utils

import com.example.data.AshaNoteEntity
import com.example.data.BpLogEntity
import com.example.data.CustomClinicEntity
import com.example.data.EmergencyCardEntity
import com.example.data.MedicineEntity
import com.example.data.SugarLogEntity
import com.example.data.SymptomCheckEntity
import com.example.data.TelemedicineBookingEntity
import com.example.data.TestReminderEntity
import com.example.data.WalkLogEntity
import com.example.data.WeightLogEntity
import org.json.JSONArray
import org.json.JSONObject

data class SahayamBackupPayload(
    val sugarLogs: List<SugarLogEntity>,
    val bpLogs: List<BpLogEntity>,
    val weightLogs: List<WeightLogEntity>,
    val medicines: List<MedicineEntity>,
    val testReminders: List<TestReminderEntity>,
    val emergencyCard: EmergencyCardEntity,
    val walkLogs: List<WalkLogEntity>,
    val ashaNotes: List<AshaNoteEntity>,
    val bookings: List<TelemedicineBookingEntity>,
    val symptomChecks: List<SymptomCheckEntity> = emptyList(),
    val customClinics: List<CustomClinicEntity> = emptyList()
)

object BackupManager {
    fun exportToJson(payload: SahayamBackupPayload): String {
        val root = JSONObject()
        root.put("app", "Sahayam")
        root.put("version", 3)
        root.put("exportedAt", System.currentTimeMillis())

        root.put("sugarLogs", JSONArray().apply {
            payload.sugarLogs.forEach {
                put(JSONObject().apply {
                    put("value", it.value)
                    put("mealType", it.mealType)
                    put("timestamp", it.timestamp)
                })
            }
        })

        root.put("bpLogs", JSONArray().apply {
            payload.bpLogs.forEach {
                put(JSONObject().apply {
                    put("systolic", it.systolic)
                    put("diastolic", it.diastolic)
                    put("timestamp", it.timestamp)
                })
            }
        })

        root.put("weightLogs", JSONArray().apply {
            payload.weightLogs.forEach {
                put(JSONObject().apply {
                    put("weightKg", it.weightKg)
                    put("timestamp", it.timestamp)
                })
            }
        })

        root.put("medicines", JSONArray().apply {
            payload.medicines.forEach {
                put(JSONObject().apply {
                    put("name", it.name)
                    put("timeLabel", it.timeLabel)
                    put("category", it.category)
                    put("dose", it.dose)
                    put("whenToTake", it.whenToTake)
                    put("brandHint", it.brandHint)
                    put("lastTakenDate", it.lastTakenDate ?: "")
                    put("tabletsLeft", it.tabletsLeft)
                    put("createdAt", it.createdAt)
                })
            }
        })

        root.put("testReminders", JSONArray().apply {
            payload.testReminders.forEach {
                put(JSONObject().apply {
                    put("testType", it.testType)
                    put("lastTestDateMillis", it.lastTestDateMillis ?: -1L)
                    put("lastValue", it.lastValue)
                    put("reminderEnabled", it.reminderEnabled)
                })
            }
        })

        root.put("emergencyCard", JSONObject().apply {
            val c = payload.emergencyCard
            put("name", c.name)
            put("bloodGroup", c.bloodGroup)
            put("hasSugar", c.hasSugar)
            put("hasBp", c.hasBp)
            put("medicinesSummary", c.medicinesSummary)
            put("allergies", c.allergies)
            put("familyPhone", c.familyPhone)
            put("emergencyNumber", c.emergencyNumber)
            put("age", c.age)
            put("heightCm", c.heightCm)
        })

        root.put("walkLogs", JSONArray().apply {
            payload.walkLogs.forEach {
                put(JSONObject().apply {
                    put("minutes", it.minutes)
                    put("steps", it.steps)
                    put("timestamp", it.timestamp)
                })
            }
        })

        root.put("ashaNotes", JSONArray().apply {
            payload.ashaNotes.forEach {
                put(JSONObject().apply {
                    put("patientId", it.patientId)
                    put("note", it.note)
                    put("updatedAt", it.updatedAt)
                })
            }
        })

        root.put("bookings", JSONArray().apply {
            payload.bookings.forEach {
                put(JSONObject().apply {
                    put("doctorName", it.doctorName)
                    put("speciality", it.speciality)
                    put("dateLabel", it.dateLabel)
                    put("timeSlot", it.timeSlot)
                    put("createdAt", it.createdAt)
                })
            }
        })

        root.put("symptomChecks", JSONArray().apply {
            payload.symptomChecks.forEach {
                put(JSONObject().apply {
                    put("resultLevel", it.resultLevel)
                    put("yesSummary", it.yesSummary)
                    put("timestamp", it.timestamp)
                })
            }
        })

        root.put("customClinics", JSONArray().apply {
            payload.customClinics.forEach {
                put(JSONObject().apply {
                    put("name", it.name)
                    put("type", it.type)
                    put("village", it.village)
                    put("phone", it.phone)
                    put("open24Hours", it.open24Hours)
                    put("distanceKm", it.distanceKm)
                    put("address", it.address)
                    if (it.latitude != null) put("latitude", it.latitude)
                    if (it.longitude != null) put("longitude", it.longitude)
                    put("supportsTeleOrder", it.supportsTeleOrder)
                })
            }
        })

        return root.toString(2)
    }

    fun parseFromJson(raw: String): SahayamBackupPayload {
        val root = JSONObject(raw)

        val sugarLogs = buildList {
            val arr = root.optJSONArray("sugarLogs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    SugarLogEntity(
                        value = o.optInt("value", 0),
                        mealType = o.optString("mealType", "FASTING"),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        val bpLogs = buildList {
            val arr = root.optJSONArray("bpLogs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    BpLogEntity(
                        systolic = o.optInt("systolic", 0),
                        diastolic = o.optInt("diastolic", 0),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        val weightLogs = buildList {
            val arr = root.optJSONArray("weightLogs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    WeightLogEntity(
                        weightKg = o.optDouble("weightKg", 0.0),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        val medicines = buildList {
            val arr = root.optJSONArray("medicines") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val taken = o.optString("lastTakenDate", "").takeIf { it.isNotBlank() }
                add(
                    MedicineEntity(
                        name = o.optString("name", ""),
                        timeLabel = o.optString("timeLabel", ""),
                        category = o.optString("category", "SUGAR"),
                        dose = o.optString("dose", ""),
                        whenToTake = o.optString("whenToTake", ""),
                        brandHint = o.optString("brandHint", ""),
                        lastTakenDate = taken,
                        tabletsLeft = o.optInt("tabletsLeft", 30),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val reminders = buildList {
            val arr = root.optJSONArray("testReminders") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val rawDate = o.optLong("lastTestDateMillis", -1L)
                add(
                    TestReminderEntity(
                        testType = o.optString("testType", "HBA1C"),
                        lastTestDateMillis = rawDate.takeIf { it > 0L },
                        lastValue = o.optString("lastValue", ""),
                        reminderEnabled = o.optBoolean("reminderEnabled", true)
                    )
                )
            }
        }

        val c = root.optJSONObject("emergencyCard")
        val card = if (c != null) {
            EmergencyCardEntity(
                id = 1,
                name = c.optString("name", ""),
                bloodGroup = c.optString("bloodGroup", ""),
                hasSugar = c.optBoolean("hasSugar", false),
                hasBp = c.optBoolean("hasBp", false),
                medicinesSummary = c.optString("medicinesSummary", ""),
                allergies = c.optString("allergies", ""),
                familyPhone = c.optString("familyPhone", ""),
                emergencyNumber = c.optString("emergencyNumber", "108"),
                age = c.optString("age", ""),
                heightCm = c.optString("heightCm", "")
            )
        } else {
            EmergencyCardEntity()
        }

        val walkLogs = buildList {
            val arr = root.optJSONArray("walkLogs") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    WalkLogEntity(
                        minutes = o.optInt("minutes", 0),
                        steps = o.optInt("steps", 0),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        val ashaNotes = buildList {
            val arr = root.optJSONArray("ashaNotes") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    AshaNoteEntity(
                        patientId = o.optString("patientId", ""),
                        note = o.optString("note", ""),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val bookings = buildList {
            val arr = root.optJSONArray("bookings") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    TelemedicineBookingEntity(
                        doctorName = o.optString("doctorName", ""),
                        speciality = o.optString("speciality", ""),
                        dateLabel = o.optString("dateLabel", ""),
                        timeSlot = o.optString("timeSlot", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val symptomChecks = buildList {
            val arr = root.optJSONArray("symptomChecks") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    SymptomCheckEntity(
                        resultLevel = o.optString("resultLevel", "GREEN"),
                        yesSummary = o.optString("yesSummary", "None"),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        val customClinics = buildList {
            val arr = root.optJSONArray("customClinics") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    CustomClinicEntity(
                        name = o.optString("name", ""),
                        type = o.optString("type", "PHC"),
                        village = o.optString("village", ""),
                        phone = o.optString("phone", ""),
                        open24Hours = o.optBoolean("open24Hours", false),
                        distanceKm = o.optDouble("distanceKm", 1.0),
                        address = o.optString("address", ""),
                        latitude = if (o.has("latitude") && !o.isNull("latitude")) o.optDouble("latitude") else null,
                        longitude = if (o.has("longitude") && !o.isNull("longitude")) o.optDouble("longitude") else null,
                        supportsTeleOrder = o.optBoolean("supportsTeleOrder", false)
                    )
                )
            }
        }

        return SahayamBackupPayload(
            sugarLogs = sugarLogs,
            bpLogs = bpLogs,
            weightLogs = weightLogs,
            medicines = medicines,
            testReminders = reminders,
            emergencyCard = card,
            walkLogs = walkLogs,
            ashaNotes = ashaNotes,
            bookings = bookings,
            symptomChecks = symptomChecks,
            customClinics = customClinics
        )
    }
}
