package com.example.notifications

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.example.data.MedicineEntity
import com.example.utils.MedicineReminderUtils

object MedicineAlarmScheduler {

    const val CHANNEL_ID = "velacare_medicine_reminders_v2"
    const val EXTRA_MED_ID = "extra_reminder_med_id"
    const val EXTRA_MED_NAME = "extra_reminder_med_name"
    const val EXTRA_MED_TIME = "extra_reminder_med_time"
    const val EXTRA_MED_CATEGORY = "extra_reminder_med_category"
    const val EXTRA_MED_DOSE = "extra_reminder_med_dose"
    const val EXTRA_IS_MISSED = "extra_reminder_is_missed"
    const val EXTRA_IS_TEST = "extra_reminder_is_test"

    private const val FOLLOW_UP_REQUEST_OFFSET = 100_000
    private const val TEST_REQUEST_CODE = 999_101

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing != null) return

            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                "మందుల రిమైండర్ / Tablet Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily offline Telugu/English tablet and insulin voice & message reminders"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 400L, 200L, 400L)
                enableLights(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                if (soundUri != null) {
                    setSound(soundUri, audioAttrs)
                }
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    private fun scheduleExactOrFallback(
        context: Context,
        alarmManager: AlarmManager,
        triggerAt: Long,
        pendingIntent: PendingIntent
    ) {
        val exactAllowed = canScheduleExactAlarms(context)
        runCatching {
            if (exactAllowed) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }
        }
    }

    fun scheduleDailyReminder(context: Context, medicine: MedicineEntity) {
        if (medicine.id <= 0L) return
        val triggerAt = MedicineReminderUtils.nextTriggerMillis(medicine.timeLabel) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        ensureNotificationChannel(context)
        val pendingIntent = buildReceiverPendingIntent(
            context = context,
            requestCode = medicine.id.toInt(),
            medicine = medicine,
            isMissedFollowUp = false,
            isTest = false
        )
        scheduleExactOrFallback(context, alarmManager, triggerAt, pendingIntent)
    }

    fun scheduleMissedFollowUp(
        context: Context,
        medicine: MedicineEntity,
        delayMillis: Long = 15 * 60_000L
    ) {
        if (medicine.id <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        ensureNotificationChannel(context)
        val pendingIntent = buildReceiverPendingIntent(
            context = context,
            requestCode = FOLLOW_UP_REQUEST_OFFSET + medicine.id.toInt(),
            medicine = medicine,
            isMissedFollowUp = true,
            isTest = false
        )
        scheduleExactOrFallback(context, alarmManager, System.currentTimeMillis() + delayMillis, pendingIntent)
    }

    /**
     * Triggers the exact same message notification + voice reminder pipeline immediately
     * so users can verify both message and voice reminders right away.
     */
    fun triggerTestReminder(context: Context, medicine: MedicineEntity?) {
        ensureNotificationChannel(context)
        val testMed = medicine ?: MedicineEntity(
            id = 999L,
            name = "VelaCare Test Tablet",
            timeLabel = "08:00 AM",
            category = "SUGAR",
            dose = ""
        )
        val intent = Intent(context, MedicineReminderReceiver::class.java).apply {
            putExtra(EXTRA_MED_ID, testMed.id.coerceAtLeast(1L))
            putExtra(EXTRA_MED_NAME, testMed.name)
            putExtra(EXTRA_MED_TIME, testMed.timeLabel)
            putExtra(EXTRA_MED_CATEGORY, testMed.category)
            putExtra(EXTRA_MED_DOSE, testMed.dose)
            putExtra(EXTRA_IS_MISSED, false)
            putExtra(EXTRA_IS_TEST, true)
        }
        runCatching { context.sendBroadcast(intent) }.onFailure {
            val pi = buildReceiverPendingIntent(context, TEST_REQUEST_CODE, testMed, false, true)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            scheduleExactOrFallback(context, alarmManager, System.currentTimeMillis() + 500L, pi)
        }
    }

    fun cancelReminders(context: Context, medicineId: Long) {
        if (medicineId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        listOf(medicineId.toInt(), FOLLOW_UP_REQUEST_OFFSET + medicineId.toInt()).forEach { reqCode ->
            val intent = Intent(context, MedicineReminderReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching { alarmManager.cancel(pi) }
        }
    }

    fun cancelMissedFollowUp(context: Context, medicineId: Long) {
        if (medicineId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, MedicineReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            FOLLOW_UP_REQUEST_OFFSET + medicineId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching { alarmManager.cancel(pi) }
    }

    fun syncAllReminders(context: Context, medicines: List<MedicineEntity>) {
        ensureNotificationChannel(context)
        medicines.forEach { med ->
            scheduleDailyReminder(context, med)
        }
    }

    private fun buildReceiverPendingIntent(
        context: Context,
        requestCode: Int,
        medicine: MedicineEntity,
        isMissedFollowUp: Boolean,
        isTest: Boolean
    ): PendingIntent {
        val intent = Intent(context, MedicineReminderReceiver::class.java).apply {
            putExtra(EXTRA_MED_ID, medicine.id)
            putExtra(EXTRA_MED_NAME, medicine.name)
            putExtra(EXTRA_MED_TIME, medicine.timeLabel)
            putExtra(EXTRA_MED_CATEGORY, medicine.category)
            putExtra(EXTRA_MED_DOSE, medicine.dose)
            putExtra(EXTRA_IS_MISSED, isMissedFollowUp)
            putExtra(EXTRA_IS_TEST, isTest)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
