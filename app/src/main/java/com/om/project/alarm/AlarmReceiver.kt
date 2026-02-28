package com.om.project.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import dagger.hilt.android.AndroidEntryPoint

/**
 * [BroadcastReceiver] that wakes up when an exact alarm fires.
 * It starts the [AlarmService] foreground service which handles
 * sound, vibration, TTS, and showing the full-screen activity.
 */
@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ALARM_TRIGGER   = "com.om.project.ALARM_TRIGGER"
        const val EXTRA_ALARM_ID         = "extra_alarm_id"
        const val EXTRA_ALARM_SUBJECT    = "extra_alarm_subject"
        const val EXTRA_ALARM_CATEGORY   = "extra_alarm_category"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_ALARM_TRIGGER) return

        // Extract alarm data from intent extras
        val alarmId       = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        val alarmSubject  = intent.getStringExtra(EXTRA_ALARM_SUBJECT) ?: "Study"
        val alarmCategory = intent.getStringExtra(EXTRA_ALARM_CATEGORY) ?: "STUDY"

        // Build and start the foreground service
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra(EXTRA_ALARM_ID,       alarmId)
            putExtra(EXTRA_ALARM_SUBJECT,  alarmSubject)
            putExtra(EXTRA_ALARM_CATEGORY, alarmCategory)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
