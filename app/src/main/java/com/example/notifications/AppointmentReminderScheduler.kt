package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar
import java.util.Locale

data class BookingExtraDetails(
    val consultationType: String, // "APPOINTMENT" or "VIDEO"
    val symptoms: String,
    val consultancyFee: Int,
    val platformFee: Int,
    val taxAmount: Int,
    val totalAmount: Int,
    val doctorPhone: String,
    val reminderEnabled: Boolean,
    val reminderRequestCode: Int,
    val appointmentMillis: Long
)

object BookingDetailsStore {
    private const val PREFS = "velacare_booking_details"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun makeKey(doctorName: String, dateLabel: String, timeSlot: String): String =
        "${doctorName.trim()}|${dateLabel.trim()}|${timeSlot.trim()}"

    fun save(
        context: Context,
        doctorName: String,
        dateLabel: String,
        timeSlot: String,
        details: BookingExtraDetails
    ) {
        val key = makeKey(doctorName, dateLabel, timeSlot)
        val encoded = listOf(
            details.consultationType,
            details.symptoms.replace("||", " "),
            details.consultancyFee.toString(),
            details.platformFee.toString(),
            details.taxAmount.toString(),
            details.totalAmount.toString(),
            details.doctorPhone,
            details.reminderEnabled.toString(),
            details.reminderRequestCode.toString(),
            details.appointmentMillis.toString()
        ).joinToString("||")
        prefs(context).edit().putString(key, encoded).apply()
    }

    fun load(
        context: Context,
        doctorName: String,
        dateLabel: String,
        timeSlot: String
    ): BookingExtraDetails? {
        val raw = prefs(context).getString(makeKey(doctorName, dateLabel, timeSlot), null) ?: return null
        val parts = raw.split("||")
        if (parts.size < 10) return null
        return BookingExtraDetails(
            consultationType = parts[0],
            symptoms = parts[1],
            consultancyFee = parts[2].toIntOrNull() ?: 0,
            platformFee = parts[3].toIntOrNull() ?: 0,
            taxAmount = parts[4].toIntOrNull() ?: 0,
            totalAmount = parts[5].toIntOrNull() ?: 0,
            doctorPhone = parts[6],
            reminderEnabled = parts[7].toBooleanStrictOrNull() ?: false,
            reminderRequestCode = parts[8].toIntOrNull() ?: 0,
            appointmentMillis = parts[9].toLongOrNull() ?: 0L
        )
    }

    fun delete(context: Context, doctorName: String, dateLabel: String, timeSlot: String) {
        prefs(context).edit().remove(makeKey(doctorName, dateLabel, timeSlot)).apply()
    }
}

object AppointmentReminderScheduler {

    const val CHANNEL_ID = "velacare_doctor_reminders"
    const val EXTRA_DOCTOR_NAME = "extra_appt_doctor_name"
    const val EXTRA_TIME_SLOT = "extra_appt_time_slot"
    const val EXTRA_TYPE = "extra_appt_type"
    const val EXTRA_DOCTOR_PHONE = "extra_appt_doctor_phone"
    const val EXTRA_REQ_CODE = "extra_appt_req_code"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "డాక్టర్ అపాయింట్‌మెంట్ రిమైండర్ / Doctor Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts before your scheduled doctor appointment or video consultation"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(
        context: Context,
        requestCode: Int,
        doctorName: String,
        appointmentMillis: Long,
        timeSlot: String,
        consultationType: String,
        doctorPhone: String
    ) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val fifteenMinBefore = appointmentMillis - 15 * 60_000L
        val now = System.currentTimeMillis()
        // If 15 min before is already past, fire gently in 15 seconds so user still gets confirmation reminder
        val triggerAt = when {
            fifteenMinBefore > now + 5_000L -> fifteenMinBefore
            appointmentMillis > now + 15_000L -> now + 15_000L
            else -> now + 10_000L
        }

        val intent = Intent(context, AppointmentReminderReceiver::class.java).apply {
            putExtra(EXTRA_DOCTOR_NAME, doctorName)
            putExtra(EXTRA_TIME_SLOT, timeSlot)
            putExtra(EXTRA_TYPE, consultationType)
            putExtra(EXTRA_DOCTOR_PHONE, doctorPhone)
            putExtra(EXTRA_REQ_CODE, requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun cancelReminder(context: Context, requestCode: Int) {
        if (requestCode == 0) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AppointmentReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        runCatching {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    fun computeAppointmentMillis(dateMillis: Long, hourOfDay: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun formatTime12Hour(hourOfDay: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
        }
        val amPm = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        val h12 = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
        return String.format(Locale.US, "%02d:%02d %s", h12, minute, amPm)
    }
}

class AppointmentReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val doctorName = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_DOCTOR_NAME).orEmpty()
        val timeSlot = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_TIME_SLOT).orEmpty()
        val type = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_TYPE) ?: "APPOINTMENT"
        val phone = intent.getStringExtra(AppointmentReminderScheduler.EXTRA_DOCTOR_PHONE).orEmpty()
        val reqCode = intent.getIntExtra(AppointmentReminderScheduler.EXTRA_REQ_CODE, 9001)

        AppointmentReminderScheduler.ensureNotificationChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val typeLabel = if (type == "VIDEO") "వీడియో కన్సల్టేషన్ 🎥" else "డాక్టర్ అపాయింట్‌మెంట్ 📅"
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            context,
            reqCode + 1,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, AppointmentReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("⏰ $typeLabel • $timeSlot")
            .setContentText("$doctorName తో మీ కన్సల్టేషన్ సమయం దగ్గరపడింది 🙏")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openPi)

        if (phone.isNotBlank()) {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            val dialPi = PendingIntent.getActivity(
                context,
                reqCode + 2,
                dialIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "📞 Call Doctor", dialPi)
        }

        runCatching {
            manager.notify(reqCode, builder.build())
        }
    }
}
