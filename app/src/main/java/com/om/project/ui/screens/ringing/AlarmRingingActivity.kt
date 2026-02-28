package com.om.project.ui.screens.ringing

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.om.project.alarm.AlarmReceiver
import com.om.project.alarm.AlarmService
import com.om.project.domain.model.AlarmCategory
import com.om.project.ui.theme.SmartStudyAlarmTheme
import java.util.Locale

class AlarmRingingActivity : ComponentActivity() {

    private var alarmId       = -1
    private var alarmSubject  = "Study"
    private var alarmCategory = "STUDY"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        // Get data from intent
        alarmId       = intent.getIntExtra(AlarmReceiver.EXTRA_ALARM_ID, -1)
        alarmSubject  = intent.getStringExtra(AlarmReceiver.EXTRA_ALARM_SUBJECT) ?: "Study"
        alarmCategory = intent.getStringExtra(AlarmReceiver.EXTRA_ALARM_CATEGORY) ?: "STUDY"

        setContent {
            SmartStudyAlarmTheme {
                AlarmRingingScreen(
                    subject   = alarmSubject,
                    category  = AlarmCategory.fromKey(alarmCategory),
                    onStop    = { stopAlarmAndFinish(true) },
                    onSnooze  = { stopAlarmAndFinish(false) }
                )
            }
        }
    }

    private fun stopAlarmAndFinish(stopAction: Boolean) {
        val action = if (stopAction)
            AlarmService.ACTION_STOP_ALARM
        else
            AlarmService.ACTION_SNOOZE_ALARM

        val intent = Intent(this, AlarmService::class.java).apply {
            this.action = action
        }

        startService(intent)
        finish()
    }

    override fun onBackPressed() {
        // Disable back button
    }
}

// ─────────────────────────────────────────────────────────────

@Composable
fun AlarmRingingScreen(
    subject: String,
    category: AlarmCategory,
    onStop: () -> Unit,
    onSnooze: () -> Unit
) {

    val context = LocalContext.current
    val handler = remember { Handler(Looper.getMainLooper()) }

    val tts = remember { mutableStateOf<TextToSpeech?>(null) }

    val ttsMessage = when (category) {
        AlarmCategory.Wakeup ->
            "Tumhara $subject Karne ka time ho gya jaldi uutho jao running karne "
        AlarmCategory.Study ->
            "Tumhara $subject ka study karna hai."
        AlarmCategory.Lunch ->
            "Tumhara $subject ka time ho gaya hai, jao lunch karo."
        AlarmCategory.Break ->
            "$subject ka time hai, thoda rest kar lo."
        AlarmCategory.Custom ->
            "Tumhara $subject ka time ho gaya hai jao so jao"
    }

    // Initialize TTS safely
    LaunchedEffect(Unit) {

        tts.value = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {

                val engine = tts.value ?: return@TextToSpeech

                // Set Hindi India
                val result = engine.setLanguage(Locale("hi", "IN"))

                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    engine.language = Locale.ENGLISH
                }

                // Natural Indian female feel
                engine.setSpeechRate(0.88f)
                engine.setPitch(1.08f)

                engine.setOnUtteranceProgressListener(object :
                    UtteranceProgressListener() {

                    override fun onStart(utteranceId: String?) {}

                    override fun onDone(utteranceId: String?) {
                        handler.postDelayed({
                            engine.speak(
                                ttsMessage,
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                "ALARM_TTS"
                            )
                        }, 2000) // 2 sec gap after complete
                    }

                    override fun onError(utteranceId: String?) {}
                })

                // First speak
                engine.speak(
                    ttsMessage,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "ALARM_TTS"
                )
            }
        }
    }

    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            tts.value?.stop()
            tts.value?.shutdown()
        }
    }

    // Pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iconScale"
    )

    val (gradientStart, gradientEnd) = when (category) {
        AlarmCategory.Wakeup -> Color(0xFF1A237E) to Color(0xFF3949AB)
        AlarmCategory.Study -> Color(0xFF1A237E) to Color(0xFF3949AB)
        AlarmCategory.Lunch -> Color(0xFF1B5E20) to Color(0xFF43A047)
        AlarmCategory.Break -> Color(0xFF4A148C) to Color(0xFF8E24AA)
        AlarmCategory.Custom -> Color(0xFF1A237E) to Color(0xFF3949AB)
    }

    val categoryIcon = when (category) {
        AlarmCategory.Wakeup -> Icons.Default.Bed
        AlarmCategory.Study -> Icons.Default.School
        AlarmCategory.Lunch -> Icons.Default.LunchDining
        AlarmCategory.Break -> Icons.Default.Coffee
        AlarmCategory.Custom -> Icons.Default.Alarm
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(gradientStart, gradientEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(72.dp)
                )
            }

            Text(
                text = subject,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    border = BorderStroke(2.dp, Color.White)
                ) {
                    Icon(Icons.Default.Snooze, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Snooze 5m")
                }

                Button(
                    onClick = onStop,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = gradientStart
                    )
                ) {
                    Icon(Icons.Default.Stop, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Stop", color = gradientStart)
                }
            }
        }
    }
}