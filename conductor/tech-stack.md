# Tech Stack & Architecture

## Core Technologies
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Minimum SDK:** Android 10 (API 29)
- **Target SDK:** API 35+ (Use API 37 if available in the environment)
- **Build System:** Latest Gradle with Version Catalogs

## Architecture
- **Pattern:** Model-View-ViewModel (MVVM)
- **Principles:** Clean Architecture (Domain, Data, UI layers)
- **State Management:** Kotlin Coroutines & Flow
- **Dependency Injection:** Dagger Hilt

## Libraries & Components
- **Local Storage / DB:** Room Database
- **Preferences:** Jetpack DataStore
- **Navigation:** Navigation Compose
- **Background Tasks:** WorkManager
- **System Integrations:** 
  - `RoleManager` & Launcher Intent Filters (Custom Launcher)
  - `UsageStatsManager` (Distraction Monitoring)
  - `NotificationManager` (Do Not Disturb integration)

## Project Structure
```text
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
```
