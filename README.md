# CareTrack — Healthcare & Wellness Monitoring App

CareTrack is a modern, offline-first native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Clean Architecture**, **MVVM**, **Room**, **DataStore**, and **Hilt**.

> **Disclaimer:** All preloaded and sample-logged readings in CareTrack are local demonstration data only and are not actual medical measurements or clinical advice.

---

## Screenshots

| Dashboard (Light) | Dashboard (Dark) | Metric Detail & Chart |
| :---: | :---: | :---: |
| ![Dashboard Light](docs/screenshots/dashboard_light.png) | ![Dashboard Dark](docs/screenshots/dashboard_dark.png) | ![Metric Detail](docs/screenshots/metric_detail.png) |

| Activity Tracking | Reminders | Profile & Settings |
| :---: | :---: | :---: |
| ![Activity](docs/screenshots/activity.png) | ![Reminders](docs/screenshots/reminders.png) | ![Profile](docs/screenshots/profile.png) |

---

## Key Features

- **Health Dashboard**: Personalized time-of-day greeting, profile initials avatar, current date, wellness status summary card, quick action pills, 2x2 vitals grid (Heart Rate, Blood Pressure, SpO₂, Weight), weekly activity preview, and recent readings timeline.
- **Dedicated Health Metric Details**: Separate detail views for **Heart Rate**, **Blood Pressure** (dual systolic/diastolic series), **Oxygen Saturation (SpO₂)**, and **Weight**, featuring:
  - Current reading & unit with status indicator (`Optimal`, `Normal`, `Elevated`, `Needs Review`)
  - Interactive touch/scrubbing line charts built with Compose `Canvas`
  - Date range selector (`7D`, `30D`, `90D`, `All`)
  - Latest measurement timestamp & delta comparison vs previous reading
  - Empty state handling and edit/delete actions per historical reading
- **Health Reading Management (CRUD)**: Add, edit, and delete readings with metric-specific input validation (e.g., systolic > diastolic, physiologically plausible ranges) and Material 3 date/time pickers persisted in Room.
- **Reminders**: Create, edit, delete, and complete reminders across **Upcoming** and **Completed** tabs with Room persistence and Android 13+ (`POST_NOTIFICATIONS`) local notification support.
- **Activity Tracking**: Daily step goal progress ring, walking distance, active minutes, and interactive 7-day bar chart backed by a modular `ActivityDataSource` abstraction ready for Google Health Connect.
- **Profile & Settings**: Editable name, email, and age; Light / Dark / System theme switcher; notification preference toggles; and About section persisted in Jetpack DataStore.

---

## Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Language** | Kotlin 2.1.20 |
| **UI & Design** | Jetpack Compose (BOM `2025.05.00`), Material 3, Custom Compose Canvas Charts |
| **Architecture** | Clean Architecture + MVVM + Unidirectional Data Flow (`StateFlow`) |
| **Async & Lifecycle** | Kotlin Coroutines & Flow, `collectAsStateWithLifecycle` |
| **Navigation** | Navigation Compose (`2.9.0`) with stateful bottom bar tabs |
| **Persistence** | Room (`2.7.1`) with KSP schema export, Preferences DataStore (`1.1.4`) |
| **Dependency Injection** | Hilt (`2.56.1`) + Hilt Navigation Compose |
| **Testing** | JUnit 4, Kotlinx Coroutines Test, Truth, Room Testing, Compose UI Test (`ui-test-junit4`) |

---

## Architecture Overview

CareTrack separates presentation, domain business logic, and data persistence cleanly inside a single `:app` module. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for full details, data flow diagrams, and extension guides.

