package com.example.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.MedicineEntity
import com.example.data.PinPreferences
import com.example.data.SahayamDatabase
import com.example.utils.HealthSafetyUtils
import com.example.utils.MedicineReminderUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class MedicineReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medId = intent.getLongExtra(MedicineAlarmScheduler.EXTRA_MED_ID, -1L)
        if (medId <= 0L) return

        val fallbackName = intent.getStringExtra(MedicineAlarmScheduler.EXTRA_MED_NAME).orEmpty()
        val fallbackTime = intent.getStringExtra(MedicineAlarmScheduler.EXTRA_MED_TIME).orEmpty()
        val fallbackCategory = intent.getStringExtra(MedicineAlarmScheduler.EXTRA_MED_CATEGORY) ?: "SUGAR"
        val fallbackDose = intent.getStringExtra(MedicineAlarmScheduler.EXTRA_MED_DOSE).orEmpty()
        val isMissedFollowUp = intent.getBooleanExtra(MedicineAlarmScheduler.EXTRA_IS_MISSED, false)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = SahayamDatabase.getInstance(context)
                val allMeds = db.sahayamDao().observeMedicines().firstOrNull().orEmpty()
                val med = allMeds.firstOrNull { it.id == medId } ?: MedicineEntity(
                    id = medId,
                    name = fallbackName,
                    timeLabel = fallbackTime,
                    category = fallbackCategory,
                    dose = fallbackDose
                )

                val todayKey = HealthSafetyUtils.todayDateKey()
                val userName = PinPreferences(context).getUserName().ifBlank {
                    db.sahayamDao().observeEmergencyCard().firstOrNull()?.name.orEmpty()
                }

                // Always reschedule next day on primary alarm trigger
                if (!isMissedFollowUp) {
                    MedicineAlarmScheduler.scheduleDailyReminder(context, med)
                }

                // If user already marked it taken today, stay quiet!
                if (med.lastTakenDate == todayKey) return@launch

                // Schedule one 15-minute missed-dose follow-up if primary reminder wasn't taken
                if (!isMissedFollowUp) {
                    MedicineAlarmScheduler.scheduleMissedFollowUp(context, med, delayMillis = 15 * 60_000L)
                }

                MedicineAlarmScheduler.ensureNotificationChannel(context)
                showNotification(context, userName, med, isMissedFollowUp)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(
        context: Context,
        userName: String,
        medicine: MedicineEntity,
        isMissedFollowUp: Boolean
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val message = MedicineReminderUtils.buildReminderAnnouncement(
            userName = userName,
            medicine = medicine,
            isMissedFollowUp = isMissedFollowUp
        )

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MedicineAlarmScheduler.EXTRA_MED_ID, medicine.id)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            medicine.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, MedicineAlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(message.titleTe)
            .setContentText(message.bodyTe)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${message.bodyTe}\n${message.bodyEn}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            val notifId = if (isMissedFollowUp) 20_000 + medicine.id.toInt() else 10_000 + medicine.id.toInt()
            NotificationManagerCompat.from(context).notify(notifId, notif)
        }
    }
}
