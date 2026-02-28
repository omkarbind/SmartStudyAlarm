package com.om.project.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.om.project.domain.model.AlarmModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Responsible for scheduling and cancelling exact alarms using [AlarmManager].
 * Uses setExactAndAllowWhileIdle to work correctly in Doze mode.
 */
@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * Schedule (or reschedule) an exact alarm for the given [alarm].
     * The alarm will fire even when the device is in Doze mode.
     */
    fun schedule(alarm: AlarmModel) {
        val intent = buildAlarmIntent(alarm)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) return
        }


        val now = System.currentTimeMillis()
        var triggerTime = alarm.timeInMillis

        // Agar alarm time past me hai → next day schedule karo
        if (triggerTime <= now) {
            triggerTime += 24 * 60 * 60 * 1000L
        }


        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            intent
        )
    }

    /**
     * Cancel a previously scheduled alarm.
     * Uses the same PendingIntent flags so the system can match and remove it.
     */
    fun cancel(alarm: AlarmModel) {
        val intent = buildAlarmIntent(alarm)
        alarmManager.cancel(intent)
    }

    /** Build a [PendingIntent] that targets [AlarmReceiver] with all alarm data as extras. */
    private fun buildAlarmIntent(alarm: AlarmModel): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM_TRIGGER
            putExtra(AlarmReceiver.EXTRA_ALARM_ID,       alarm.id)
            putExtra(AlarmReceiver.EXTRA_ALARM_SUBJECT,  alarm.subject)
            putExtra(AlarmReceiver.EXTRA_ALARM_CATEGORY, alarm.category.key)
        }

        return PendingIntent.getBroadcast(
            context,
            alarm.id,              // requestCode must be unique per alarm
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
