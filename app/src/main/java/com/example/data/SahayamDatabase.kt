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
        TestReminderEntity::class
    ],
    version = 3,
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

        fun getInstance(context: Context): SahayamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SahayamDatabase::class.java,
                    "sahayam_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
