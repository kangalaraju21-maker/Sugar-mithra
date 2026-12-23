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
import com.example.utils.AppLanguage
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
        val isTest = intent.getBooleanExtra(MedicineAlarmScheduler.EXTRA_IS_TEST, false)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = SahayamDatabase.getInstance(context)
                val allMeds = if (isTest) emptyList() else db.sahayamDao().observeMedicines().firstOrNull().orEmpty()
                val med = allMeds.firstOrNull { it.id == medId } ?: MedicineEntity(
                    id = medId,
                    name = fallbackName,
                    timeLabel = fallbackTime,
                    category = fallbackCategory,
                    dose = fallbackDose
                )

                val prefs = PinPreferences(context)
                val language = prefs.getLanguage()
                val todayKey = HealthSafetyUtils.todayDateKey()
                val userName = prefs.getUserName().ifBlank {
                    db.sahayamDao().observeEmergencyCard().firstOrNull()?.name.orEmpty()
                }

                if (!isTest) {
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
                }

                MedicineAlarmScheduler.ensureNotificationChannel(context)
                val message = MedicineReminderUtils.buildReminderAnnouncement(
                    userName = userName,
                    medicine = med,
                    isMissedFollowUp = isMissedFollowUp
                )
                showNotification(context, med, message, language, isMissedFollowUp, isTest)

                val primarySpoken = when (language) {
                    AppLanguage.TE -> message.spokenTe
                    else -> message.spokenEn
                }
                VoiceReminderPlayer.playReminderAlert(
                    context = context,
                    primaryText = primarySpoken,
                    fallbackEnText = message.spokenEn,
                    language = language,
                    playChimeFirst = true
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(
        context: Context,
        medicine: MedicineEntity,
        message: com.example.utils.MedicineReminderMessage,
        language: AppLanguage,
        isMissedFollowUp: Boolean,
        isTest: Boolean
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MedicineAlarmScheduler.EXTRA_MED_ID, medicine.id)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            if (isTest) 30_001 else medicine.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when {
            isTest && language == AppLanguage.TE -> "🔔 టెస్ట్ మందు రిమైండర్"
            isTest -> "🔔 Test Tablet Reminder"
            language == AppLanguage.TE -> message.titleTe
            else -> "🔔 ${message.titleEn}"
        }
        val body = if (language == AppLanguage.TE) message.bodyTe else message.bodyEn
        val expanded = "${message.bodyTe}\n${message.bodyEn}"

        val notif = NotificationCompat.Builder(context, MedicineAlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expanded))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(longArrayOf(0L, 400L, 200L, 400L))
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            val notifId = when {
                isTest -> 30_001
                isMissedFollowUp -> 20_000 + medicine.id.toInt()
                else -> 10_000 + medicine.id.toInt()
            }
            NotificationManagerCompat.from(context).notify(notifId, notif)
        }
    }
}
