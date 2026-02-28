package com.om.project.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.om.project.domain.usecase.GetEnabledAlarmsUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Receives BOOT_COMPLETED and LOCKED_BOOT_COMPLETED broadcasts
 * to reschedule all enabled alarms after the device restarts.
 * AlarmManager alarms are lost on reboot, so we must re-add them.
 */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var getEnabledAlarmsUseCase: GetEnabledAlarmsUseCase
    @Inject lateinit var alarmScheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.LOCKED_BOOT_COMPLETED"
        )
        if (intent.action !in validActions) return

        // Use a coroutine to fetch alarms from the database asynchronously
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val enabledAlarms = getEnabledAlarmsUseCase()
                val now = System.currentTimeMillis()

                enabledAlarms.forEach { alarm ->
                    // Only reschedule alarms that are in the future
                    if (alarm.timeInMillis > now) {
                        alarmScheduler.schedule(alarm)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
