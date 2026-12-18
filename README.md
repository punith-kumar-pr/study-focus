Licen# Study Focus

**Study Focus** is a native Android application designed to transform a smartphone into a distraction-free environment for studying, working, and deep concentration. It combines a minimalist Android launcher, an elapsed-realtime focus session engine, Do Not Disturb automation, and best-effort distraction monitoring while remaining 100% offline and privacy-respecting.

---

## Key Features

- **Minimalist Android Home Launcher**
  - Functions as a genuine Android Home app using `RoleManager` (API 29+) and `CATEGORY_HOME` intent filters.
  - **Focus-Only Launcher Activation:** Uses an `<activity-alias>` (`HomeLauncherAlias`) that is dynamically enabled during active focus sessions and disabled upon session completion or exit, allowing the system to automatically revert to your regular phone launcher without manual configuration.
  - Intercepts back-button gestures to keep you anchored in your focus space.

- **Persistent Focus Session Engine**
  - Drift-free timing powered by `SystemClock.elapsedRealtime()` via an injectable `TimeProvider`.
  - **Process-Death & Reboot Resilient:** Automatically restores active sessions from the Room database if the process is killed or the device is restarted.
  - Supports pause, resume, early termination (with exit friction confirmation), and session completion.

- **Application Discovery & Whitelist Management**
  - Discovers installed launchable apps using Android `PackageManager` package visibility (`<queries>`).
  - Searchable whitelist picker allows users to designate essential tools (calculators, note apps, dictionaries) permitted during sessions.
  - Whitelist selections persist in Room and reactively update the launcher grid.

- **Do Not Disturb (DND) Automation**
  - Integrates with Android's `NotificationManager` interruption policy (`ACCESS_NOTIFICATION_POLICY`).
  - Automatically switches to Priority interruptions when a session starts.
  - Safely saves the user's prior interruption filter in Jetpack DataStore and restores it upon session exit or completion.

- **Best-Effort Distraction Management**
  - Monitors foreground applications using `UsageStatsManager` (`PACKAGE_USAGE_STATS`).
  - If a restricted application is opened, it gently pulls the user back to the focus launcher with a single-task intent.
  - Built-in exemptions ensure emergency communication, phone calls, system settings, and the notification shade are never blocked.
  - Logs each distraction attempt with timestamp and package name in the database for post-session review.

- **Recurring Focus Schedules**
  - Schedule study sessions with custom start times, durations, and day-of-week selections.
  - Uses `AlarmManager.setExactAndAllowWhileIdle()` to dispatch reminder notifications via `ScheduleAlarmReceiver`.
  - `BootCompletedReceiver` automatically reschedules alarms after device reboots.

- **Break Mode & Session Completion**
  - Post-session wrap-up screen with one-tap option to take a structured 5-minute break.

- **Analytics & Statistics**
  - Aggregates historical metrics from Room: total focus time, average session duration, longest streak, and recorded distraction attempts.

- **100% Offline & Private**
  - No accounts, no cloud sync, no tracking, and zero ad networks. All user data is stored strictly on the local device.

---

## Architecture & Tech Stack

This project is built following **Clean Architecture** principles and the **MVVM (Model-View-ViewModel)** design pattern with Unidirectional Data Flow (UDF).

```text
app/src/main/java/com/example/studyfocus/
├── core/
│   ├── common/         # Injectable TimeProvider and shared utilities
│   ├── database/       # Room Entities (Session, Schedule, Whitelist, Event) & DAOs
│   ├── datastore/      # Preferences DataStore for system state persistence
│   ├── designsystem/   # Custom typography, M3 color palette (charcoal, sage green, ivory)
│   ├── di/             # Dagger Hilt dependency injection modules
│   └── navigation/     # Navigation 3 type-safe route definitions
├── data/
│   └── repository/     # Repository implementations (App, Focus, Schedule)
├── domain/
│   ├── model/          # Pure domain models (FocusSession, AppInfo, FocusSchedule, etc.)
│   └── repository/     # Abstract repository interfaces (DIP)
├── feature/
│   ├── apps/           # Application Manager (whitelist picker)
│   ├── focus/          # Focus configuration & session completion screens
│   ├── home/           # Dashboard & today's progress
│   ├── launcher/       # Active focus launcher interface
│   ├── onboarding/     # Permission explanation & setup flow
│   ├── schedule/       # Recurring study schedules
│   ├── settings/       # App preferences & dynamic permission status
│   └── statistics/     # Analytics and focus history
└── platform/
    ├── focus/          # FocusSessionEngine timing loop
    ├── launcher/       # LauncherManager (RoleManager & component toggle)
    ├── notifications/  # DndManager (NotificationManager interruption filter)
    ├── schedule/       # ScheduleManager & AlarmManager receivers
    └── usage/          # UsageMonitorManager & DistractionMonitor
```

### Technologies Used

| Technology | Purpose |
|---|---|
| **Kotlin 2.3+** | Primary language with built-in compiler support in AGP 9 |
| **Jetpack Compose** | Modern declarative UI toolkit |
| **Navigation 3** | Type-safe Compose navigation (`NavDisplay`, `entryProvider`) |
| **Material 3** | Tailored design system with custom typography and palette |
| **Dagger Hilt** | Dependency injection across all layers |
| **Room Database** | Local SQLite persistence with reactive Kotlin `Flow` |
| **Jetpack DataStore** | Key-value preferences for DND state persistence |
| **Coroutines & Flow** | Asynchronous operations and reactive state management |
| **Android Gradle Plugin 9** | Modern Android build toolchain |

---

## Permissions & Special Access

Study Focus requests only the permissions strictly necessary for its features, explaining each before prompting:

| Permission / Access | Purpose |
|---|---|
| `ROLE_HOME` / `CATEGORY_HOME` | Allows the app to serve as the minimalist home screen during focus mode. |
| `ACCESS_NOTIFICATION_POLICY` | Enables Do Not Disturb mode to silence notifications and calls during focus sessions. |
| `PACKAGE_USAGE_STATS` | Detects when distracting apps are opened to gently redirect the user and log distraction counts. |
| `POST_NOTIFICATIONS` | Delivers alarms and schedule reminders on Android 13+ (API 33+). |
| `SCHEDULE_EXACT_ALARM` | Triggers exact reminder notifications for scheduled study blocks. |
| `RECEIVE_BOOT_COMPLETED` | Reschedules alarms and restores active sessions after device reboot. |

---

## Getting Started

### Prerequisites

- Android Studio Ladybug (or newer)
- Android SDK 36 (Android 16 preview) or SDK 35
- JDK 17
- A device or emulator running Android 10 (API 29) or higher

### Building & Running

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/StudyFocus.git
   cd StudyFocus
   ```

2. **Run Unit Tests:**
   ```bash
   ./gradlew testDebugUnitTest
   ```

3. **Build the Debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```

4. **Install and run on a connected device:**
   ```bash
   ./gradlew installDebug
   ```

5. **Build the Release APK:**
   ```bash
   ./gradlew assembleRelease
   ```

---

## License

This project is licensed under the Apache License 2.0. See the [LICENSE](LICENSE) file for details.
