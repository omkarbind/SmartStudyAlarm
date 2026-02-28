package com.om.project.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.*
import androidx.core.app.NotificationCompat
import com.om.project.R
import com.om.project.tts.TTSHelper
import com.om.project.ui.screens.ringing.AlarmRingingActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Foreground service that handles:
 *  - Showing a heads-up / full-screen notification
 *  - Playing the alarm ringtone
 *  - Device vibration
 *  - Text-to-Speech announcement
 *  - Launching the full-screen AlarmRingingActivity
 */
@AndroidEntryPoint
class AlarmService : Service() {

    companion object {
        const val CHANNEL_ID          = "alarm_channel"
        const val NOTIFICATION_ID     = 1001
        const val ACTION_STOP_ALARM   = "com.om.project.STOP_ALARM"
        const val ACTION_SNOOZE_ALARM = "com.om.project.SNOOZE_ALARM"
        const val SNOOZE_DURATION_MS  = 5 * 60 * 1000L // 5 minutes
    }

    @Inject lateinit var ttsHelper: TTSHelper

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var alarmId       = -1
    private var alarmSubject  = ""
    private var alarmCategory = ""

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALARM   -> stopAlarm()
            ACTION_SNOOZE_ALARM -> snoozeAlarm()
            else                -> handleAlarmTrigger(intent)
        }
        return START_NOT_STICKY
    }

    // ──────────────────────────────────────────────────────────────────
    // Core alarm handling
    // ──────────────────────────────────────────────────────────────────

    private fun handleAlarmTrigger(intent: Intent?) {
        alarmId       = intent?.getIntExtra(AlarmReceiver.EXTRA_ALARM_ID, -1) ?: -1
        alarmSubject  = intent?.getStringExtra(AlarmReceiver.EXTRA_ALARM_SUBJECT) ?: "Study"
        alarmCategory = intent?.getStringExtra(AlarmReceiver.EXTRA_ALARM_CATEGORY) ?: "STUDY"

        // 1. Promote to foreground immediately so the OS won't kill us
        startForeground(NOTIFICATION_ID, buildNotification())

        // 2. Play alarm ringtone
        playAlarmSound()

        // 3. Vibrate device
        startVibration()

        // 4. Speak via TTS (small delay so TTS engine has time to init)
        Handler(Looper.getMainLooper()).postDelayed({
            ttsHelper.speak(buildTtsMessage(alarmSubject, alarmCategory))
        }, 1500)

        // 5. Launch full-screen activity
        launchRingingActivity()
    }

    private fun buildTtsMessage(subject: String, category: String): String = when (category.uppercase()) {
        "STUDY"  -> "Ab tumko $subject ka study karna hai."
        "LUNCH"  -> "Tumhara lunch ka time ho gaya hai, jao lunch karo."
        "BREAK"  -> "Break ka time hai, thoda rest kar lo."
        else     -> "Tumhara $subject ka time ho gaya hai."
    }

    // ──────────────────────────────────────────────────────────────────
    // Sound
    // ──────────────────────────────────────────────────────────────────

    private fun playAlarmSound() {
        try {
            val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, ringtoneUri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // Vibration
    // ──────────────────────────────────────────────────────────────────

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 600, 400, 600, 400)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0)
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // Full-screen activity
    // ──────────────────────────────────────────────────────────────────

    private fun launchRingingActivity() {
        val activityIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
            putExtra(AlarmReceiver.EXTRA_ALARM_ID,       alarmId)
            putExtra(AlarmReceiver.EXTRA_ALARM_SUBJECT,  alarmSubject)
            putExtra(AlarmReceiver.EXTRA_ALARM_CATEGORY, alarmCategory)
        }
        startActivity(activityIntent)
    }

    // ──────────────────────────────────────────────────────────────────
    // Stop / Snooze
    // ──────────────────────────────────────────────────────────────────

    fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
        ttsHelper.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun snoozeAlarm() {
        // Stop current alarm and reschedule after SNOOZE_DURATION_MS
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
        ttsHelper.stop()

        // Schedule a one-shot alarm for snooze
        val snoozeTime = System.currentTimeMillis() + SNOOZE_DURATION_MS
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val snoozeIntent = Intent(this, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM_TRIGGER
            putExtra(AlarmReceiver.EXTRA_ALARM_ID,       alarmId)
            putExtra(AlarmReceiver.EXTRA_ALARM_SUBJECT,  alarmSubject)
            putExtra(AlarmReceiver.EXTRA_ALARM_CATEGORY, alarmCategory)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            this, alarmId + 10000, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setExactAndAllowWhileIdle(
            android.app.AlarmManager.RTC_WAKEUP, snoozeTime, pendingIntent
        )

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    // ──────────────────────────────────────────────────────────────────
    // Notification
    // ──────────────────────────────────────────────────────────────────

    private fun buildNotification(): Notification {
        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(AlarmReceiver.EXTRA_ALARM_ID,       alarmId)
            putExtra(AlarmReceiver.EXTRA_ALARM_SUBJECT,  alarmSubject)
            putExtra(AlarmReceiver.EXTRA_ALARM_CATEGORY, alarmCategory)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this, 0, fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopPendingIntent = PendingIntent.getService(
            this, 1,
            Intent(this, AlarmService::class.java).apply { action = ACTION_STOP_ALARM },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozePendingIntent = PendingIntent.getService(
            this, 2,
            Intent(this, AlarmService::class.java).apply { action = ACTION_SNOOZE_ALARM },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle("⏰ $alarmSubject Alarm")
            .setContentText("Time for $alarmSubject!")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(R.drawable.ic_alarm, "Stop",   stopPendingIntent)
            .addAction(R.drawable.ic_alarm, "Snooze", snoozePendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for Smart Study Alarm notifications"
                setShowBadge(true)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?) = null

    override fun onDestroy() {
        mediaPlayer?.release()
        vibrator?.cancel()
        ttsHelper.shutdown()
        super.onDestroy()
    }
}
