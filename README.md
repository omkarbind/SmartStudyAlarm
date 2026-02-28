# 📚 Smart Study Alarm — Android App

A production-ready Android alarm app built with **Kotlin**, **Jetpack Compose**, and **Clean MVVM architecture**.

---

## 🗂 Project Structure

```
com.om.project/
├── SmartStudyAlarmApp.kt          ← @HiltAndroidApp entry point
│
├── data/
│   ├── local/
│   │   ├── entity/AlarmEntity.kt  ← Room table definition
│   │   ├── dao/AlarmDao.kt        ← Database queries
│   │   └── database/AlarmDatabase.kt
│   └── repository/
│       ├── AlarmMapper.kt         ← Entity ↔ Domain mappers
│       └── AlarmRepositoryImpl.kt ← Concrete repository
│
├── domain/
│   ├── model/AlarmModel.kt        ← Pure domain model + AlarmCategory
│   ├── repository/AlarmRepository.kt  ← Interface contract
│   └── usecase/AlarmUseCases.kt   ← Get, Add, Update, Delete, GetEnabled
│
├── alarm/
│   ├── AlarmScheduler.kt          ← setExactAndAllowWhileIdle wrapper
│   ├── AlarmReceiver.kt           ← BroadcastReceiver for alarm trigger
│   ├── AlarmService.kt            ← Foreground service (sound, vibration, TTS)
│   └── BootReceiver.kt            ← Reschedule on reboot
│
├── tts/
│   └── TTSHelper.kt               ← TextToSpeech wrapper
│
├── di/
│   └── AppModule.kt               ← Hilt modules (DB, DAO, Repository)
│
└── ui/
    ├── MainActivity.kt            ← Single-Activity host
    ├── navigation/AppNavGraph.kt  ← NavHost + routes
    ├── theme/
    │   ├── Theme.kt               ← Material3 + dark mode
    │   └── Type.kt                ← Typography
    └── screens/
        ├── home/
        │   ├── HomeViewModel.kt
        │   └── HomeScreen.kt
        ├── addedit/
        │   ├── AddEditViewModel.kt
        │   └── AddEditAlarmScreen.kt
        └── ringing/
            └── AlarmRingingActivity.kt  ← Full-screen lock-screen alarm
```

---

## ⚙️ Setup Instructions

### 1. Import in Android Studio
- Open Android Studio → **File → Open** → select the `SmartStudyAlarm` folder
- Wait for Gradle sync to complete

### 2. Permissions Handled Automatically
| Permission | Purpose |
|---|---|
| `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` | Precise alarm firing |
| `WAKE_LOCK` | Keep CPU awake when alarm fires |
| `VIBRATE` | Device vibration |
| `RECEIVE_BOOT_COMPLETED` | Reschedule alarms after reboot |
| `POST_NOTIFICATIONS` | Heads-up notification (Android 13+) |
| `USE_FULL_SCREEN_INTENT` | Show over lock screen |
| `FOREGROUND_SERVICE` | Background alarm service |

### 3. Run on Device / Emulator
```
./gradlew installDebug
```

---

## 🧩 Key Technical Decisions

### Alarm Scheduling
Uses `AlarmManager.setExactAndAllowWhileIdle()` which fires even in Doze mode. On Android 12+, the app requests `SCHEDULE_EXACT_ALARM` permission from the user.

### TTS Messages
| Category | Hindi message |
|---|---|
| Study | "Ab tumko [Subject] ka study karna hai." |
| Lunch | "Tumhara lunch ka time ho gaya hai, jao lunch karo." |
| Break | "Break ka time hai, thoda rest kar lo." |
| Custom | "Tumhara [Subject] ka time ho gaya hai." |

### Reboot Recovery
`BootReceiver` listens to `BOOT_COMPLETED`. It fetches all enabled alarms from Room and re-schedules them via `AlarmScheduler`, skipping any that are now in the past.

### Full-Screen Lock Screen
`AlarmRingingActivity` uses:
- `setShowWhenLocked(true)` / `setTurnScreenOn(true)` for API 27+
- Legacy `FLAG_SHOW_WHEN_LOCKED` for older devices
- Full-screen notification `PendingIntent` to trigger it from notification

---

## 📦 Dependencies (Key)

| Library | Purpose |
|---|---|
| Hilt 2.52 | Dependency injection |
| Room 2.6.1 | Local SQLite database |
| Navigation Compose 2.7.7 | Screen navigation |
| Compose BOM 2024.08 | All Compose artifacts |
| Coroutines | Async operations |
| Material3 | UI components |

---

## 🎨 Features
- ✅ Add / Edit / Delete alarms
- ✅ Enable / Disable toggle per alarm
- ✅ 4 categories: Study, Lunch, Break, Custom
- ✅ Hindi TTS announcements
- ✅ Full-screen lock-screen alarm activity
- ✅ Stop & Snooze (5 min) buttons
- ✅ Alarm sound + vibration
- ✅ Reboot rescheduling
- ✅ Doze mode safe (`setExactAndAllowWhileIdle`)
- ✅ Dark mode support (Material You + fallback)
- ✅ Clean MVVM with Use Cases
