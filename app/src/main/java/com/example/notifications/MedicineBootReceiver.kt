package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SahayamDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * Reschedules saved offline medicine reminders after a phone reboot or app update
 * so alarms work reliably across all Android devices.
 */
class MedicineBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val meds = SahayamDatabase.getInstance(context)
                    .sahayamDao()
                    .observeMedicines()
                    .firstOrNull()
                    .orEmpty()
                if (meds.isNotEmpty()) {
                    MedicineAlarmScheduler.syncAllReminders(context, meds)
                }
            } catch (_: Throwable) {
                // Keep silent on boot if DB isn't readable yet
            } finally {
                pendingResult.finish()
            }
        }
    }
}
