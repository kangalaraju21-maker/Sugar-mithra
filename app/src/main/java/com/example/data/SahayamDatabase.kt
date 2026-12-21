package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SugarLogEntity::class,
        BpLogEntity::class,
        MedicineEntity::class,
        EmergencyCardEntity::class,
        WeightLogEntity::class,
        TestReminderEntity::class,
        WalkLogEntity::class,
        AshaNoteEntity::class,
        TelemedicineBookingEntity::class,
        SymptomCheckEntity::class,
        CustomClinicEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class SahayamDatabase : RoomDatabase() {
    abstract fun sahayamDao(): SahayamDao

    companion object {
        @Volatile
        private var INSTANCE: SahayamDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE medicines ADD COLUMN category TEXT NOT NULL DEFAULT 'SUGAR'")
                db.execSQL("ALTER TABLE medicines ADD COLUMN dose TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE medicines ADD COLUMN whenToTake TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE medicines ADD COLUMN brandHint TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS weight_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        weightKg REAL NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS test_reminders (
                        testType TEXT NOT NULL PRIMARY KEY,
                        lastTestDateMillis INTEGER,
                        lastValue TEXT NOT NULL,
                        reminderEnabled INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE emergency_card ADD COLUMN age TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE emergency_card ADD COLUMN heightCm TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE medicines ADD COLUMN tabletsLeft INTEGER NOT NULL DEFAULT 30")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS walk_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        minutes INTEGER NOT NULL,
                        steps INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS asha_notes (
                        patientId TEXT NOT NULL PRIMARY KEY,
                        note TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS telemedicine_bookings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        doctorName TEXT NOT NULL,
                        speciality TEXT NOT NULL,
                        dateLabel TEXT NOT NULL,
                        timeSlot TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS symptom_checks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        resultLevel TEXT NOT NULL,
                        yesSummary TEXT NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_clinics (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        village TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        open24Hours INTEGER NOT NULL,
                        distanceKm REAL NOT NULL,
                        address TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE custom_clinics ADD COLUMN latitude REAL")
                db.execSQL("ALTER TABLE custom_clinics ADD COLUMN longitude REAL")
                db.execSQL("ALTER TABLE custom_clinics ADD COLUMN supportsTeleOrder INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): SahayamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SahayamDatabase::class.java,
                    "sahayam_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
