# Project: Distraction-Free Focus – Native Android Application

## 1. Project Overview

Build a complete, production-quality native Android application that transforms a smartphone into a distraction-free environment for studying, working and maintaining concentration.

The primary concept is a minimalist Android launcher combined with a focus-session management and distraction-reduction system.

When the user activates **Start Focus**, the application should provide a simplified phone experience where only essential applications such as Phone, Messages, Clock, Calculator, Notes and user-selected study applications are visible and readily accessible.

The application should reduce unnecessary phone usage through launcher customization, permitted Android system integrations, usage monitoring and intentional exit friction.

This must be a genuine native Android application, not a website, WebView or cross-platform prototype.

## 2. Mandatory Technology Stack

Use:

- Kotlin as the primary programming language.
- Jetpack Compose for all application UI.
- Material 3 as the design foundation.
- MVVM architecture.
- Clean Architecture principles.
- Hilt for dependency injection.
- Room for persistent local storage.
- DataStore for application preferences.
- Kotlin Coroutines and Flow.
- Navigation Compose.
- WorkManager for suitable background tasks.
- Android system APIs for launcher functionality and permitted restrictions.

Target the current stable Android SDK at implementation time.

Set the minimum supported Android version to Android 10 (API 29), unless a specific feature requires a documented compatibility adjustment.

Do not use Flutter, React Native, HTML or web-based interfaces.

## 3. First: Understand and Plan the Application

Before writing code:

1. Review the complete project and existing files.
2. Understand the existing architecture and dependencies.
3. Create a clear implementation plan.
4. Identify Android API limitations.
5. Identify permissions required for every feature.
6. Divide implementation into logical milestones.
7. Avoid unnecessary dependencies and overengineering.

If the project is empty, establish a clean, maintainable Android project.

Do not create a large number of empty modules without meaningful implementation.

## 4. Product Design Philosophy

The application must feel:

- Minimalist.
- Calm.
- Premium.
- Lightweight.
- Distraction-free.
- Intuitive.
- Consistent.

Use a restrained colour palette:

- Deep charcoal and forest green for dark mode.
- Warm ivory and off-white for light mode.
- Muted sage green for primary accents.
- Subtle secondary text colours.

Use modern typography, preferably Inter or a suitable equivalent.

Use consistent spacing, rounded corners and simple line icons.

Avoid:

- Excessive gradients.
- Excessive cards.
- Large decorative illustrations.
- Unnecessary animations.
- Bright colours.
- Cluttered dashboards.
- Unnecessary content.
- Advertisements.
- Promotional banners.
- Excessive text.

Make the layout compact without feeling cramped.

Use reusable Compose components and consistent design tokens.

Support both light and dark themes.

## 5. Main Application Features

### 5.1 Onboarding

Create a polished onboarding experience.

Explain the purpose of the application and guide the user through:

1. Welcome.
2. Default launcher setup.
3. Essential application selection.
4. Permission configuration.
5. Focus preferences.
6. Completion.

Request permissions progressively, explaining their purpose before opening Android Settings.

Do not request unnecessary permissions.

### 5.2 Home Dashboard

Build a clean dashboard containing:

- Current date.
- Greeting.
- Prominent Start Focus button.
- Today's total focus time.
- Completed focus sessions.
- Daily focus goal.
- Goal progress.
- Next scheduled session.
- Quick access to settings.

The Start Focus action must be the primary visual element.

Keep the dashboard compact.

### 5.3 Focus Configuration

Before activating a session, allow users to configure:

Focus duration:
- 25 minutes.
- 45 minutes.
- 60 minutes.
- 90 minutes.
- 120 minutes.
- Custom duration.
- Until manually stopped.

Focus profiles:
- Light Focus.
- Deep Focus.
- Study Mode.

Additional options:
- Enable Do Not Disturb.
- Enable distraction monitoring.
- Select allowed applications.
- Configure break duration.
- Enable intentional exit confirmation.

Remember the user's last-used configuration.

### 5.4 Custom Android Launcher

This is the most important feature.

Implement the application as a proper Android Home application using the supported launcher intent filters and RoleManager.

Allow users to make the application their default launcher.

The launcher must:

- Display the current time.
- Display the current date.
- Display focus-session remaining time.
- Display a clean grid of allowed applications.
- Launch selected applications.
- Support searching permitted applications.
- Handle Home and Back navigation correctly.
- Show an appropriate empty state.
- Handle missing or uninstalled applications.

The launcher must display only user-approved applications.

Create a separate minimal interface when Focus Mode is active.