```
app/src/main/java/com/caretrack/app/
├── CareTrackApplication.kt
├── MainActivity.kt
├── MainViewModel.kt
├── core/
│   ├── common/          # CareTrackLogger, DateTimeUtils, ValidationResult
│   ├── database/        # CareTrackDatabase, Entities, DAOs, Converters, DatabaseSeeder
│   ├── datastore/       # UserPreferencesDataStore
│   ├── designsystem/    # Theme, Color, Typography, Shapes, Reusable Cards & Charts
│   ├── di/              # Hilt DatabaseModule, RepositoryModule, CoroutineModule
│   ├── navigation/      # CareTrackNavHost, CareTrackBottomBar, Routes
│   └── notification/    # ReminderNotifier, ReminderNotificationHelper, AlarmReceiver
├── data/
│   ├── mapper/          # Room Entity <-> Domain Model mappers
│   ├── repository/      # Repository implementations
│   └── source/          # Modular ActivityDataSource (Health Connect ready)
├── domain/
│   ├── model/           # MetricType, HealthReading, Reminder, ActivityRecord, UserPreferences
│   ├── repository/      # Pure Kotlin repository interfaces
│   └── usecase/         # GetDashboardSummary, SaveHealthReading, SaveReminder, EvaluateHealthStatus
└── feature/
    ├── dashboard/       # DashboardScreen, DashboardViewModel, DashboardUiState
    ├── metrics/         # MetricsOverviewScreen, MetricDetailScreen, ViewModels & States
    ├── readings/        # AddEditReadingScreen, AddEditReadingViewModel, UiState
    ├── reminders/       # RemindersScreen, RemindersViewModel, RemindersUiState
    ├── activity/        # ActivityScreen, ActivityViewModel, ActivityUiState
    └── profile/         # ProfileScreen, ProfileViewModel, ProfileUiState
```

---

## Setup & Build Instructions

### Prerequisites
- **Android Studio**: Ladybug / Meerkat or newer
- **JDK**: Java 17 (or Android Studio embedded JBR 21)
- **Android SDK**: `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`

### Build & Run
```bash
# 1. Clone the repository
git clone https://github.com/mongavakul/caretrack-android-compose.git
cd caretrack-android-compose

# 2. Build the debug APK
./gradlew assembleDebug

# 3. Install & launch on a connected device or emulator
./gradlew installDebug
adb shell am start -n com.caretrack.app.debug/com.caretrack.app.MainActivity
```

---

## Testing Instructions

```bash
# Run JVM unit tests (ViewModels, UseCases, Repositories)
./gradlew testDebugUnitTest

# Run instrumented tests (Room DB, DataStore, Compose UI flows) on a connected device/emulator
./gradlew connectedDebugAndroidTest
```

---

## Database Design

- **`health_readings`**: Stores `id`, `metricType`, `primaryValue`, `secondaryValue` (used for diastolic BP), `timestampMillis`, `notes`, and `isSampleData`. Indexed on `(metricType, timestampMillis)` and `(timestampMillis)`.
- **`reminders`**: Stores `id`, `title`, `description`, `scheduledAtMillis`, `isCompleted`, `completedAtMillis`, and `createdAtMillis`. Indexed on `(isCompleted, scheduledAtMillis)`.
- **`activity_records`**: Stores `id`, `epochDay` (unique index), `steps`, `distanceKm`, `activeMinutes`, `stepGoal`, and `isMockData`.
- **Schema Export**: Room schemas are exported to `app/schemas/` for explicit migration verification.

---

## State Management

Every feature screen observes an immutable `StateFlow<UiState>` via `collectAsStateWithLifecycle()` at the Route boundary. Business rules and input validation live in domain UseCases (`SaveHealthReadingUseCase`, `SaveReminderUseCase`) and ViewModels—never inside Composables.

---

## Future Enhancements

- Swap `MockActivityDataSource` with a **Google Health Connect** implementation (`ActivityDataSource`) for real step and workout sync.
- Add CSV / PDF wellness log export for sharing sample trends.
- Add biometric lock option (`androidx.biometric`) for profile privacy.
- Add Room `AutoMigration` / explicit `Migration` tests using `MigrationTestHelper`.
