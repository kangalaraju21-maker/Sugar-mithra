package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.MedicineEntity
import com.example.utils.MedicineReminderUtils

object MedicineAlarmScheduler {

    const val CHANNEL_ID = "sahayam_medicine_reminders"
    const val EXTRA_MED_ID = "extra_reminder_med_id"
    const val EXTRA_MED_NAME = "extra_reminder_med_name"
    const val EXTRA_MED_TIME = "extra_reminder_med_time"
    const val EXTRA_MED_CATEGORY = "extra_reminder_med_category"
    const val EXTRA_MED_DOSE = "extra_reminder_med_dose"
    const val EXTRA_IS_MISSED = "extra_reminder_is_missed"

    private const val FOLLOW_UP_REQUEST_OFFSET = 100_000

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing != null) return

            val channel = NotificationChannel(
                CHANNEL_ID,
                "మందుల రిమైండర్ / Tablet Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily offline Telugu tablet and insulin reminders"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyReminder(context: Context, medicine: MedicineEntity) {
        if (medicine.id <= 0L) return
        val triggerAt = MedicineReminderUtils.nextTriggerMillis(medicine.timeLabel) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val pendingIntent = buildReceiverPendingIntent(
            context = context,
            requestCode = medicine.id.toInt(),
            medicine = medicine,
            isMissedFollowUp = false
        )

        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }

    fun scheduleMissedFollowUp(
        context: Context,
        medicine: MedicineEntity,
        delayMillis: Long = 15 * 60_000L
    ) {
        if (medicine.id <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildReceiverPendingIntent(
            context = context,
            requestCode = FOLLOW_UP_REQUEST_OFFSET + medicine.id.toInt(),
            medicine = medicine,
            isMissedFollowUp = true
        )
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + delayMillis,
                pendingIntent
            )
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
        isMissedFollowUp: Boolean
    ): PendingIntent {
        val intent = Intent(context, MedicineReminderReceiver::class.java).apply {
            putExtra(EXTRA_MED_ID, medicine.id)
            putExtra(EXTRA_MED_NAME, medicine.name)
            putExtra(EXTRA_MED_TIME, medicine.timeLabel)
            putExtra(EXTRA_MED_CATEGORY, medicine.category)
            putExtra(EXTRA_MED_DOSE, medicine.dose)
            putExtra(EXTRA_IS_MISSED, isMissedFollowUp)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