Normal mode and Focus Mode should have clearly different visual states.

The launcher should not display distracting content, news, advertisements or recommendations.

### 5.5 Essential Application Manager

Allow users to discover eligible installed launchable applications.

Implement:

- Application search.
- Application icons.
- Application names.
- Category filters.
- Essential application selection.
- Restricted application selection.
- Custom whitelist management.

Suggested categories:

- Communication.
- Study.
- Productivity.
- Utilities.
- Entertainment.

Do not hardcode a fixed application list.

Use PackageManager with appropriate package visibility declarations and launcher-intent queries.

Avoid requesting QUERY_ALL_PACKAGES unless there is a documented, policy-compliant necessity.

Allow users to configure their own essential applications.

### 5.6 Focus Session Engine

Implement a reliable session-management engine independent of Compose UI.

Support:

- Start.
- Pause, if enabled.
- Resume.
- End.
- Complete.
- Break.
- Session recovery.

Persist session information locally.

Use reliable timestamp-based calculations rather than depending on a UI timer.

Use SystemClock.elapsedRealtime() for monotonic timing during a session and persisted wall-clock information for recovery.

Handle:

- Activity recreation.
- Application process termination.
- Device restart.
- Battery saver.
- Time changes.
- Application backgrounding.

Do not introduce a foreground service merely to display a countdown.

Use appropriate Android scheduling APIs for session-end events.

### 5.7 Distraction Management

Implement the strongest legitimate restrictions available to an ordinary consumer Android application.

Features:

- Identify configured distracting applications.
- Monitor usage when Usage Access is granted.
- Detect observable attempts to access distracting apps where feasible.
- Record distraction events.
- Provide helpful explanations and exit friction.
- Return to the minimalist launcher where the system permits.

IMPORTANT ANDROID LIMITATION:

A normal launcher application cannot universally prevent every other app from being opened.

UsageStatsManager is a usage-monitoring API, not an app-blocking API.

Do not falsely advertise complete application blocking.

Do not depend on Accessibility Services to circumvent Android security or platform restrictions.

Do not attempt to use hidden APIs, root access, exploit mechanisms or unauthorized system modifications.

Implement best-effort restriction functionality with clearly documented limitations.

If managed-device kiosk functionality is added in the future, treat it as a separate, explicitly provisioned device-owner / Device Policy Controller configuration.

Do not assume that making the app the default launcher grants Device Owner privileges.

### 5.8 Notification Management

Integrate with Android Do Not Disturb functionality.

Allow users to:

- Enable DND during focus.
- Configure permitted interruptions.
- Restore their previous notification policy when focus ends.

Preserve alarms and emergency calling.

Do not silently overwrite the user's system notification settings.

Use supported Android APIs and handle permission denial gracefully.

### 5.9 Break Mode

After a completed session, display a minimal completion screen.

Show:

- Completed focus duration.
- Session summary.
- Suggested break duration.
- Start break.
- Skip break.
- Start another session.

Allow users to customize break duration.

Do not automatically expose distracting applications during breaks without explicit user configuration.

### 5.10 Statistics

Build a simple statistics screen with:

- Total focus minutes today.
- Daily completed sessions.
- Weekly focus hours.
- Average session duration.
- Longest session.
- Distraction attempts.
- Daily goal progress.

Use a clean, minimal chart design.

Avoid gamification overload.

### 5.11 Scheduling

Allow recurring focus schedules.

Support:

- Selected weekdays.
- Start time.
- End time.
- Enable/disable schedule.
- Notifications and reminders.
- Optional automatic activation where Android permissions and system constraints allow it.

Do not assume WorkManager provides exact scheduling.

Handle exact-alarm permissions and Android background restrictions appropriately.

### 5.12 Settings

Include:

- Appearance.
- Theme.
- Focus duration.
- Default focus profile.
- Allowed applications.
- Restricted applications.
- Notification preferences.
- Break duration.
- Scheduling.
- Privacy.
- Permission management.
- About.

## 6. Architecture and Code Organization

Use a maintainable feature-oriented architecture.

Suggested structure:

app/
core/
  common/
  designsystem/
  database/
  datastore/
  navigation/
domain/
  model/
  repository/
  usecase/
data/
  local/
  repository/
feature/
  onboarding/
  home/
  launcher/
  focus/
  apps/
  statistics/
  schedule/
  settings/
platform/
  launcher/
  usage/
  notifications/
  restrictions/

Keep Android system integrations isolated from business logic.

Use interfaces for platform-specific services.

Use repositories for persistence.

Use ViewModels for UI state and user actions.

Use immutable UI state models.

Use Kotlin Flow for observing persistent data.

Avoid giant Activities, giant ViewModels and unnecessary global state.

Do not mix UI code, database operations and Android system integrations inside a single class.

## 7. Database

Use Room.

Create suitable entities for:

- FocusSession.
- AllowedApplication.
- RestrictedApplication.
- FocusEvent.
- FocusSchedule.
- FocusProfile.

Store user preferences in DataStore.

Include database migrations and sensible indexes.

Use stable package names as application identifiers.

Store timestamps consistently.

Do not persist unnecessary sensitive application information.

## 8. Permission Architecture

Create a central Permission Manager.

It should track:

- Default launcher role.
- Usage Access.
- Notification policy access.
- Notification permission where relevant.
- Exact alarm capability where needed.

Display permission status clearly.

Provide a button to open the appropriate Android Settings page.

Handle users revoking permissions while the application is running.

Never assume that a permission was granted just because its Settings screen was opened.

Never crash if a permission is denied.

## 9. Reliability and Recovery

The application must behave predictably when:

- The process is killed.
- The phone restarts.
- The user changes the default launcher.
- The user revokes permissions.
- The screen is locked.
- The battery saver is enabled.
- An allowed application is uninstalled.
- The device changes time or timezone.

Focus state must be recovered from persisted information.

Do not depend on a continuously running Activity.

Always restore system settings changed by the application, subject to the user's current preferences and any intervening manual changes.

Never trap users in the application.

Provide emergency and normal exit mechanisms.

## 10. Privacy

The first version must work completely offline.

Do not introduce:

- Mandatory registration.
- Cloud accounts.
- Remote usage tracking.
- Advertising SDKs.
- Unnecessary analytics.
- Unnecessary network access.

Keep session records and usage information locally.

Provide a clear privacy explanation.

Request only permissions that are necessary for explicitly enabled features.

## 11. Performance

Optimize for:

- Fast application launch.
- Smooth Compose animations.
- Low memory usage.
- Minimal battery consumption.
- Efficient database queries.
- Reliable background scheduling.

Avoid polling excessively.

Avoid permanently running services unless a specific platform requirement justifies them.

Use appropriate lifecycle-aware collection.

## 12. Testing

Implement unit tests for:

- Focus duration calculations.
- Session state transitions.
- Pause/resume.
- Session recovery.
- Schedule calculations.
- Statistics aggregation.

Implement integration tests for:

- Room persistence.
- DataStore.
- Permission status handling.
- Launcher functionality.

Test on physical Android devices.

Test multiple Android versions and manufacturers.

Specifically test Samsung, Pixel, OnePlus and Xiaomi devices where available.

## 13. Development Sequence

Implement in the following order:

Phase 1: Project foundation and design system.

Phase 2: All primary Compose screens.

Phase 3: Application discovery and whitelist management.

Phase 4: Custom Android launcher and default Home role.

Phase 5: Focus session engine and persistence.

Phase 6: Do Not Disturb integration.

Phase 7: Usage monitoring and best-effort distraction management.

Phase 8: Break mode, scheduling and statistics.

Phase 9: Testing, optimization and release preparation.

Do not implement every feature simultaneously.

After each phase:

- Build the project.
- Fix compilation errors.
- Test the functionality.
- Review architecture.
- Verify the UI.
- Update implementation documentation.

## 14. Definition of Done

The application must have:

1. A complete onboarding experience.
2. A polished dashboard.
3. A working default Android launcher.
4. A configurable essential application grid.
5. A reliable focus session engine.
6. A persistent timer.
7. Do Not Disturb integration.
8. Usage monitoring.
9. Best-effort distraction management.
10. Break functionality.
11. Statistics.
12. Focus schedules.
13. Settings and permission management.
14. Proper offline functionality.
15. Graceful error handling.
16. Working builds and tests.

## 15. Final Instructions

Prioritize functionality and reliability over the number of features.

Do not create decorative UI screens with non-functional buttons.

Do not use mock data once the corresponding real functionality is implemented.

Do not introduce fake app-locking functionality.

Do not bypass Android permissions or platform security restrictions.

Ensure that every permission has a legitimate user-facing purpose.

Make the active Focus Mode experience exceptionally minimal.

The user should be able to activate Focus Mode and immediately feel that their phone has become a dedicated study device.

First produce the implementation plan and project architecture. Then implement the application milestone by milestone, continuously building and testing the actual Android application.